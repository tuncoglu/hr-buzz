package com.enftc.hrbuzz;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Records a training session: one sample a second of heart rate, RR intervals and GPS
 * position, straight to disk, plus live stats and voice guidance. Application scoped like
 * {@link HrManager}; everything runs on the main thread.
 */
public class Recorder implements HrManager.Listener {

    private static final String TAG = "HRBuzz";

    public static final int IDLE = 0;
    public static final int RUNNING = 1;
    public static final int PAUSED = 2;

    /** A reading older than this is not "current heart rate" any more. */
    private static final long HR_FRESH_MS = 3000;
    /** A fix older than this is not "current position" any more. */
    private static final long FIX_FRESH_MS = 5000;
    /** Fixes worse than this never move the distance on. */
    private static final float MAX_ACCURACY_M = 25;
    /** Faster than this between fixes is a GPS jump, not you. */
    private static final double MAX_SPEED_MS = 30;
    /** Spoken over/under alerts repeat at most this often (the beeps keep going). */
    private static final long SPOKEN_ALARM_MS = 30000;
    /**
     * When a step lowers the upper limit (into a recovery or cool-down), heart rate takes a
     * minute or more to come down: keep the previous limit this long before tightening.
     */
    private static final long STEP_GRACE_MS = 90000;

    public interface Listener {
        /** Once a second while recording, and on every state change. */
        void onRecorderUpdate();
    }

    private static Recorder instance;

    public static synchronized Recorder get(Context context) {
        if (instance == null) {
            instance = new Recorder(context.getApplicationContext());
        }
        return instance;
    }

    private final Context appContext;
    private final HrManager hr;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private int state = IDLE;
    /** In a walk break: samples are flagged, nothing else about recording changes. */
    private boolean walkBreak;
    /** How steps and announcements reach them: see {@link Prefs#cue}. Read at the start. */
    private int cue = Prefs.CUE_BOTH;
    /** How each step of the coached workout goes, saved with the session. */
    private CoachLogic.StepTracker tracker;
    private final HrLogic.AutoPause autoPause = new HrLogic.AutoPause();
    /** The pause was made by standing still, so moving again ends it; one they chose does not. */
    private boolean autoPaused;
    private long lastSavedId = -1;
    private SessionStore.Summary session;
    private Training.Stats stats;
    private Writer out;
    private final List<Integer> pendingRr = new ArrayList<>();

    // walking, jogging, running, cycling: see Gait and ACTIVITY-DETECTION.md
    /** Undo of an automatic sport switch is offered this long. */
    static final long UNDO_MS = 30000;
    private boolean autoGait;
    private double runLine;
    private Gait.Tracker gait;
    private Gait.SportVote vote;
    private MotionSensors motion;
    /** The sport before the automatic switch, while Undo is offered; null otherwise. */
    private String undoSport;
    private long undoUntil;
    /** Debug builds only: the detector's inputs and outputs every 5 s, for tuning. */
    private Writer gaitLog;
    private int gaitLogTick;

    // GPS
    private LocationManager locationManager;
    private Location lastFix;
    private Location anchor;
    private double gpsDistance;

    // voice guidance
    private TextToSpeech tts;
    /** What the voice is set to; the app's language can change while it is up. */
    private Locale ttsLocale;
    private boolean ttsReady;
    private AudioManager audio;
    private AudioFocusRequest focus;
    /** Utterances queued and not yet done: focus goes back to the music when this reaches 0. */
    private int speaking;
    /** Gives focus back even if the engine never reports an utterance done. */
    private final Runnable releaseFocus = this::releaseFocus;
    /** Last announced interval slot (activeMs / interval) and whole km. */
    private long voiceSlot;
    private int voiceKm;
    private int lastSpokenAlarm;
    private long lastSpokenAlarmAt;
    /** Said before the speech engine was ready (the first step's cue, typically). */
    private final List<String> pendingSpeech = new ArrayList<>();

    // coached workout
    private CoachLogic.Plan plan;
    private int stepIndex = -1;
    private long lastActiveMs;
    private long inTargetMs;
    private long targetTimedMs;
    private int pendingHigh;
    private long tightenAtMs = -1;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (state == IDLE) {
                return;
            }
            if (state == RUNNING) {
                record();
            }
            notifyListeners();
            // Align to wall-clock seconds so samples are evenly spaced.
            main.postAtTime(this, SystemClock.uptimeMillis() + 1000
                    - System.currentTimeMillis() % 1000);
        }
    };

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            onFix(location);
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }

        @Override
        public void onProviderEnabled(String provider) {
        }

        @Override
        public void onProviderDisabled(String provider) {
        }
    };

    private Recorder(Context context) {
        this.appContext = context;
        this.hr = HrManager.get(context);
        SessionStore.recover(context, -1);
    }

    // ---------------------------------------------------------------- public API

    public void addListener(Listener l) {
        if (!listeners.contains(l)) {
            listeners.add(l);
        }
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    public int getState() {
        return state;
    }

    public boolean isRecording() {
        return state != IDLE;
    }

    /** The session being recorded, or null. */
    public SessionStore.Summary getSession() {
        return session;
    }

    /** Id of the session most recently finished and kept, or -1. */
    public long getLastSavedId() {
        return lastSavedId;
    }

    public Training.Stats getStats() {
        return stats;
    }

    public boolean usesGps() {
        return session != null && session.gps;
    }

    /** Human readable GPS state for the training screen. */
    public String gpsStatus() {
        if (!usesGps()) {
            return "";
        }
        if (locationManager == null) {
            return T.s("GPS unavailable");
        }
        if (!fresh(lastFix)) {
            return T.s("Waiting for GPS\u2026");
        }
        return String.format(Locale.ROOT, "GPS \u00b1%d m", Math.round(lastFix.getAccuracy()));
    }

    /** Current heart rate, or -1 when the strap has nothing fresh. */
    public int currentBpm() {
        return hr.getBpm();
    }

    public void start(String sport) {
        start(sport, null);
    }

    /**
     * Starts recording; with a coach plan, also runs its steps: each step sets this session's
     * alert limits and is announced aloud, whatever the voice guidance setting.
     */
    public void start(String sport, CoachLogic.Plan coached) {
        if (state != IDLE) {
            return;
        }
        plan = coached != null && !coached.rest && !coached.steps.isEmpty() ? coached : null;
        stepIndex = -1;
        lastActiveMs = 0;
        inTargetMs = 0;
        targetTimedMs = 0;
        tightenAtMs = -1;
        Training.Profile p = Prefs.profile(appContext);
        session = new SessionStore.Summary();
        session.id = System.currentTimeMillis();
        session.sport = sport;
        session.gps = Prefs.usesGps(sport);
        session.recording = true;
        session.hrMax = p.hrMax;
        session.male = p.male;
        session.age = p.age;
        session.weight = (int) p.weightKg;
        session.planTitle = plan != null ? plan.title : "";
        tracker = plan != null ? new CoachLogic.StepTracker(plan, session.hrMax) : null;
        stats = new Training.Stats(p);
        stats.footSport = Gait.footSport(session.sport);
        gpsDistance = 0;
        anchor = null;
        lastFix = null;
        pendingRr.clear();
        lastSpokenAlarm = HrLogic.Alarm.NONE;
        SessionStore.save(appContext, session);
        try {
            out = new OutputStreamWriter(new FileOutputStream(
                    SessionStore.csv(appContext, session.id), true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "cannot open session file", e);
        }

        startGait();

        hr.addListener(this);
        walkBreak = false;
        hr.setSessionRunning(true);
        cue = Prefs.cue(appContext);
        autoPaused = false;
        autoPause.reset();
        hr.setSessionAlerts(plan != null);
        conversational = plan != null ? Coach.get(appContext).conversationalBpm() : 0;
        if (!hr.isActive()) {
            hr.start();
        }
        if (session.gps) {
            startGps();
        }
        if (cue != Prefs.CUE_BUZZ) {
            startVoice();           // buzz only: no speech, so no audio focus is ever taken
        }
        state = RUNNING;
        main.removeCallbacks(tick);
        main.post(tick);
        Log.i(TAG, "recording " + sport + " " + session.id);
    }

    public void pause() {
        if (state != RUNNING) {
            return;
        }
        state = PAUSED;
        autoPaused = false;
        write("-");
        stats.pause();
        anchor = null;
        walkBreak = false;      // a pause ends a walk break, here and in HrManager
        hr.setSessionRunning(false);
        say(T.s("Paused."));
        acknowledge();
        notifyListeners();
    }

    public boolean isWalkBreak() {
        return walkBreak;
    }

    /**
     * In a walk the button marks the jogging stretches instead of walk breaks: the same part
     * of the session file, told apart by the sport.
     */
    public boolean isJogMarker() {
        return session != null && !"Running".equals(session.sport);
    }

    /** With nothing spoken, a short double buzz says that something happened. */
    private void acknowledge() {
        if (cue == Prefs.CUE_BUZZ) {
            hr.buzz(HrLogic.TICK_PATTERN);
        }
    }

    /**
     * Starts or ends a walk break. Unlike a pause, heart rate and GPS keep recording, so the
     * session's distance, pace and zones stay true and the coach can see the recovery. The
     * lower alert is off meanwhile.
     */
    public void toggleWalkBreak() {
        toggleWalkBreak(true);
    }

    /** @param tell false for the silent first mark of a session: a warm-up walk is no break */
    private void toggleWalkBreak(boolean tell) {
        if (state != RUNNING) {
            return;
        }
        walkBreak = !walkBreak;
        boolean jogging = isJogMarker();
        if (!jogging) {
            hr.setWalkBreak(walkBreak);     // a walk break lowers the low alert; a jog does not
        }
        if (tell) {
            say(jogging ? (walkBreak ? T.s("Jogging.") : T.s("Back to walking."))
                    : walkBreak ? T.s("Walk break.") : T.s("Back to it."));
            acknowledge();
        }
        notifyListeners();
    }

    public void resume() {
        if (state != PAUSED) {
            return;
        }
        state = RUNNING;
        autoPaused = false;
        hr.setSessionRunning(true);
        if (autoGait) {
            motion.take();              // what came in while paused is not this stretch
            gait.clearWindows();
        }
        say(T.s("Resumed."));
        acknowledge();
        notifyListeners();
    }

    /**
     * Ends the session and saves it.
     *
     * @return its id, or -1 when it was too short to keep (under 10 s, nothing to see)
     */
    public long stop() {
        if (state == IDLE) {
            return -1;
        }
        state = IDLE;
        walkBreak = false;
        main.removeCallbacks(tick);
        hr.removeListener(this);
        hr.setSessionRunning(false);
        hr.setSessionAlerts(false);
        hr.clearSessionLimits();
        stopGps();
        closeWriter();
        long counted = stopGait();

        long id = session.id;
        boolean keep = stats.activeMs >= 10000;
        if (keep) {
            session.apply(stats);
            long footMs = stats.gaitMs[Gait.WALK] + stats.gaitMs[Gait.JOG] + stats.gaitMs[Gait.RUN];
            if (counted > 0) {
                session.steps = (int) counted;
                session.cadence = footMs >= 60000 ? (int) Math.round(counted * 60000.0 / footMs)
                        : 0;
            }
            if (plan != null) {
                session.stepResults = tracker != null ? tracker.results : session.stepResults;
                if (autoGait && tracker != null) {
                    Training.Stats replay = new Training.Stats(session.profile());
                    replay.footSport = Gait.footSport(session.sport);
                    CoachLogic.addStepGaits(tracker.results, plan.steps, replay,
                            SessionStore.samples(appContext, id));
                }
                session.targetPct = targetTimedMs >= 60000
                        ? (int) Math.round(100.0 * inTargetMs / targetTimedMs) : -1;
                Coach.get(appContext).markDone();
            }
            session.end = System.currentTimeMillis();
            session.recording = false;
            SessionStore.save(appContext, session);
            if (stats.peakHr > Prefs.hrMaxSeen(appContext)) {
                // A new highest peak: the home screen asks before Auto max heart rate uses it.
                Prefs.of(appContext).edit().putInt("hrMaxSeen", stats.peakHr)
                        .putLong("hrMaxSeenAt", id).apply();
            }
            acknowledge();
            say(T.f("Session saved. %s", Training.announcement(stats.activeMs, stats.distanceM,
                    stats.avgSpeed(), session.gps, stats.avgHr(), 0)
                    .replace(T.s("Heart rate "), T.s("Average heart rate "))
                    .replace(T.s("Pace "), T.s("Average pace "))), true);
        } else {
            SessionStore.delete(appContext, id);
            stopVoice();
        }
        session = null;
        plan = null;
        tracker = null;
        lastSavedId = keep ? id : -1;
        notifyListeners();
        return lastSavedId;
    }

    // ------------------------------------------------------------------ samples

    private void record() {
        Training.Sample s = new Training.Sample();
        s.t = System.currentTimeMillis();
        s.bpm = hr.getBpm() > 0 && hr.lastSampleAge() <= HR_FRESH_MS ? hr.getBpm() : -1;
        if (fresh(lastFix)) {
            s.lat = lastFix.getLatitude();
            s.lon = lastFix.getLongitude();
            if (lastFix.hasAltitude()) {
                s.alt = lastFix.getAltitude();
            }
        }
        s.dist = gpsDistance;
        s.gait = gaitTick(s.bpm);
        s.walk = walkBreak;
        s.rr = new int[pendingRr.size()];
        for (int i = 0; i < s.rr.length; i++) {
            s.rr[i] = pendingRr.get(i);
        }
        pendingRr.clear();

        stats.add(s);
        write(s.toCsv());
        workoutTick(s);
        voiceCheck();
    }

    // ------------------------------------------------------------------- gait

    private void startGait() {
        autoGait = Prefs.autoGait(appContext);
        undoSport = null;
        gaitLogTick = 0;
        if (!autoGait) {
            return;
        }
        runLine = Prefs.runLineKmh(appContext);
        gait = new Gait.Tracker();
        vote = new Gait.SportVote();
        if (plan != null) {
            vote.settle();              // the plan was written for its sport
        }
        motion = MotionSensors.get(appContext);
        motion.start();
        motion.take();
        openGaitLog();
    }

    /** @return the steps counted this session, or -1 when none were */
    private long stopGait() {
        if (!autoGait) {
            return -1;
        }
        long counted = motion.totalSteps();
        motion.stop();
        undoSport = null;
        if (gaitLog != null) {
            try {
                gaitLog.close();
            } catch (IOException ignored) {
            }
            gaitLog = null;
        }
        return counted;
    }

    /** One second: reads the sensors, updates the label, marks stretches, maybe switches sport. */
    private int gaitTick(int bpm) {
        if (!autoGait) {
            return Gait.UNKNOWN;
        }
        MotionSensors.Second m = motion.take();
        double kmh = session.gps && fresh(lastFix) && lastFix.hasSpeed()
                && lastFix.hasAccuracy() && lastFix.getAccuracy() <= MAX_ACCURACY_M
                ? lastFix.getSpeed() * 3.6 : -1;
        int before = gait.current();
        boolean changed = gait.feed(m.steps, kmh, m.bounce, bpm, session.hrMax, runLine);
        int now = gait.current();
        boolean marked = false;
        if (changed) {
            Boolean want = Gait.marked(session.sport, now);
            // Only on a change: a press of the button holds until the next real change.
            if (want != null && want != walkBreak) {
                toggleWalkBreak(before != Gait.UNKNOWN);
                marked = true;
            }
            // The new gait began when it first showed, not when it had held long enough.
            long from = System.currentTimeMillis() - (gait.heldFor() - 1) * 1000L - 500;
            rewriteSamples(null, from, now, marked);
        }
        String to = vote.feed(session.sport, now);
        if (to != null) {
            String from = session.sport;
            applySport(to);
            undoSport = from;
            undoUntil = System.currentTimeMillis() + UNDO_MS;
            say(T.f("Looks like %s. Switched to %s.", T.s(Gait.NAMES[Gait.onFoot(now)
                    && Gait.family(to) == Gait.RUNS ? Gait.RUN : now]),
                    T.s(to).toLowerCase(T.locale())));
            acknowledge();
            Log.i(TAG, "sport " + from + " -> " + to);
        }
        if (undoSport != null && System.currentTimeMillis() > undoUntil) {
            undoSport = null;
        }
        logGait(m, kmh, bpm, marked, to);
        return now;
    }

    /** The live label, or UNKNOWN when detection is off. */
    public int currentGait() {
        return autoGait && gait != null ? gait.current() : Gait.UNKNOWN;
    }

    /** The sport an Undo would go back to, or null when there is nothing to undo. */
    public String undoableSport() {
        return state != IDLE && undoSport != null && System.currentTimeMillis() <= undoUntil
                ? undoSport : null;
    }

    /** Goes back to the sport they picked, and keeps it for the rest of the session. */
    public void undoSportSwitch() {
        String back = undoableSport();
        if (back == null) {
            return;
        }
        undoSport = null;
        vote.settle();
        applySport(back);
        say(T.f("Back to %s.", T.s(back).toLowerCase(T.locale())));
        acknowledge();
        notifyListeners();
    }

    /**
     * Sets the session's sport (always one with GPS, so the service type stays). The walk
     * break / jog marks mean opposite things in a run and a walk, so the samples so far are
     * marked again from the gait each one was recorded with, and the stats replayed.
     */
    private void applySport(String sport) {
        session.sport = sport;
        Boolean want = Gait.marked(sport, gait.current());
        walkBreak = want != null && want;
        hr.setWalkBreak(walkBreak && !isJogMarker());
        rewriteSamples(sport, 0, Gait.UNKNOWN, false);
        SessionStore.save(appContext, session);
        notifyListeners();
    }

    /**
     * Rewrites the samples recorded so far and replays the stats from them. With a sport,
     * every sample is marked again from its gait. Without one, the samples from {@code fromT}
     * on take {@code newGait}, and with {@code remark} the walk / jog mark there is now too:
     * a gait change that was held back for {@link Gait.Tracker#HOLD_S} is dated from its start.
     */
    private void rewriteSamples(String sport, long fromT, int newGait, boolean remark) {
        closeWriter();
        java.io.File f = SessionStore.csv(appContext, session.id);
        List<Training.Sample> samples = SessionStore.samples(appContext, session.id);
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f, false),
                StandardCharsets.UTF_8)) {
            for (Training.Sample x : samples) {
                if (x == null) {
                    w.write("-\n");
                    continue;
                }
                if (sport != null) {
                    Boolean m = Gait.marked(sport, x.gait);
                    x.walk = m != null && m;
                } else if (x.t >= fromT) {
                    x.gait = newGait;
                    if (remark) {
                        x.walk = walkBreak;
                    }
                }
                w.write(x.toCsv());
                w.write('\n');
            }
        } catch (IOException e) {
            Log.w(TAG, "rewriting the session failed", e);
        }
        stats = SessionStore.replay(session, samples);
        try {
            out = new OutputStreamWriter(new FileOutputStream(f, true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "cannot reopen session file", e);
        }
    }

    private void openGaitLog() {
        if ((appContext.getApplicationInfo().flags
                & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            return;
        }
        java.io.File dir = new java.io.File(appContext.getFilesDir(), "gait");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            return;
        }
        try {
            gaitLog = new OutputStreamWriter(new FileOutputStream(
                    new java.io.File(dir, session.id + ".csv"), true), StandardCharsets.UTF_8);
            gaitLog.write("t,sport,steps5s,spm,kmh,kmhMed,bounceP95,bounceMed,bpm,raw,gait,walkFlag,event\n");
        } catch (IOException e) {
            gaitLog = null;
        }
    }

    private int logSteps;

    private void logGait(MotionSensors.Second m, double kmh, int bpm, boolean marked,
            String switchedTo) {
        if (gaitLog == null) {
            return;
        }
        logSteps += Math.max(0, m.steps);
        boolean event = marked || switchedTo != null;
        if (++gaitLogTick % 5 != 0 && !event) {
            return;
        }
        try {
            gaitLog.write(String.format(Locale.ROOT,
                    "%d,%s,%d,%d,%.1f,%.1f,%.2f,%.2f,%d,%s,%s,%s,%s\n",
                    System.currentTimeMillis(), session.sport, m.steps < 0 ? -1 : logSteps,
                    gait.spm(), kmh, gait.medianKmh(), gait.medianBounce(), m.bounceMedian, bpm,
                    Gait.NAMES[gait.raw()], Gait.NAMES[gait.current()], walkBreak ? "w" : "",
                    switchedTo != null ? "sport:" + switchedTo : marked ? "mark" : ""));
            gaitLog.flush();
        } catch (IOException ignored) {
        }
        logSteps = 0;
    }

    // ---------------------------------------------------------------- workout

    /** The coach plan this session is following, or null. */
    public CoachLogic.Plan getPlan() {
        return plan;
    }

    /** Index of the current step; steps.size() once the plan is done; -1 before it starts. */
    public int getStepIndex() {
        return stepIndex;
    }

    /** Moving time left in the current step, ms. */
    public long stepRemainingMs() {
        if (plan == null || stepIndex < 0 || stepIndex >= plan.steps.size()) {
            return 0;
        }
        return CoachLogic.stepStart(plan.steps, stepIndex + 1) - stats.activeMs;
    }

    /** Share of heart-rate time so far inside the plan's zones, or -1. */
    public int targetPct() {
        return targetTimedMs >= 10000 ? (int) Math.round(100.0 * inTargetMs / targetTimedMs) : -1;
    }

    private void workoutTick(Training.Sample s) {
        if (plan == null) {
            return;
        }
        long dt = stats.activeMs - lastActiveMs;
        lastActiveMs = stats.activeMs;
        int idx = CoachLogic.stepAt(plan.steps, stats.activeMs);
        if (idx != stepIndex) {
            stepIndex = idx;
            enterStep(idx);
        } else if (tightenAtMs >= 0 && stats.activeMs >= tightenAtMs) {
            tightenAtMs = -1;
            hr.setSessionLimits(Math.min(pendingHigh, hr.getUserThreshold()), hr.getLowLimit());
        }
        if (tracker != null) {
            tracker.add(idx, dt, s.bpm);
        }
        if (idx < plan.steps.size() && s.bpm > 0) {
            int[] band = CoachLogic.targetBand(plan.steps.get(idx), session.hrMax);
            targetTimedMs += dt;
            if (s.bpm >= band[0] && s.bpm <= band[1]) {
                inTargetMs += dt;
            }
        }
    }

    /** Their talk test says they can talk in full sentences at about this heart rate; 0: unknown. */
    private int conversational;

    private void enterStep(int idx) {
        int n = plan.steps.size();
        hr.chime();
        if (cue != Prefs.CUE_VOICE) {
            hr.buzz(idx >= n ? HrLogic.DONE_PATTERN : HrLogic.stepPattern(idx + 1));
        }
        tightenAtMs = -1;
        if (idx >= n) {
            hr.clearSessionLimits();
            sayAlways(T.s("Workout complete. Keep going if you like, or finish when you're "
                        + "ready."));
            notifyListeners();
            return;
        }
        CoachLogic.Step st = plan.steps.get(idx);
        int[] limits = CoachLogic.stepLimits(st, session.hrMax, hr.getUserThreshold(),
                conversational);
        int current = hr.getThreshold();
        if (limits[0] < current) {
            pendingHigh = limits[0];
            tightenAtMs = stats.activeMs + STEP_GRACE_MS;
            hr.setSessionLimits(current, limits[1]);
        } else {
            hr.setSessionLimits(limits[0], limits[1]);
        }
        String zones = st.zoneLow == st.zoneHigh ? T.f("zone %s", st.zoneLow)
                : T.f("zones %s to %s", st.zoneLow, st.zoneHigh);
        sayAlways(T.f("Step %s of %s. %s, %s, %s%s%s", idx + 1, n, st.name, zones, st.minutes,
                st.minutes == 1 ? T.s(" minute. ") : T.s(" minutes. "), st.cue));
        Log.i(TAG, "step " + (idx + 1) + "/" + n + " " + st.name + " limits " + limits[1]
                + "-" + limits[0]);
    }

    private void write(String line) {
        if (out == null) {
            return;
        }
        try {
            out.write(line);
            out.write('\n');
            out.flush();
        } catch (IOException e) {
            Log.w(TAG, "write failed", e);
        }
    }

    private void closeWriter() {
        if (out != null) {
            try {
                out.close();
            } catch (IOException ignored) {
            }
            out = null;
        }
    }

    // ---------------------------------------------------------------------- GPS

    private void startGps() {
        locationManager = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            return;
        }
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0,
                    locationListener, Looper.getMainLooper());
        } catch (SecurityException | IllegalArgumentException e) {
            Log.w(TAG, T.s("GPS unavailable"), e);
            locationManager = null;
        }
    }

    private void stopGps() {
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
            locationManager = null;
        }
    }

    private void onFix(Location fix) {
        lastFix = fix;
        watchForStillness(fix);
        if (state != RUNNING || !fix.hasAccuracy() || fix.getAccuracy() > MAX_ACCURACY_M) {
            return;
        }
        if (anchor == null) {
            anchor = fix;
            return;
        }
        double d = anchor.distanceTo(fix);
        double seconds = Math.max(1, (fix.getElapsedRealtimeNanos()
                - anchor.getElapsedRealtimeNanos()) / 1e9);
        if (d / seconds > MAX_SPEED_MS) {
            return;                 // a jump; keep the anchor and wait for sane fixes
        }
        // Only move on once the step is bigger than the noise, so standing at a crossing
        // does not slowly add distance. The anchor stays put until then, so nothing is lost.
        double noise = Math.max(3, Math.min(10, (anchor.getAccuracy() + fix.getAccuracy()) / 4));
        if (d >= noise) {
            gpsDistance += d;
            anchor = fix;
        }
    }

    /**
     * Auto-pause (when turned on): standing still at a crossing pauses the session, so time
     * and pace are not dragged down, and moving again resumes it. A pause they made stays.
     */
    private void watchForStillness(Location fix) {
        if (session == null || !session.gps || state == IDLE || !Prefs.autoPause(appContext)
                || !fix.hasAccuracy() || fix.getAccuracy() > MAX_ACCURACY_M) {
            return;
        }
        boolean paused = state == PAUSED;
        if (paused && !autoPaused) {
            return;
        }
        int act = autoPause.onSpeed(paused, fix.hasSpeed() ? fix.getSpeed() : -1);
        if (act == HrLogic.AutoPause.PAUSE) {
            pause();
            autoPaused = true;
        } else if (act == HrLogic.AutoPause.RESUME) {
            resume();
        }
    }

    private static boolean fresh(Location fix) {
        return fix != null && (SystemClock.elapsedRealtimeNanos()
                - fix.getElapsedRealtimeNanos()) / 1000000 <= FIX_FRESH_MS;
    }

    // -------------------------------------------------------------------- voice

    private void startVoice() {
        voiceSlot = 0;
        voiceKm = 0;
        if (tts != null) {
            return;
        }
        audio = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .build();
        tts = new TextToSpeech(appContext, status -> {
            ttsReady = status == TextToSpeech.SUCCESS;
            if (ttsReady) {
                tts.setAudioAttributes(attrs);
                ttsLocale = T.voice();
                tts.setLanguage(ttsLocale);
                // After this callback, once the progress listener below is in place.
                main.post(() -> {
                    if (tts != null) {
                        for (String text : pendingSpeech) {
                            speak(text, "step");
                        }
                    }
                    pendingSpeech.clear();
                });
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String id) {
                    }

                    @Override
                    public void onDone(String id) {
                        main.post(() -> {
                            // Counted rather than tts.isSpeaking(), which can still be true
                            // here, and then nothing would ever give focus back.
                            if (--speaking <= 0) {
                                releaseFocus();
                            }
                            if ("last".equals(id) && state == IDLE) {
                                stopVoice();
                            }
                        });
                    }

                    @Override
                    public void onError(String id) {
                        onDone(id);
                    }
                });
            }
        });
    }

    private void stopVoice() {
        pendingSpeech.clear();
        if (tts != null) {
            tts.shutdown();
            tts = null;
            ttsReady = false;
        }
        releaseFocus();
    }

    private void releaseFocus() {
        main.removeCallbacks(releaseFocus);
        speaking = 0;
        if (audio != null && focus != null) {
            audio.abandonAudioFocusRequest(focus);
        }
    }

    private void voiceCheck() {
        int mode = Prefs.voice(appContext);
        if (mode == Prefs.VOICE_OFF) {
            return;
        }
        // Slots rather than "next due" times, so switching the interval mid-session works.
        boolean due;
        if (mode == Prefs.VOICE_PER_KM) {
            int km = (int) (stats.distanceM / 1000);
            due = session.gps && km > voiceKm;
            voiceKm = km;
        } else {
            long slot = stats.activeMs / (mode * 60000L);
            due = slot > voiceSlot;
            voiceSlot = slot;
        }
        if (due) {
            int bpm = currentBpm();
            if (cue == Prefs.CUE_BUZZ) {
                hr.buzz(HrLogic.TICK_PATTERN);
                return;
            }
            String text = planAnnouncement(bpm);
            say(text != null ? text : Training.announcement(stats.activeMs, stats.distanceM,
                    stats.speed(), session.gps, bpm, Training.zone(bpm, session.hrMax)));
        }
    }

    /** During a coached workout: the step, the time left and the heart rate against target. */
    private String planAnnouncement(int bpm) {
        if (plan == null) {
            return null;
        }
        int idx = CoachLogic.stepAt(plan.steps, stats.activeMs);
        if (idx >= plan.steps.size()) {
            return null;
        }
        int[] band = CoachLogic.targetBand(plan.steps.get(idx), session.hrMax);
        int status = bpm <= 0 ? 0 : bpm < band[0] ? -1 : bpm > band[1] ? 1 : 0;
        return Training.planAnnouncement(idx + 1, plan.steps.size(),
                CoachLogic.stepStart(plan.steps, idx + 1) - stats.activeMs, bpm, status,
                session.gps, stats.distanceM);
    }

    private void say(String text) {
        say(text, false);
    }

    private void say(String text, boolean last) {
        if (Prefs.voice(appContext) == Prefs.VOICE_OFF || tts == null || !ttsReady) {
            if (last) {
                stopVoice();
            }
            return;
        }
        speak(text, last ? "last" : "guide");
    }

    /** Workout steps are spoken even with voice guidance off: they are the plan. */
    private void sayAlways(String text) {
        if (tts == null) {
            return;
        }
        if (!ttsReady) {
            pendingSpeech.add(text);
            return;
        }
        speak(text, "step");
    }

    private void speak(String text, String id) {
        if (!T.voice().equals(ttsLocale)) {
            ttsLocale = T.voice();
            tts.setLanguage(ttsLocale);
        }
        audio.requestAudioFocus(focus);
        speaking++;
        main.removeCallbacks(releaseFocus);
        main.postDelayed(releaseFocus, 30000);
        // Queue: an alarm and a scheduled announcement can land in the same second.
        tts.speak(text, TextToSpeech.QUEUE_ADD, null, id);
    }

    // ---------------------------------------------------------------- HrManager

    @Override
    public void onState(String state) {
    }

    @Override
    public void onBpm(int bpm, boolean above) {
    }

    @Override
    public void onConnected(boolean connected) {
    }

    @Override
    public void onSample(HrLogic.Measurement m) {
        if (state != RUNNING) {
            return;
        }
        for (int rr : m.rrMs) {
            pendingRr.add(rr);
        }
    }

    @Override
    public void onAlarm(int event, int bpm) {
        if (state != RUNNING || event == HrLogic.Alarm.BACK) {
            return;
        }
        // The beep repeats every 5 s; saying it that often would drown out everything else.
        long now = System.currentTimeMillis();
        if (event == lastSpokenAlarm && now - lastSpokenAlarmAt < SPOKEN_ALARM_MS) {
            return;
        }
        lastSpokenAlarm = event;
        lastSpokenAlarmAt = now;
        if (event == HrLogic.Alarm.OVER) {
            say(T.f("Heart rate %s. Too high, ease off.", bpm));
        } else if (event == HrLogic.Alarm.UNDER) {
            say(T.f("Heart rate %s. Too low, pick it up.", bpm));
        } else if (event == HrLogic.Alarm.LOST) {
            say(T.s("Heart rate signal lost. Check the sensor."));
        }
    }

    private void notifyListeners() {
        for (Listener l : listeners) {
            l.onRecorderUpdate();
        }
    }
}

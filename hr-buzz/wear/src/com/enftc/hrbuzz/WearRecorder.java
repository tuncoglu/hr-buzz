package com.enftc.hrbuzz;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * Records a run on the watch: one sample a second of heart rate and GPS position, straight to
 * disk in the phone app's format. The lean counterpart of {@link Recorder}, without voice or RR
 * intervals. Like the phone it tells walking, jogging, running and cycling apart ({@link Gait})
 * from the watch's steps, GPS speed and wrist heart rate: it marks walk breaks (or jogs) by
 * itself and switches a session started as the wrong sport. Everything runs on the main thread.
 */
public class WearRecorder {

    private static final String TAG = "HRBuzz";

    public static final int IDLE = 0;
    public static final int RUNNING = 1;
    public static final int PAUSED = 2;

    /** Sessions shorter than this are dropped, like on the phone. */
    private static final long MIN_KEEP_MS = 10000;
    private static final long FIX_FRESH_MS = 5000;
    private static final float MAX_ACCURACY_M = 25;
    private static final double MAX_SPEED_MS = 30;
    /**
     * When a step lowers the upper limit (into a recovery or cool-down), heart rate takes a
     * minute or more to come down: keep the previous limit this long before tightening.
     */
    private static final long STEP_GRACE_MS = 90000;
    /** How long an automatic sport switch can be undone from the run screen. */
    private static final long UNDO_MS = 30000;

    private static WearRecorder instance;

    public static synchronized WearRecorder get(Context context) {
        if (instance == null) {
            instance = new WearRecorder(context.getApplicationContext());
        }
        return instance;
    }

    private final Context appContext;
    private final WristHr hr;
    private final Handler main = new Handler(Looper.getMainLooper());

    private int state = IDLE;
    private long lastSavedId = -1;
    private SessionStore.Summary session;
    private Training.Stats stats;
    private Writer out;

    // coached workout
    private CoachLogic.Plan plan;
    private int stepIndex = -1;
    private long lastActiveMs;
    private long inTargetMs;
    private long targetTimedMs;
    private int pendingHigh;
    private long tightenAtMs = -1;
    private CoachLogic.StepTracker tracker;

    // walking, jogging, running, cycling
    private boolean autoGait;
    private double runLine;
    private Gait.Tracker gait;
    private Gait.SportVote vote;
    private long lastStepTotal = -1;
    private boolean walkBreak;
    private String undoSport;
    private long undoUntil;
    private Writer gaitLog;
    private int gaitLogTick;
    private long logSteps;

    // run alerts
    private final WearLogic.AutoPause autoPause = new WearLogic.AutoPause();
    private final WearLogic.ZoneWatch zoneWatch = new WearLogic.ZoneWatch();
    private boolean autoPaused;
    private double lastKmCheckM;

    // steps and cadence
    private long stepBase = -1;

    private LocationManager locationManager;
    private Location lastFix;
    private Location anchor;
    private double gpsDistance;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (state == IDLE) {
                return;
            }
            if (state == RUNNING) {
                record();
            }
            autoPauseCheck();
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
        public void onProviderEnabled(String provider) {
        }

        @Override
        public void onProviderDisabled(String provider) {
        }
    };

    private WearRecorder(Context context) {
        this.appContext = context;
        this.hr = WristHr.get(context);
        SessionStore.recover(context, -1);
    }

    // ---------------------------------------------------------------- public API

    public int getState() {
        return state;
    }

    public boolean isRecording() {
        return state != IDLE;
    }

    public SessionStore.Summary getSession() {
        return session;
    }

    public Training.Stats getStats() {
        return stats;
    }

    /** Id of the session most recently finished and kept, or -1. */
    public long getLastSavedId() {
        return lastSavedId;
    }

    public boolean usesGps() {
        return session != null && session.gps;
    }

    /** @return true when GPS is on and has a recent fix */
    public boolean hasFix() {
        return fresh(lastFix);
    }

    public void start(String sport) {
        start(sport, null);
    }

    /**
     * Starts recording; with a coach plan, also runs its steps: each step sets this session's
     * alert limits and buzzes when it starts.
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
        autoPause.reset();
        autoPaused = false;
        lastKmCheckM = 0;
        zoneWatch.reset();
        stepBase = -1;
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
        stats = new Training.Stats(p);
        stats.footSport = Gait.footSport(sport);
        tracker = plan != null ? new CoachLogic.StepTracker(plan, session.hrMax) : null;
        gpsDistance = 0;
        anchor = null;
        lastFix = null;
        SessionStore.save(appContext, session);
        try {
            out = new OutputStreamWriter(new FileOutputStream(
                    SessionStore.csv(appContext, session.id), true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "cannot open session file", e);
        }
        hr.setSessionRunning(true);
        if (!hr.isActive()) {
            hr.start();
        }
        StepSensor.get(appContext).start();
        StepSensor.get(appContext).resetAverage();
        startGait();
        if (session.gps) {
            startGps();
        }
        state = RUNNING;
        main.removeCallbacks(tick);
        main.post(tick);
        hr.tick();
        Log.i(TAG, "recording " + sport + " " + session.id);
    }

    public void pause() {
        if (state != RUNNING) {
            return;
        }
        autoPaused = false;     // a pause you asked for stays until you resume
        state = PAUSED;
        write("-");
        stats.pause();
        anchor = null;
        walkBreak = false;      // a pause ends a walk break, here and in WristHr
        hr.setSessionRunning(false);
        hr.tick();
    }

    public void resume() {
        if (state != PAUSED) {
            return;
        }
        autoPaused = false;
        autoPause.reset();
        state = RUNNING;
        if (gait != null) {
            gait.clearWindows();
            lastStepTotal = -1;
        }
        hr.setSessionRunning(true);
        hr.tick();
    }

    /**
     * Ends the session and saves it.
     *
     * @return its id, or -1 when it was too short to keep
     */
    public long stop() {
        if (state == IDLE) {
            return -1;
        }
        state = IDLE;
        main.removeCallbacks(tick);
        hr.setSessionRunning(false);
        hr.clearSessionLimits();
        stopGps();
        closeWriter();
        stopGait();

        long id = session.id;
        boolean keep = stats.activeMs >= MIN_KEEP_MS;
        long stepsNow = StepSensor.get(appContext).total();
        int averageSpm = StepSensor.get(appContext).averageSpm();
        StepSensor.get(appContext).stop();
        if (keep) {
            session.apply(stats);
            if (stepBase >= 0 && stepsNow >= stepBase) {
                session.steps = (int) (stepsNow - stepBase);
                // Averaged over the time spent stepping, not the seconds stood still.
                session.cadence = averageSpm;
            }
            if (plan != null) {
                if (tracker != null) {
                    session.stepResults = tracker.results;
                    if (autoGait) {
                        Training.Stats replay = new Training.Stats(session.profile());
                        replay.footSport = Gait.footSport(session.sport);
                        CoachLogic.addStepGaits(tracker.results, plan.steps, replay,
                                SessionStore.samples(appContext, id));
                    }
                }
                session.targetPct = targetTimedMs >= 60000
                        ? (int) Math.round(100.0 * inTargetMs / targetTimedMs) : -1;
                Coach.get(appContext).markDone();
            }
            session.end = System.currentTimeMillis();
            session.recording = false;
            SessionStore.save(appContext, session);
            if (stats.peakHr > Prefs.hrMaxSeen(appContext)) {
                Prefs.of(appContext).edit().putInt("hrMaxSeen", stats.peakHr)
                        .putLong("hrMaxSeenAt", id).apply();
            }
        } else {
            SessionStore.delete(appContext, id);
        }
        session = null;
        plan = null;
        tracker = null;
        walkBreak = false;
        lastSavedId = keep ? id : -1;
        return lastSavedId;
    }

    // ------------------------------------------------------------------ samples

    private void record() {
        if (stepBase < 0 && StepSensor.get(appContext).total() >= 0) {
            stepBase = StepSensor.get(appContext).total();
        }
        Training.Sample s = new Training.Sample();
        s.t = System.currentTimeMillis();
        s.bpm = hr.getBpm();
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
        stats.add(s);
        write(s.toCsv());
        workoutTick(s);
        alertsTick(s);
    }

    /** @return true while this run is paused by auto-pause rather than by the person */
    public boolean isAutoPaused() {
        return autoPaused;
    }

    /** The GPS speed in m/s, or -1 without a fresh fix. */
    private double gpsSpeed() {
        return fresh(lastFix) && lastFix.hasSpeed() ? lastFix.getSpeed() : -1;
    }

    /** Auto-pause: needs GPS, so it only applies to GPS sports. */
    private void autoPauseCheck() {
        if (!WearPrefs.autoPause(appContext) || session == null || !session.gps) {
            return;
        }
        if (state == PAUSED && !autoPaused) {
            return;         // paused by hand: only the person resumes
        }
        int action = autoPause.update(gpsSpeed(), System.currentTimeMillis(), autoPaused);
        if (action == WearLogic.AutoPause.PAUSE && state == RUNNING) {
            pause();
            autoPaused = true;      // after pause(), which clears it for a pause by hand
        } else if (action == WearLogic.AutoPause.RESUME && state == PAUSED) {
            resume();
        }
    }

    /** Km split and zone-change buzzes. The limit alarms always come first. */
    private void alertsTick(Training.Sample s) {
        if (WearLogic.kmCrossed(lastKmCheckM, stats.distanceM) && WearPrefs.kmBuzz(appContext)) {
            hr.kmBuzz();
        }
        lastKmCheckM = stats.distanceM;
        if (s.bpm > 0) {
            int before = zoneWatch.current();
            int zone = zoneWatch.feed(Training.zone(s.bpm, session.hrMax));
            if (zone != WearLogic.ZoneWatch.NONE && WearPrefs.zoneBuzz(appContext)
                    && !hr.isAbove() && !hr.isBelow()) {
                hr.zoneBuzz(zone > before);
            }
        }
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

    private void enterStep(int idx) {
        hr.chime();
        tightenAtMs = -1;
        if (idx >= plan.steps.size()) {
            hr.clearSessionLimits();
            return;
        }
        CoachLogic.Step st = plan.steps.get(idx);
        int[] limits = CoachLogic.stepLimits(st, session.hrMax, hr.getUserThreshold());
        int current = hr.getThreshold();
        if (limits[0] < current) {
            pendingHigh = limits[0];
            tightenAtMs = stats.activeMs + STEP_GRACE_MS;
            hr.setSessionLimits(current, limits[1]);
        } else {
            hr.setSessionLimits(limits[0], limits[1]);
        }
        Log.i(TAG, "step " + (idx + 1) + "/" + plan.steps.size() + " " + st.name + " limits "
                + limits[1] + "-" + limits[0]);
    }

    // ------------------------------------------------------------------- gait

    private void startGait() {
        autoGait = Prefs.autoGait(appContext);
        undoSport = null;
        walkBreak = false;
        lastStepTotal = -1;
        gaitLogTick = 0;
        logSteps = 0;
        if (!autoGait) {
            gait = null;
            return;
        }
        runLine = Prefs.runLineKmh(appContext);
        gait = new Gait.Tracker();
        vote = new Gait.SportVote();
        if (plan != null) {
            vote.settle();              // the plan was written for its sport
        }
        openGaitLog();
    }

    private void stopGait() {
        undoSport = null;
        if (gaitLog != null) {
            try {
                gaitLog.close();
            } catch (IOException ignored) {
            }
            gaitLog = null;
        }
    }

    /**
     * One second: steps since the last second (the watch's counter delivers them in batches,
     * which the tracker's 30 s window evens out), GPS speed and heart rate. The wrist swings
     * whatever the legs do, so the bounce reading the phone uses is left out.
     */
    private int gaitTick(int bpm) {
        if (!autoGait || gait == null) {
            return Gait.UNKNOWN;
        }
        long total = StepSensor.get(appContext).total();
        int steps = -1;
        if (total >= 0) {
            steps = lastStepTotal >= 0 ? (int) Math.max(0, Math.min(10, total - lastStepTotal)) : 0;
            lastStepTotal = total;
        }
        double kmh = session.gps && fresh(lastFix) && lastFix.hasSpeed()
                && lastFix.hasAccuracy() && lastFix.getAccuracy() <= MAX_ACCURACY_M
                ? lastFix.getSpeed() * 3.6 : -1;
        int before = gait.current();
        boolean changed = gait.feed(steps, kmh, -1, bpm, session.hrMax, runLine);
        int now = gait.current();
        boolean marked = false;
        if (changed) {
            Boolean want = Gait.marked(session.sport, now);
            // Only on a change: a press would hold until the next real change (none on the
            // watch yet, but the rule is the phone's).
            if (want != null && want != walkBreak) {
                setWalkBreak(want);
                marked = true;
            }
            long from = System.currentTimeMillis() - (gait.heldFor() - 1) * 1000L - 500;
            rewriteSamples(null, from, now, marked);
        }
        String to = vote.feed(session.sport, now);
        if (to != null) {
            String from = session.sport;
            applySport(to);
            undoSport = from;
            undoUntil = System.currentTimeMillis() + UNDO_MS;
            hr.chime();
            Log.i(TAG, "sport " + from + " -> " + to + " (" + Gait.NAMES[now] + ")");
        }
        if (undoSport != null && System.currentTimeMillis() > undoUntil) {
            undoSport = null;
        }
        logGait(steps, kmh, bpm, marked ? "mark" : to != null ? "sport " + to : "",
                before != now);
        return now;
    }

    private void setWalkBreak(boolean on) {
        walkBreak = on;
        // A walk break in a run lowers the low alert; a jog in a walk does not.
        hr.setWalkBreak(on && "Running".equals(session.sport));
    }

    /** The live label, or UNKNOWN when detection is off. */
    public int currentGait() {
        return autoGait && gait != null && state != IDLE ? gait.current() : Gait.UNKNOWN;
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
        Log.i(TAG, "sport back to " + back);
    }

    /**
     * Sets the session's sport (always one with GPS, so the service type stays). Walk break
     * and jog marks mean opposite things in a run and a walk, so the samples so far are marked
     * again from their gait and the stats replayed.
     */
    private void applySport(String sport) {
        session.sport = sport;
        Boolean want = Gait.marked(sport, gait.current());
        setWalkBreak(want != null && want);
        rewriteSamples(sport, 0, Gait.UNKNOWN, false);
        SessionStore.save(appContext, session);
    }

    /** As {@code Recorder.rewriteSamples} on the phone. */
    private void rewriteSamples(String sport, long fromT, int newGait, boolean remark) {
        closeWriter();
        File f = SessionStore.csv(appContext, session.id);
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
        Training.Stats replayed = SessionStore.replay(session, samples);
        // Keep the live clock the step plan runs on in step with the replay.
        lastActiveMs += replayed.activeMs - stats.activeMs;
        stats = replayed;
        try {
            out = new OutputStreamWriter(new FileOutputStream(f, true), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.w(TAG, "cannot reopen session file", e);
        }
    }

    /** Debug builds only: what the detector saw, every 5 s and at every change. */
    private void openGaitLog() {
        if ((appContext.getApplicationInfo().flags
                & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            return;
        }
        File dir = new File(appContext.getFilesDir(), "gait");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            return;
        }
        try {
            gaitLog = new OutputStreamWriter(new FileOutputStream(
                    new File(dir, session.id + ".csv"), true), StandardCharsets.UTF_8);
            gaitLog.write("t,sport,steps5s,spm,kmh,kmhMed,bpm,raw,gait,walkFlag,event\n");
        } catch (IOException e) {
            gaitLog = null;
        }
    }

    private void logGait(int steps, double kmh, int bpm, String event, boolean changed) {
        if (gaitLog == null) {
            return;
        }
        logSteps += Math.max(0, steps);
        if (++gaitLogTick % 5 != 0 && event.isEmpty() && !changed) {
            return;
        }
        try {
            gaitLog.write(String.format(Locale.ROOT, "%d,%s,%d,%d,%.1f,%.1f,%d,%s,%s,%s,%s\n",
                    System.currentTimeMillis(), session.sport, logSteps, gait.spm(), kmh,
                    gait.medianKmh(), bpm, Gait.NAMES[gait.raw()], Gait.NAMES[gait.current()],
                    walkBreak ? "w" : "", event));
            gaitLog.flush();
        } catch (IOException ignored) {
        }
        logSteps = 0;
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
            Log.w(TAG, "GPS unavailable", e);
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

    private static boolean fresh(Location fix) {
        return fix != null && (SystemClock.elapsedRealtimeNanos()
                - fix.getElapsedRealtimeNanos()) / 1000000 <= FIX_FRESH_MS;
    }
}

package com.enftc.hrbuzz;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.LocaleManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.health.connect.HealthConnectManager;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/** Profile (for zones and calories), voice guidance, training screen, strap and battery. */
public class SettingsActivity extends Activity {

    private static final int[] VOICE_VALUES = {Prefs.VOICE_OFF, Prefs.VOICE_PER_KM, 1, 5, 10};
    private static final String[] VOICE_LABELS = {"Off", "Each km", "1 min", "5 min", "10 min"};
    private static final String[] CUE_LABELS = {"Voice + buzz", "Voice", "Buzz only"};
    private static final int[] CUE_VALUES = {Prefs.CUE_BOTH, Prefs.CUE_VOICE, Prefs.CUE_BUZZ};

    private SharedPreferences prefs;
    private HrManager hr;
    private TextView zonesText;
    private EditText hrMaxInput;
    private TextView hrMaxValue;
    private TextView hrMaxSource;
    private LinearLayout hrMaxRow;
    private TextView restValue;
    private TextView restSource;
    private LinearLayout restRow;
    private TextView strapText;
    private Button batteryButton;
    private Switch moveSwitch;
    private TextView moveStatus;
    private Button moveManage;
    private static final int REQ_HEALTH = 7;
    /** Health Connect's home screen; the framework has no public constant for it. */
    private static final String HEALTH_HOME = "android.health.connect.action.HEALTH_HOME_SETTINGS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.darkBars(this);
        prefs = Prefs.of(this);
        hr = HrManager.get(this);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 20);
        root.setPadding(pad, Ui.dp(this, 12), pad, Ui.dp(this, 28));
        scroll.addView(root);
        root.addView(Ui.bold(Ui.text(this, T.s("Settings"), 26, Ui.TEXT)));

        // ---- language
        if (Build.VERSION.SDK_INT >= 33) {
            languageRow(root);
        }

        // ---- profile
        section(root, T.s("You"));
        LinearLayout profile = card(root);
        hint(profile, T.s("Used for heart rate zones and calories. Nothing leaves the phone."));
        number(profile, T.s("Age"), prefs.getInt("age", 40), T.s("years"), v -> {
            if (v >= 10 && v <= 100) {
                prefs.edit().putInt("age", v).apply();
                refreshProfile();
            }
        });
        LinearLayout sexRow = row(profile, T.s("Sex"));
        LinearLayout sex = new LinearLayout(this);
        String[] sexes = {T.s("Male"), T.s("Female")};
        for (int i = 0; i < 2; i++) {
            final boolean male = i == 0;
            TextView chip = Ui.chip(this, sexes[i]);
            chip.setOnClickListener(v -> {
                prefs.edit().putBoolean("male", male).apply();
                Ui.select(sex, male ? 0 : 1);
            });
            sex.addView(chip);
        }
        Ui.select(sex, Prefs.male(this) ? 0 : 1);
        sexRow.addView(sex);
        number(profile, T.s("Weight"), prefs.getInt("weight", 75), "kg", v -> {
            if (v >= 30 && v <= 250) {
                prefs.edit().putInt("weight", v).apply();
            }
        });

        // Max heart rate: Auto (from sessions) or entered.
        hrMaxValue = valueRow(profile, T.s("Max heart rate"));
        sourceChips(profile, new String[]{T.s("Auto"), T.s("My own")}, Prefs.hrMaxAuto(this) ? 0
                : 1, i -> {
            prefs.edit().putBoolean("hrMaxAuto", i == 0).apply();
            refreshProfile();
        });
        hrMaxRow = new LinearLayout(this);
        hrMaxRow.setOrientation(LinearLayout.VERTICAL);
        profile.addView(hrMaxRow);
        hrMaxInput = number(hrMaxRow, T.s("Your max"), Prefs.hrMaxSetting(this), T.s("bpm"), v -> {
            if (v == 0 || (v >= 120 && v <= 230)) {
                prefs.edit().putInt("hrMax", v).apply();
                refreshProfile();
            }
        });
        hrMaxSource = Ui.text(this, "", 13, Ui.TEXT2);
        hrMaxSource.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 10));
        profile.addView(hrMaxSource);

        // Resting heart rate: from fitness tests or entered.
        restValue = valueRow(profile, T.s("Resting heart rate"));
        sourceChips(profile, new String[]{T.s("From fitness tests"), T.s("My own")},
                Prefs.restHrAuto(this) ? 0 : 1, i -> {
                    prefs.edit().putBoolean("restHrAuto", i == 0).apply();
                    refreshProfile();
                });
        restRow = new LinearLayout(this);
        restRow.setOrientation(LinearLayout.VERTICAL);
        profile.addView(restRow);
        number(restRow, T.s("Your resting"), prefs.getInt("restHr", 0), T.s("bpm"), v -> {
            if (v == 0 || (v >= 30 && v <= 120)) {
                prefs.edit().putInt("restHr", v).apply();
                refreshProfile();
            }
        });
        restSource = Ui.text(this, "", 13, Ui.TEXT2);
        restSource.setPadding(0, Ui.dp(this, 4), 0, 0);
        profile.addView(restSource);

        section(root, T.s("Heart rate zones"));
        // smaller on a narrow screen, so a row of the table stays on one line
        boolean narrow = getResources().getConfiguration().screenWidthDp < 380;
        zonesText = Ui.text(this, "", narrow ? 12 : 14, Ui.TEXT);
        zonesText.setTypeface(android.graphics.Typeface.MONOSPACE);
        LinearLayout zonesCard = card(root);
        zonesCard.addView(zonesText);
        zonesCard.addView(gapTop(Ui.text(this, talkTestLine(), 13, Ui.TEXT2), 10));
        refreshProfile();
        // Sessions recorded before peaks were kept are read once, off the main thread.
        new Thread(() -> {
            Prefs.refreshHrMaxSeen(getApplicationContext());
            runOnUiThread(() -> {
                if (!isFinishing()) {
                    refreshProfile();
                }
            });
        }, "hrmax-scan").start();

        // ---- voice
        section(root, T.s("Voice guidance"));
        LinearLayout voiceCard = card(root);
        hint(voiceCard, T.s("Speaks time, distance, pace and heart rate zone during a session, "
                        + "and says when you go over or under your alert limits. Music ducks "
                        + "while it talks."));
        LinearLayout voice = new LinearLayout(this);
        int current = Prefs.voice(this);
        for (int i = 0; i < VOICE_VALUES.length; i++) {
            final int index = i;
            TextView chip = Ui.chip(this, T.s(VOICE_LABELS[i]));
            chip.setOnClickListener(v -> {
                prefs.edit().putInt("voice", VOICE_VALUES[index]).apply();
                Ui.select(voice, index);
            });
            chip.setSelected(VOICE_VALUES[i] == current);
            voice.addView(chip);
        }
        Ui.fillRow(voice);              // all five in view: a scrolling row hid the last
        voiceCard.addView(voice, rowLp());

        TextView cuesLabel = Ui.text(this, T.s("Workout steps and announcements"), 15, Ui.TEXT);
        cuesLabel.setPadding(0, Ui.dp(this, 16), 0, 0);
        voiceCard.addView(cuesLabel);
        LinearLayout cues = new LinearLayout(this);
        int cueNow = Prefs.cue(this);
        for (int i = 0; i < CUE_VALUES.length; i++) {
            final int index = i;
            TextView chip = Ui.chip(this, T.s(CUE_LABELS[i]));
            chip.setSelected(CUE_VALUES[i] == cueNow);
            chip.setOnClickListener(v -> {
                prefs.edit().putInt("cue", CUE_VALUES[index]).apply();
                Ui.select(cues, index);
            });
            cues.addView(chip);
        }
        Ui.fillRow(cues);
        voiceCard.addView(cues, rowLp());
        hint(voiceCard, T.s("Buzz only says nothing aloud, so music and audiobooks are never "
                        + "interrupted: a workout step is one long buzz and then one short "
                        + "buzz for each step number, three long ones at the end, and two "
                        + "short ones for an announcement. Alerts always buzz."));

        // ---- move minutes
        section(root, T.s("Activity"));
        LinearLayout activity = card(root);
        LinearLayout moveRow = row(activity, T.s("Health Connect"));
        moveSwitch = new Switch(this);
        moveSwitch.setChecked(Prefs.moveOn(this) && HealthSync.granted(this));
        moveSwitch.setOnCheckedChangeListener((b, on) -> setMove(on));
        moveRow.addView(moveSwitch);
        moveStatus = Ui.text(this, "", 15, Ui.TEXT2);
        moveStatus.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        activity.addView(moveStatus);
        hint(activity, T.s("Reads steps and workouts from Health Connect (where Google Fit, "
                        + "Fitbit, Pixel Watch and most fitness apps save them) and counts "
                        + "the minutes you were moving, shown on the home screen. If you "
                        + "allow them, it also reads sleep, distance, resting heart rate and "
                        + "HRV from your watch. The coach is told the daily totals, so it "
                        + "knows how active and rested you are between sessions. Read-only; "
                        + "nothing is written back."));
        if (Prefs.moveOn(this) && HealthSync.granted(this) && HealthSync.missingOptional(this)) {
            Button more = new Button(this, null, 0, R.style.SecondaryButton);
            more.setText(T.s("Allow sleep, distance and heart data"));
            more.setAllCaps(false);
            more.setOnClickListener(v -> requestPermissions(HealthSync.PERMISSIONS, REQ_HEALTH));
            activity.addView(more);
        }
        moveManage = new Button(this, null, 0, R.style.SecondaryButton);
        moveManage.setText(T.s("Manage access"));
        moveManage.setAllCaps(false);
        moveManage.setOnClickListener(v -> openHealthConnect());
        activity.addView(moveManage);

        // ---- training screen
        section(root, T.s("Training screen"));
        LinearLayout screen = card(root);
        toggle(screen, T.s("Keep screen on"), "keepScreenOn", Prefs.keepScreenOn(this));
        toggle(screen, T.s("Hold to pause or finish"), "secureButtons", Prefs.secureButtons(this));
        toggle(screen, T.s("Pause when standing still"), "autoPause", Prefs.autoPause(this));
        hint(screen, T.s("With GPS, a stop of about 8 seconds (a crossing) pauses the "
                        + "session, and moving again resumes it, so time and pace are not "
                        + "dragged down. A pause you made yourself stays until you resume."));
        toggle(screen, T.s("Detect walking, jogging, running and cycling"), "autoGait",
                Prefs.autoGait(this));
        hint(screen, T.s("From steps, speed and heart rate. In the first minutes it switches "
                        + "the sport if you are clearly doing another one (with an Undo), and "
                        + "it marks walk breaks in a run and jogging in a walk by itself. "
                        + "Your own presses of the button still count. Never in a coached "
                        + "session's sport, never for Gym or Other."));
        LinearLayout line = new LinearLayout(this);
        double now = Prefs.runLineKmh(this);
        for (int i = 0; i < Prefs.RUN_LINE_PACES.length; i++) {
            final double kmh = Prefs.RUN_LINE_KMH[i];
            TextView chip = Ui.chip(this, Prefs.RUN_LINE_PACES[i]);
            chip.setSelected(Math.abs(kmh - now) < 0.05);
            chip.setOnClickListener(v -> {
                prefs.edit().putFloat("runLineKmh", (float) kmh).apply();
                for (int k = 0; k < line.getChildCount(); k++) {
                    line.getChildAt(k).setSelected(line.getChildAt(k) == v);
                }
            });
            line.addView(chip);
        }
        hint(screen, T.s("Running starts at this pace per km; slower is jogging. Close to "
                        + "it, heart rate in zone 4 or above counts as running."));
        Ui.fillRow(line);
        screen.addView(line, rowLp());
        hint(screen, T.s("The training screen also shows over the lock screen, so a press of "
                        + "the power button is enough to check it."));

        // ---- alarm sound
        section(root, T.s("Alarm"));
        LinearLayout alarm = card(root);
        hint(alarm, T.s("Alerts play on the alarm volume, so they are heard even with media "
                        + "muted."));
        LinearLayout style = new LinearLayout(this);
        String[] styles = {T.s("Calm"), T.s("Immediate")};
        for (int i = 0; i < styles.length; i++) {
            final boolean calm = i == 0;
            TextView chip = Ui.chip(this, styles[i]);
            chip.setSelected(calm == Prefs.calmAlerts(this));
            chip.setOnClickListener(v -> {
                hr.setCalmAlerts(calm);
                Ui.select(style, calm ? 0 : 1);
            });
            style.addView(chip);
        }
        Ui.fillRow(style);
        alarm.addView(style, rowLp());
        hint(alarm, T.s("Calm: staying over the limit gets a short buzz after 10 s, the "
                        + "beep after 30 s, and then every 10 s; 10 bpm over sounds at once. "
                        + "Immediate: the beep after three readings over, every 5 s."));
        Button test = button(alarm, T.s("Play test alert"));
        test.setOnClickListener(v -> hr.testAlarm());

        // ---- strap
        section(root, T.s("Heart rate sensor"));
        LinearLayout strap = card(root);
        strapText = Ui.text(this, "", 15, Ui.TEXT);
        strap.addView(strapText);
        hint(strap, T.s("HR Buzz remembers the first sensor it connects to and ignores "
                        + "others, so it never picks up somebody else's at the gym or a race."));
        Button forget = button(strap, T.s("Forget this sensor"));
        forget.setOnClickListener(v -> {
            hr.forgetDevice();
            refreshStrap();
        });
        refreshStrap();

        // ---- battery
        section(root, T.s("Background"));
        LinearLayout bg = card(root);
        batteryButton = button(bg, "");
        batteryButton.setOnClickListener(v -> MainActivity.requestUnrestrictedBattery(this));

        section(root, T.s("About"));
        hint(card(root), T.f("HR Buzz %s. No account. Sessions stay on the phone until you "
                        + "export them (TCX/GPX from a session's summary). The internet is "
                        + "used only by the coach, when you turn it on: it sends a summary of "
                        + "your training to the AI service whose key you gave it.", version()));

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        batteryButton.setText(MainActivity.batteryUnrestricted(this)
                ? T.s("Battery use: unrestricted \u2713") : T.s("Allow unrestricted battery use"));
        batteryButton.setEnabled(!MainActivity.batteryUnrestricted(this));
        refreshMove();
    }

    /** Says what the switch is doing, reading Health Connect again when it is on. */
    private void refreshMove() {
        boolean available = HealthSync.available(this);
        boolean granted = available && HealthSync.granted(this);
        boolean on = Prefs.moveOn(this);
        Ui.show(moveManage, available);
        if (moveSwitch.isChecked() != (on && granted)) {
            // Access can change in Health Connect while this screen is in the background.
            moveSwitch.setOnCheckedChangeListener(null);
            moveSwitch.setChecked(on && granted);
            moveSwitch.setOnCheckedChangeListener((b, c) -> setMove(c));
        }
        if (!available) {
            moveStatus.setText(T.s("Needs Android 14 or newer"));
            return;
        }
        if (!on || !granted) {
            moveStatus.setText(Move.offStatus(on));
            return;
        }
        moveStatus.setText(Move.onStatus(HealthSync.cached(this), System.currentTimeMillis(),
                ZoneId.systemDefault(), false));
        Context app = getApplicationContext();
        new Thread(() -> {
            boolean failed = HealthSync.sync(app) == null;
            runOnUiThread(() -> {
                if (!isDestroyed() && Prefs.moveOn(this) && HealthSync.granted(this)) {
                    moveStatus.setText(Move.onStatus(HealthSync.cached(this),
                            System.currentTimeMillis(), ZoneId.systemDefault(), failed));
                }
            });
        }, "move-status").start();
    }

    /** HR Buzz's own page in Health Connect, else its home screen, else say where to look. */
    private void openHealthConnect() {
        Intent[] screens = {new Intent(HealthConnectManager.ACTION_MANAGE_HEALTH_PERMISSIONS)
                .putExtra(Intent.EXTRA_PACKAGE_NAME, getPackageName()), new Intent(HEALTH_HOME)};
        for (Intent screen : screens) {
            try {
                startActivity(screen);
                return;
            } catch (ActivityNotFoundException | SecurityException e) {
                // Some phones (seen on a Redmi, Android 16) refuse to open it for an app.
            }
        }
        Toast.makeText(this,
                T.s("Open Health Connect in Android's settings to change HR Buzz's access"),
                Toast.LENGTH_LONG).show();
    }

    private void setMove(boolean on) {
        if (!on) {
            prefs.edit().putBoolean("moveOn", false).apply();
            HealthSync.forget(this);
            refreshMove();
            return;
        }
        if (!HealthSync.available(this)) {
            moveSwitch.setChecked(false);
            Toast.makeText(this, T.s("Health Connect needs Android 14 or newer"), Toast.LENGTH_LONG)
                    .show();
        } else if (HealthSync.granted(this)) {
            prefs.edit().putBoolean("moveOn", true).apply();
            refreshMove();
        } else {
            requestPermissions(HealthSync.PERMISSIONS, REQ_HEALTH);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_HEALTH) {
            return;
        }
        if (HealthSync.granted(this)) {
            prefs.edit().putBoolean("moveOn", true).apply();
            refreshMove();
            return;
        }
        moveSwitch.setChecked(false);
        // After two refusals Android stops asking: send them to Health Connect's own screen.
        openHealthConnect();
    }

    private void refreshProfile() {
        int age = Prefs.age(this);
        int estimate = Training.ageHrMax(age);
        int seen = Prefs.hrMaxSeen(this);
        int used = Prefs.hrMaxUsedPeak(this);
        String seenOn = seen > 0 ? new SimpleDateFormat("d MMM", Locale.getDefault())
                .format(new Date(prefs.getLong("hrMaxSeenAt", 0))) : "";
        boolean maxAuto = Prefs.hrMaxAuto(this);
        hrMaxValue.setText(T.f("%s bpm", Prefs.hrMax(this)));
        Ui.show(hrMaxRow, !maxAuto);
        hrMaxInput.setHint(String.valueOf(estimate));
        if (!maxAuto) {
            hrMaxSource.setText(T.f("Your own number, e.g. from a lab test or an all-out uphill "
                        + "effort.%s%s", seen > 0
                        ? T.f(" Highest held for 10 s in a session: %s (%s).", seen, seenOn) : "", Prefs.hrMaxSetting(this) == 0
                    ? T.f(" Until you enter one: 220 \u2212 age = %s.", estimate) : ""));
        } else if (used > estimate) {
            hrMaxSource.setText(T.f("The highest you've held for 10 seconds: %s. If a session goes "
                        + "higher, you'll be asked before it's used.", used));
        } else {
            hrMaxSource.setText(T.f("220 \u2212 age = %s, Polar's estimate, until a session goes higher "
                        + "(held for 10 seconds) and you agree to use it.%s", estimate, seen > 0
                        ? T.f(" Your highest so far: %s (%s).", seen, seenOn) : ""));
        }

        boolean restAuto = Prefs.restHrAuto(this);
        int rest = Prefs.restHr(this);
        restValue.setText(rest > 0 ? T.f("%s bpm", rest) : "--");
        Ui.show(restRow, !restAuto);
        if (!restAuto) {
            restSource.setText(T.s("Your own number. Fitness tests are still saved, but don't change it."));
        } else if (rest > 0) {
            List<CoachLogic.Test> tests = Prefs.fitnessTests(this);
            CoachLogic.Test last = tests.get(tests.size() - 1);
            restSource.setText(T.f("The middle of your last three fitness tests, so one restless "
                        + "morning doesn't move it. Latest: %s on %s.", last.rest,
                        new SimpleDateFormat("d MMM", Locale.getDefault()).format(new Date(last.t))));
        } else {
            restSource.setText(T.s("No fitness test in the last 90 days. Do one in the morning from "
                        + "the home screen and it fills in here."));
        }
        refreshZones();
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        return lp;
    }

    private TextView gapTop(TextView t, int dp) {
        t.setPadding(0, Ui.dp(this, dp), 0, 0);
        return t;
    }

    /**
     * What their own talk test answers say about the zones. The zones are never changed by it;
     * it only moves where easy coached steps start to beep.
     */
    private String talkTestLine() {
        long now = System.currentTimeMillis();
        List<CoachLogic.SessionInfo> all = Coach.get(this).sessions();
        int answered = 0;
        for (CoachLogic.SessionInfo si : all) {
            answered += si.talk > 0 ? 1 : 0;
        }
        int bpm = CoachLogic.conversationalBpm(all, now);
        if (bpm == 0) {
            return T.f("Talk test: %s. After three sessions in which you could talk in "
                        + "full sentences, this shows what that says about your zones.",
                        answered == 0 ? T.s("not answered yet") : T.f("answered on %s%s", answered, answered == 1 ? T.s(" session") : T.s(" sessions")));
        }
        CoachLogic.Step easy = new CoachLogic.Step();
        easy.zoneLow = 1;
        easy.zoneHigh = 2;
        int hrMax = Prefs.hrMax(this);
        int ceiling = Prefs.alertAbove(this);
        int with = CoachLogic.stepLimits(easy, hrMax, ceiling, bpm)[0];
        int without = CoachLogic.stepLimits(easy, hrMax, ceiling)[0];
        String line = T.f("Talk test: you could talk in full sentences at an average of up to "
                        + "%s bpm (%s sessions). ", bpm, CoachLogic.conversationalSessions(all,
                        now));
        return line + (with > without
                ? T.f("That is above your zone 2, so easy coached steps beep above %s "
                        + "instead of %s. Your zones stay as they are.", with, without)
                : T.s("That fits your zones."));
    }

    private void refreshZones() {
        int hrMax = Prefs.hrMax(this);
        int width = 10;
        for (int z = 1; z <= 5; z++) {
            width = Math.max(width, T.s(Training.ZONE_NAMES[z]).length());
        }
        StringBuilder sb = new StringBuilder();
        for (int z = 5; z >= 1; z--) {
            int lo = Training.zoneFloor(z, hrMax);
            int hi = z == 5 ? hrMax : Training.zoneFloor(z + 1, hrMax) - 1;
            sb.append(String.format(Locale.ROOT, "Z%d  %-" + width
                    + "s %3d\u2013%3d %s %3d\u2013%d%%\n",
                    z, T.s(Training.ZONE_NAMES[z]), lo, hi, T.s("bpm"),
                    Training.ZONE_PCT[z - 1],
                    z == 5 ? 100 : Training.ZONE_PCT[z]));
        }
        String source;
        if (!Prefs.hrMaxAuto(this) && Prefs.hrMaxSetting(this) > 0) {
            source = T.s(" (entered)");
        } else if (Prefs.hrMaxAuto(this)
                && Prefs.hrMaxUsedPeak(this) > Training.ageHrMax(Prefs.age(this))) {
            source = T.s(" (from your sessions)");
        } else {
            source = T.s(" (estimated from age)");
        }
        sb.append(T.s("\nHRmax ")).append(hrMax).append(source);
        zonesText.setText(sb.toString());
    }

    private void refreshStrap() {
        String name = hr.getDeviceName();
        strapText.setText(name != null ? T.f("Remembered: %s", name)
                : T.s("None remembered yet \u2014 the next sensor found will be used"));
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    // ------------------------------------------------------------------ layout

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(R.drawable.card);
        int p = Ui.dp(this, 16);
        c.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 10);
        parent.addView(c, lp);
        return c;
    }

    private void section(LinearLayout parent, String title) {
        TextView t = Ui.text(this, title.toUpperCase(Locale.getDefault()), 13, Ui.TEXT2);
        t.setLetterSpacing(0.08f);
        t.setPadding(0, Ui.dp(this, 22), 0, 0);
        parent.addView(t);
    }

    private void hint(LinearLayout parent, String text) {
        TextView t = Ui.text(this, text, 13, Ui.TEXT3);
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        parent.addView(t);
    }

    private LinearLayout row(LinearLayout parent, String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(Ui.dp(this, 52));
        r.addView(Ui.text(this, label, 16, Ui.TEXT), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        parent.addView(r);
        return r;
    }

    /**
     * The app's own language. It is Android's per-app setting (Android 13 and later), so
     * Android's settings show the same choice; Android then redraws the open screens.
     */
    @android.annotation.TargetApi(33)
    private void languageRow(LinearLayout root) {
        LocaleManager manager = getSystemService(LocaleManager.class);
        LocaleList chosen = manager.getApplicationLocales();
        String[] names = new String[T.LANGS.length + 1];
        names[0] = T.s("Phone's language");
        int now = 0;
        for (int i = 0; i < T.LANGS.length; i++) {
            names[i + 1] = T.nameOf(T.LANGS[i]);
            if (!chosen.isEmpty() && chosen.get(0).getLanguage().equals(T.LANGS[i])) {
                now = i + 1;
            }
        }
        final int current = now;
        LinearLayout card = card(root);
        TextView value = valueRow(card, T.s("Language"));
        value.setText(names[current]);
        hint(card, T.s("The voice and the coach use it too. The coach translates today's "
                + "plan; earlier messages stay as they are."));
        card.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(T.s("Language"))
                .setSingleChoiceItems(names, current, (d, which) -> {
                    d.dismiss();
                    if (which != current) {
                        manager.setApplicationLocales(which == 0 ? LocaleList.getEmptyLocaleList()
                                : LocaleList.forLanguageTags(T.LANGS[which - 1]));
                    }
                })
                .setNegativeButton(T.s("Cancel"), null)
                .show());
    }

    /** A label with the value in use on the right. */
    private TextView valueRow(LinearLayout parent, String label) {
        LinearLayout r = row(parent, label);
        TextView v = Ui.bold(Ui.text(this, "", 18, Ui.TEXT));
        r.addView(v);
        return v;
    }

    private void sourceChips(LinearLayout parent, String[] labels, int selected,
                             IntConsumer onPick) {
        LinearLayout chips = new LinearLayout(this);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView chip = Ui.chip(this, labels[i]);
            chip.setTextSize(14);
            chip.setSelected(i == selected);
            chip.setOnClickListener(v -> {
                Ui.select(chips, index);
                onPick.accept(index);
            });
            chips.addView(chip);
        }
        parent.addView(chips);
    }

    private EditText number(LinearLayout parent, String label, int value, String unit,
                            IntConsumer onValue) {
        LinearLayout r = row(parent, label);
        // Built by hand: an EditText made with a bare style resource loses the platform's
        // text field defaults and never takes focus.
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        input.setGravity(Gravity.CENTER);
        input.setTextSize(20);
        input.setTextColor(Ui.TEXT);
        input.setSelectAllOnFocus(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setText(value > 0 ? String.valueOf(value) : "");
        r.addView(input, new LinearLayout.LayoutParams(Ui.dp(this, 88),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView u = Ui.text(this, unit, 15, Ui.TEXT2);
        u.setMinWidth(Ui.dp(this, 48));
        u.setPadding(Ui.dp(this, 6), 0, 0, 0);
        r.addView(u);
        Ui.onNumber(input, onValue);
        return input;
    }

    private void toggle(LinearLayout parent, String label, String key, boolean value) {
        LinearLayout r = row(parent, label);
        Switch s = new Switch(this);
        s.setChecked(value);
        s.setOnCheckedChangeListener((b, on) -> prefs.edit().putBoolean(key, on).apply());
        r.addView(s);
    }

    private Button button(LinearLayout parent, String text) {
        Button b = new Button(this, null, 0, R.style.SecondaryButton);
        b.setText(text);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52));
        lp.topMargin = Ui.dp(this, 8);
        parent.addView(b, lp);
        return b;
    }
}

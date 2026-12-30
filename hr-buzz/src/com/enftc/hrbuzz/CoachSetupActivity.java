package com.enftc.hrbuzz;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

/**
 * Coach setup and privacy in one place: on/off, the API key (OpenAI, Claude, Gemini or
 * DeepSeek, recognised from the key), four tap-only questions,
 * the morning time, exactly what is sent, the last request, and "forget everything".
 */
public class CoachSetupActivity extends Activity {

    private static final String[] GOALS = {"Run a 10K", "Get fitter", "Lose weight",
            "Lower resting HR", "Sleep & digestion", "Just feel better"};
    private static final int[] DAYS = {2, 3, 4, 5, 6, 7};
    private static final int[] MINUTES = {20, 35, 45, 60, 90, 120, 150, 180, 240};
    private static final String[] AROUND = {"Nothing", "Knees", "Back", "New to running"};
    private static final int[] MORNING = {6 * 60 + 30, 7 * 60, 7 * 60 + 30, 8 * 60, -1};

    private SharedPreferences prefs;
    private Coach coach;

    private Switch onSwitch;
    private EditText keyInput;
    /** Which service and model the saved key uses. */
    private TextView serviceText;
    /** What the key being typed looks like, before it is saved. */
    private TextView detectText;
    /** The state of the model on this phone, and the button that switches to or from it. */
    private TextView deviceText;
    private TextView deviceButton;
    /** The "use the key you just copied?" offer, and the key it would use. */
    private android.widget.LinearLayout clipOffer;
    private TextView clipOfferText;
    private String offeredKey;
    /** Set when a key page was opened: the clipboard is looked at once on the way back. */
    private boolean awaitingKey;
    private ScrollView scrollView;
    private String goal;
    private int days;
    private int minutes;
    private String around;
    private EditText aroundOther;
    private EditText goalOther;
    private EditText targetInput;
    private EditText byInput;
    private int morning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.darkBars(this);
        prefs = Prefs.of(this);
        coach = Coach.get(this);
        goal = prefs.getString("coachGoal", "Get fitter");
        days = prefs.getInt("coachDays", 3);
        minutes = prefs.getInt("coachMinutes", 35);
        around = prefs.getString("coachWorkAround", "Nothing");
        morning = coach.morningMinute();

        ScrollView scroll = new ScrollView(this);
        scrollView = scroll;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 20);
        root.setPadding(pad, Ui.dp(this, 12), pad, Ui.dp(this, 28));
        scroll.addView(root);

        root.addView(Ui.bold(Ui.text(this, T.s("Coach"), 26, Ui.TEXT)));
        hint(root, T.s("Plans each day from your goal and your HR Buzz history, sets your "
                        + "alerts and talks you through the session. Everything else in HR "
                        + "Buzz works without it. Changes save as you leave this screen."));

        // ---- on/off + key
        LinearLayout card = card(root);
        LinearLayout row = row(card, T.s("Use the coach"));
        onSwitch = new Switch(this);
        onSwitch.setChecked(prefs.getBoolean("coachOn", false) || !prefs.getBoolean("coachSetUp",
                false));
        row.addView(onSwitch);
        LinearLayout model = row(card, T.s("Service"));
        serviceText = Ui.text(this, serviceLine(), 15, 0xFFC8C8CE);
        serviceText.setGravity(Gravity.END);
        model.addView(serviceText);
        // Offered when the person comes back from a key page with a key on the clipboard.
        clipOffer = new LinearLayout(this);
        clipOffer.setOrientation(LinearLayout.VERTICAL);
        clipOffer.setBackgroundResource(R.drawable.row);
        int offerPad = Ui.dp(this, 12);
        clipOffer.setPadding(offerPad, offerPad, offerPad, offerPad);
        clipOfferText = Ui.text(this, "", 14, Ui.TEXT);
        clipOffer.addView(clipOfferText);
        TextView useOffered = Ui.chip(this, T.s("Use it"));
        useOffered.setMinHeight(Ui.dp(this, 44));
        useOffered.setOnClickListener(v -> {
            if (offeredKey != null) {
                useKey(offeredKey, true);
            }
        });
        LinearLayout.LayoutParams useLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        useLp.topMargin = Ui.dp(this, 8);
        clipOffer.addView(useOffered, useLp);
        clipOffer.setVisibility(android.view.View.GONE);
        LinearLayout.LayoutParams offerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        offerLp.topMargin = Ui.dp(this, 10);
        card.addView(clipOffer, offerLp);
        TextView keyLabel = Ui.text(this, T.s("Your API key"), 15, Ui.TEXT);
        keyLabel.setPadding(0, Ui.dp(this, 8), 0, 0);
        card.addView(keyLabel);
        keyInput = new EditText(this);
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyInput.setTextColor(Ui.TEXT);
        keyInput.setHint(coach.hasKey() ? T.s("Saved \u2014 paste a new one to replace it")
                : T.s("Paste a key"));
        keyInput.setSingleLine();
        card.addView(keyInput);
        detectText = Ui.text(this, "", 13, Ui.TEXT2);
        card.addView(detectText);
        TextView pasteKey = Ui.chip(this, T.s("Paste from clipboard"));
        pasteKey.setMinHeight(Ui.dp(this, 44));
        pasteKey.setOnClickListener(v -> {
            String k = Provider.keyIn(clipboardText());
            if (k == null) {
                detectText.setText(T.s("There is no key on the clipboard. Copy one from the service's page "
                        + "first."));
            } else {
                useKey(k, true);
            }
        });
        TextView checkKey = Ui.chip(this, T.s("Check the key"));
        checkKey.setMinHeight(Ui.dp(this, 44));
        checkKey.setOnClickListener(v ->
                useKey(keyInput.getText().toString().replaceAll("\\s+", ""), false));
        LinearLayout keyButtons = new LinearLayout(this);
        keyButtons.addView(pasteKey);
        keyButtons.addView(checkKey);
        LinearLayout.LayoutParams keyButtonsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        keyButtonsLp.topMargin = Ui.dp(this, 6);
        card.addView(keyButtons, keyButtonsLp);
        keyInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                String k = s.toString().replaceAll("\\s+", "");
                java.util.List<Provider> who = Provider.identify(k);
                detectText.setText(k.isEmpty() ? "" : who.isEmpty()
                        ? T.s("Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini "
                        + "and DeepSeek keys)")
                        : T.f("Looks like a %s key. HR Buzz checks it when you save and picks the "
                        + "model.", who.get(0).label));
            }
        });
        hint(card, T.s("Paste an API key from OpenAI (ChatGPT), Claude, Gemini or "
                        + "DeepSeek. HR Buzz works out which one it is, checks it and chooses "
                        + "the model itself. The key is encrypted with a key held by "
                        + "Android's keystore and only ever sent to that service over HTTPS."));
        TextView getKey = Ui.text(this,
                T.s("Need a key? Open the page where you create one, copy it, and come "
                        + "back:"), 13,
                Ui.TEXT2);
        getKey.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 4));
        card.addView(getKey);
        LinearLayout keyLinks = new LinearLayout(this);
        for (Provider p : Provider.all()) {
            TextView chip = Ui.chip(this, p.shortName());
            chip.setMinHeight(Ui.dp(this, 44));
            chip.setOnClickListener(v -> {
                awaitingKey = true;     // look at the clipboard once when the person is back
                openUrl(p.keyPage);
            });
            keyLinks.addView(chip);
        }
        HorizontalScrollView links = new HorizontalScrollView(this);
        links.setHorizontalScrollBarEnabled(false);
        links.addView(keyLinks);
        card.addView(links);
        TextView guide = Ui.text(this, T.s("Step by step: how to get a key, and what it costs"), 15,
                0xFF4F8EF7);
        guide.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));
        guide.setOnClickListener(v -> openUrl(Provider.GUIDE_URL));
        card.addView(guide);
        hint(card, T.s("A coach usually costs from a few cents to a few dollars a month, "
                        + "depending on the service; the guide has the current figures. Why a "
                        + "key and not a sign-in? A ChatGPT, Claude or Gemini subscription "
                        + "covers that company's own app. Other apps use API keys, billed by "
                        + "use, and Anthropic does not allow other apps to sign in with a "
                        + "Claude account."));

        if (OnDevice.compiled()) {
            deviceBlock(card);
        }

        // ---- the four questions
        section(root, T.s("1 \u00b7 What for?"));
        boolean customGoal = !java.util.Arrays.asList(GOALS).contains(goal);
        chips(root, GOALS, customGoal ? "" : goal, v -> {
            goal = v;
            goalOther.setText("");
        });
        hint(root, T.s("Or describe it in your own words:"));
        goalOther = input(root, T.s("e.g. 12-15 km most days, for my sleep"),
                customGoal ? goal : "");
        targetInput = input(root,
                T.s("A target, if you have one: e.g. 10K under 55 min, resting HR under 55"), prefs.getString("coachGoalTarget", ""));
        byInput = input(root, T.s("By when: e.g. March 2027"), prefs.getString("coachGoalBy", ""));
        LinearLayout goalWarning = new LinearLayout(this);
        root.addView(goalWarning);
        EmergencyUi.watch(this, goalWarning, true, true, goalOther, targetInput);

        section(root, T.s("2 \u00b7 Days a week"));
        String[] dayLabels = new String[DAYS.length];
        for (int i = 0; i < DAYS.length; i++) {
            dayLabels[i] = String.valueOf(DAYS[i]);
        }
        chips(root, dayLabels, String.valueOf(days), v -> days = Integer.parseInt(v));

        section(root, T.s("3 \u00b7 Time on a weekday"));
        String[] minLabels = new String[MINUTES.length];
        for (int i = 0; i < MINUTES.length; i++) {
            minLabels[i] = T.f("%s min", MINUTES[i]);
        }
        chips(root, minLabels, T.f("%s min", minutes),
                v -> minutes = Integer.parseInt(v.replace(" min", "")));

        section(root, T.s("4 \u00b7 Anything to work around?"));
        boolean custom = !java.util.Arrays.asList(AROUND).contains(around);
        chips(root, AROUND, custom ? "" : around, v -> {
            around = v;
            aroundOther.setText("");
        });
        aroundOther = new EditText(this);
        aroundOther.setHint(T.s("Or type it, e.g. asthma, flat routes only"));
        aroundOther.setTextColor(Ui.TEXT);
        aroundOther.setTextSize(15);
        aroundOther.setSingleLine();
        if (custom) {
            aroundOther.setText(around);
        }
        root.addView(aroundOther);
        LinearLayout aroundWarning = new LinearLayout(this);
        root.addView(aroundWarning);
        EmergencyUi.watch(this, aroundWarning, true, true, aroundOther);

        section(root, T.s("Plan ready each morning at"));
        String[] mornLabels = new String[MORNING.length];
        String chosen = T.s("Off");
        for (int i = 0; i < MORNING.length; i++) {
            mornLabels[i] = MORNING[i] < 0 ? T.s("Off")
                    : String.format(Locale.ROOT, "%02d:%02d", MORNING[i] / 60, MORNING[i] % 60);
            if (MORNING[i] == morning) {
                chosen = mornLabels[i];
            }
        }
        chips(root, mornLabels, chosen, v -> {
            morning = -1;
            for (int i = 0; i < MORNING.length; i++) {
                if (MORNING[i] >= 0 && String.format(Locale.ROOT, "%02d:%02d",
                        MORNING[i] / 60, MORNING[i] % 60).equals(v)) {
                    morning = MORNING[i];
                }
            }
        });
        hint(root, T.s("A notification with today's plan and a Start button. Off: the plan "
                        + "is made when you open the app."));

        // ---- privacy
        section(root, T.s("What the coach sees"));
        LinearLayout seen = card(root);
        line(seen, "\u2713", 0xFF34C759,
                T.s("Session totals: date, sport, time, distance, average and max heart "
                        + "rate, minutes in each zone, km splits, load, how it felt, the talk "
                        + "test, your notes, and trends worked out from them"));
        line(seen, "\u2713", 0xFF34C759,
                T.s("Resting heart rate, HRV and VO2max from fitness tests"));
        line(seen, "\u2713", 0xFF34C759,
                T.s("Your morning check-ins, what was planned each day and what you "
                        + "changed, and what the coach keeps in mind"));
        if (Prefs.moveOn(this)) {
            line(seen, "\u2713", 0xFF34C759,
                    T.s("From Health Connect, per day for two weeks: move minutes, steps, "
                        + "km, hours of sleep and when, resting heart rate and HRV (daily "
                        + "totals only, not the records behind them)"));
        }
        line(seen, "\u2713", 0xFF34C759,
                T.s("Age, sex, weight, max heart rate and where it came from, your "
                        + "answers above"));
        line(seen, "\u2715", 0xFFFF6961,
                T.s("Never: GPS routes or location, second-by-second heart rate, "
                        + "beat-to-beat (RR) data, your name, contacts"));

        Button reported = button(root, T.f("Reported answers (%s)", coach.reportCount()));
        reported.setOnClickListener(v -> ReportUi.review(this, () -> {
            reported.setText(T.f("Reported answers (%s)", coach.reportCount()));
        }));
        Button last = button(root, T.s("See the last message sent"));
        last.setOnClickListener(v -> showLastRequest());
        Button forget = button(root, T.s("Delete everything the coach remembers"));
        forget.setTextColor(0xFFFF6961);
        forget.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage(T.s("Delete today's plan and its history, the conversation, what the "
                        + "coach keeps in mind, your check-ins, the request log and all "
                        + "session debriefs? Your sessions themselves stay."))
                .setPositiveButton(T.s("Delete"), (d, w) -> {
                    coach.forget();
                    Toast.makeText(this, T.s("Coach memory deleted"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(T.s("Cancel"), null)
                .show());

        sendToWatchButton(root);

        Button save = new Button(this, null, 0, R.style.PrimaryButton);
        save.setText(prefs.getBoolean("coachSetUp", false) && (coach.hasKey() || coach.usesDevice())
                ? T.s("Done") : T.s("Make my plan"));
        save.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 60));
        lp.topMargin = Ui.dp(this, 24);
        root.addView(save, lp);
        save.setOnClickListener(v -> save());

        setContentView(scroll);
    }

    /** The button: save, and say clearly if something still stops the coach working. */
    private void save() {
        if (!persist(true)) {
            return;
        }
        savedByButton = true;
        finish();
    }

    /** Leaving by Back or a swipe saves too: nothing typed here should be lost. */
    @Override
    protected void onPause() {
        super.onPause();
        if (!savedByButton) {
            persist(false);
        }
    }

    private boolean savedByButton;

    /**
     * Stores everything on the screen. The key is only stored when it looks like one from a
     * service HR Buzz knows (then checked in the background); the rest always is.
     *
     * @param loud show what still needs doing (the button) rather than staying quiet (leaving)
     * @return true when the coach is ready to use, or deliberately switched off
     */
    private boolean persist(boolean loud) {
        String key = keyInput.getText().toString().replaceAll("\\s+", "");
        boolean keyOk = true;
        boolean newKey = false;
        if (!key.isEmpty()) {
            if (Provider.identify(key).isEmpty()) {
                keyOk = false;
                Toast.makeText(this,
                        T.s("Key not saved: it is not an OpenAI, Claude, Gemini or DeepSeek key"), Toast.LENGTH_LONG).show();
            } else {
                newKey = true;
                verifyKey(key, false);
            }
        }
        boolean on = onSwitch.isChecked();
        String ownGoal = CoachLogic.trim(goalOther.getText().toString(), 200);
        if (!ownGoal.isEmpty()) {
            goal = ownGoal;
        } else if (!java.util.Arrays.asList(GOALS).contains(goal)) {
            goal = "Get fitter";        // the words were cleared: back to a standard goal
        }
        String other = aroundOther.getText().toString().trim();
        String target = CoachLogic.trim(targetInput.getText().toString(), 120);
        String by = CoachLogic.trim(byInput.getText().toString(), 40);
        boolean changed = !goal.equals(prefs.getString("coachGoal", ""))
                || !target.equals(prefs.getString("coachGoalTarget", ""))
                || !by.equals(prefs.getString("coachGoalBy", ""))
                || days != prefs.getInt("coachDays", -1)
                || minutes != prefs.getInt("coachMinutes", -1);
        prefs.edit().putBoolean("coachOn", on).putBoolean("coachSetUp", true)
                .putString("coachGoal", goal).putInt("coachDays", days)
                .putString("coachGoalTarget", target).putString("coachGoalBy", by)
                .putInt("coachMinutes", minutes)
                .putString("coachWorkAround", other.isEmpty() ? around : CoachLogic.trim(other, 80))
                .putInt("coachMorning", morning).apply();
        coach.schedule();
        if (on && !coach.hasKey() && !coach.usesDevice() && !newKey) {
            if (loud && keyOk) {
                Toast.makeText(this, T.s("Saved. Add an API key to switch the coach on"),
                        Toast.LENGTH_LONG).show();
            }
            return false;
        }
        // A key just pasted plans only once the service has accepted it (see verifyKey).
        if (coach.isEnabled() && !coach.isPlanning() && !newKey
                && (changed || coach.todayPlan() == null)) {
            coach.refreshPlan(changed ? "They just changed their goal or availability."
                    : "They just set up the coach.", null);
        }
        if (loud && !keyOk) {
            return false;
        }
        if (!loud && coach.isEnabled()) {
            Toast.makeText(this, T.s("Coach saved"), Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    /**
     * Asks the key's service whether it accepts it and which model to use, saves it only if
     * it does, and says so here. If the screen has already been left, a toast is the best that
     * is left. Once the key is saved the first plan is requested. A key that came from the
     * clipboard is wiped from it once it has been used.
     */
    private void verifyKey(String key, boolean fromClipboard) {
        final Context app = getApplicationContext();
        final boolean hadKey = coach.hasKey();
        detectText.setText(T.s("Checking the key\u2026"));
        coach.checkNewKey(key, (state, message) -> {
            String line = state == Coach.KEY_OK ? T.f("Using %s", message)
                    : state == Coach.KEY_REJECTED ? T.f("Key not saved: %s%s", message, hadKey
                    ? T.s(". Your previous key is still in use.") : "")
                    : T.f("Key saved, but could not be checked right now: %s", message);
            if (state != Coach.KEY_REJECTED && fromClipboard) {
                clearClipboard();
            }
            if (!isDestroyed() && !isFinishing()) {
                if (state != Coach.KEY_REJECTED) {
                    keyInput.setText("");       // clears the line below too, so set it after
                }
                detectText.setText(line);
                serviceText.setText(serviceLine());
                keyInput.setHint(coach.hasKey() ? T.s("Saved \u2014 paste a new one to replace it")
                        : T.s("Paste a key"));
            } else {
                Toast.makeText(app, line, Toast.LENGTH_LONG).show();
            }
            if (state != Coach.KEY_REJECTED && coach.isEnabled() && !coach.isPlanning()
                    && coach.todayPlan() == null) {
                coach.refreshPlan("They just set up the coach.", null);
            }
        });
    }

    /** Checks and saves a key typed or copied; says why when there is nothing to use. */
    private void useKey(String k, boolean fromClipboard) {
        if (k.isEmpty()) {
            detectText.setText(T.s("Paste a key first."));
            return;
        }
        if (Provider.identify(k).isEmpty()) {
            detectText.setText(T.s("Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini "
                        + "and DeepSeek keys)."));
            return;
        }
        clipOffer.setVisibility(android.view.View.GONE);
        offeredKey = null;
        verifyKey(k, fromClipboard);
    }

    /**
     * After a trip to a service's key page, a key on the clipboard is offered once, at the
     * top of the key card. The clipboard is read only then (and by "Paste from clipboard"),
     * never in the background; Android tells the person each time an app reads it.
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || !awaitingKey) {
            return;
        }
        awaitingKey = false;
        String k = Provider.keyIn(clipboardText());
        if (k != null) {
            offeredKey = k;
            clipOfferText.setText(T.f("Use the key you just copied? It looks like a %s key.",
                    Provider.identify(k).get(0).label));
            clipOffer.setVisibility(android.view.View.VISIBLE);
            scrollView.post(() -> scrollView.smoothScrollTo(0, 0));
        }
    }

    private String clipboardText() {
        android.content.ClipboardManager cm =
                getSystemService(android.content.ClipboardManager.class);
        if (cm == null || !cm.hasPrimaryClip() || cm.getPrimaryClipDescription() == null
                || !cm.getPrimaryClipDescription().hasMimeType("text/*")) {
            return "";
        }
        android.content.ClipData data = cm.getPrimaryClip();
        if (data == null || data.getItemCount() == 0) {
            return "";
        }
        CharSequence text = data.getItemAt(0).coerceToText(this);
        return text == null ? "" : text.toString();
    }

    /** A key that has been used does not need to stay on the clipboard for other apps to read. */
    private void clearClipboard() {
        android.content.ClipboardManager cm =
                getSystemService(android.content.ClipboardManager.class);
        if (cm != null) {
            cm.clearPrimaryClip();
        }
    }

    /** "Claude (Anthropic) · claude-haiku-5-5", or a prompt when there is no key yet. */
    private String serviceLine() {
        String line = coach.serviceLine();
        return line == null ? T.s("Not set up yet") : line;
    }

    /**
     * "No key? Use this phone": the Gemma model that AICore runs on the phone itself. Free and
     * private, but a preview that works only while the app is open, so it says so.
     */
    private void deviceBlock(LinearLayout card) {
        TextView title = Ui.text(this, T.s("Or use this phone \u2014 no key"), 15, Ui.TEXT);
        title.setPadding(0, Ui.dp(this, 16), 0, 0);
        card.addView(title);
        deviceText = Ui.text(this, coach.usesDevice() ? T.f("Using %s", coach.serviceLine())
                : T.s("Gemma 4 runs on the phone itself"), 13, Ui.TEXT2);
        card.addView(deviceText);
        deviceButton = Ui.chip(this, coach.usesDevice() ? T.s("Use my API key instead")
                : T.s("Use the coach on this phone"));
        deviceButton.setMinHeight(Ui.dp(this, 44));
        deviceButton.setOnClickListener(v -> toggleDevice());
        LinearLayout.LayoutParams deviceLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        deviceLp.topMargin = Ui.dp(this, 8);
        card.addView(deviceButton, deviceLp);
        hint(card, T.s("Free, and nothing you tell the coach leaves the phone. It uses "
                        + "Google's Gemma 4 model through Android AICore, which is a "
                        + "developer preview: it needs a Pixel enrolled in the AICore "
                        + "developer preview. It is slower than an online coach (a plan takes "
                        + "about 30 seconds) and only works while HR Buzz is open, so the "
                        + "morning notification asks you to open the app to make your plan."));
    }

    private void toggleDevice() {
        if (coach.usesDevice()) {
            coach.stopUsingDevice();
            deviceText.setText(T.s("Gemma 4 runs on the phone itself"));
            deviceButton.setText(T.s("Use the coach on this phone"));
            serviceText.setText(serviceLine());
            if (!coach.hasKey()) {
                deviceText.setText(T.s("Stopped. Paste an API key to keep using the coach"));
            }
            return;
        }
        deviceText.setText(T.s("Checking the model on this phone\u2026"));
        coach.useDevice((ready, message) -> {
            if (isDestroyed() || isFinishing()) {
                return;
            }
            deviceText.setText(message);
            if (ready) {
                deviceButton.setText(T.s("Use my API key instead"));
                serviceText.setText(serviceLine());
                if (onSwitch.isChecked() && coach.isEnabled() && !coach.isPlanning()
                        && coach.todayPlan() == null) {
                    coach.refreshPlan("They just set up the coach.", null);
                }
            }
        });
    }

    private void openUrl(String url) {
        try {
            startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse(url)));
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, T.f("Open %s in a browser", url), Toast.LENGTH_LONG).show();
        }
    }

    private void showLastRequest() {
        String body = coach.lastRequest();
        String text;
        if (body == null) {
            text = T.s("Nothing has been sent yet.");
        } else {
            try {
                text = new JSONObject(body).toString(2).replace("\\n", "\n").replace("\\/", "/");
            } catch (JSONException e) {
                text = body;
            }
        }
        TextView t = Ui.text(this, text, 12, Ui.TEXT);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextIsSelectable(true);
        int p = Ui.dp(this, 16);
        t.setPadding(p, p, p, p);
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        new AlertDialog.Builder(this)
                .setTitle(T.f("Last message to %s", coach.provider().shortName()))
                .setView(sv)
                .setPositiveButton(T.s("Close"), null)
                .show();
    }

    // ------------------------------------------------------------------ layout

    private interface Pick {
        void picked(String value);
    }

    private LinearLayout chips(LinearLayout parent, String[] labels, String selected, Pick pick) {
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView chip = Ui.chip(this, T.s(labels[i]));
            chip.setSelected(labels[i].equals(selected));
            chip.setMinHeight(Ui.dp(this, 44));
            chip.setOnClickListener(v -> {
                Ui.select(row, index);
                pick.picked(labels[index]);
            });
            row.addView(chip);
        }
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.addView(row);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 8);
        parent.addView(hs, lp);
        return row;
    }

    private LinearLayout card(LinearLayout parent) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(R.drawable.card);
        int p = Ui.dp(this, 16);
        c.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 12);
        parent.addView(c, lp);
        return c;
    }

    private LinearLayout row(LinearLayout parent, String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(Ui.dp(this, 48));
        r.addView(Ui.text(this, label, 16, Ui.TEXT), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        parent.addView(r);
        return r;
    }

    private void line(LinearLayout parent, String mark, int color, String text) {
        LinearLayout r = new LinearLayout(this);
        r.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        TextView m = Ui.bold(Ui.text(this, mark, 15, color));
        m.setMinWidth(Ui.dp(this, 26));
        r.addView(m);
        r.addView(Ui.text(this, text, 14, 0xFFC8C8CE), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        parent.addView(r);
    }

    private void section(LinearLayout parent, String title) {
        TextView t = Ui.text(this, title.toUpperCase(Locale.getDefault()), 13, Ui.TEXT2);
        t.setLetterSpacing(0.08f);
        t.setPadding(0, Ui.dp(this, 22), 0, 0);
        parent.addView(t);
    }

    private void hint(LinearLayout parent, String text) {
        TextView t = Ui.text(this, text, 13, Ui.TEXT2);
        t.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 4));
        parent.addView(t);
    }

    private EditText input(LinearLayout parent, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextColor(Ui.TEXT);
        e.setTextSize(15);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        e.setSingleLine();
        parent.addView(e);
        return e;
    }

    /**
     * "Send setup to <watch>": only in builds with the Data Layer ({@link WatchLink}), and only
     * once a connected watch with HR Buzz on it has been found. It saves this screen first, then
     * sends the whole coach setup, key included, and says what the watch answered.
     */
    private void sendToWatchButton(LinearLayout root) {
        WatchLink.Sender sender = WatchLink.sender();
        if (sender == null) {
            return;
        }
        Button send = button(root, T.s("Send setup to watch"));
        send.setVisibility(View.GONE);
        sender.findWatch(this, (watch, err) -> {
            if (watch == null || isFinishing()) {
                return;
            }
            String label = T.f("Send setup to %s", watch.name);
            send.setText(label);
            send.setVisibility(View.VISIBLE);
            send.setOnClickListener(v -> {
                if (!persist(true)) {
                    return;
                }
                byte[] data = coach.setupForWatch();
                if (data == null) {
                    Toast.makeText(this,
                            T.s("No saved key to send yet. Save an API key here first: the "
                        + "on-device coach only runs on the phone"), Toast.LENGTH_LONG).show();
                    return;
                }
                send.setEnabled(false);
                send.setText(T.s("Sending\u2026"));
                final Context app = getApplicationContext();
                sender.send(app, watch, data, (answer, error) -> {
                    java.util.Arrays.fill(data, (byte) 0);
                    Toast.makeText(app, WatchLink.OK.equals(answer)
                            ? T.f("Coach set up on %s", watch.name)
                            : T.f("Not sent: %s", T.s(error != null ? error : answer)),
                            Toast.LENGTH_LONG).show();
                    if (!isFinishing()) {
                        send.setEnabled(true);
                        send.setText(label);
                    }
                });
            });
        });
    }

    private Button button(LinearLayout parent, String text) {
        Button b = new Button(this, null, 0, R.style.SecondaryButton);
        b.setText(text);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 52));
        lp.topMargin = Ui.dp(this, 10);
        parent.addView(b, lp);
        return b;
    }
}

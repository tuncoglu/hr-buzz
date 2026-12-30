package com.enftc.hrbuzz;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * The call buttons and warnings that go with {@link Emergency}. A button opens the phone's
 * dialler with the number filled in; the person presses call. The app never calls by itself,
 * because the word list is made to err towards showing this.
 */
final class EmergencyUi {

    private static final long TYPING_PAUSE_MS = 400;

    private EmergencyUi() {
    }

    static String phoneLang() {
        return Locale.getDefault().getLanguage();
    }

    static Emergency.Flag flag(String text) {
        return Emergency.flag(text, phoneLang());
    }

    /**
     * The country of the mobile network the phone is on, so it is right when travelling; "" with
     * no network (the number is then 112). Needs no permission and is not the GPS location.
     */
    static String country(Context c) {
        TelephonyManager tm = c.getSystemService(TelephonyManager.class);
        String iso = tm == null ? null : tm.getNetworkCountryIso();
        return iso == null ? "" : iso;
    }

    /** "Call 112"; for a crisis, the crisis line first and the emergency number under it. */
    static LinearLayout buttons(Activity a, Emergency.Flag f) {
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        String country = country(a);
        String number = Emergency.number(country);
        boolean crisis = f.kind == Emergency.CRISIS;
        if (crisis) {
            String line = Emergency.crisisLine(country);
            add(a, col, Emergency.crisisLabel(f.lang, line), true, v -> {
                if (line.isEmpty()) {
                    open(a, new Intent(Intent.ACTION_VIEW, Uri.parse(Emergency.FIND_HELPLINE)),
                            Emergency.FIND_HELPLINE);
                } else {
                    dial(a, line);
                }
            });
        }
        add(a, col, Emergency.callLabel(f.lang, number), !crisis, v -> dial(a, number));
        return col;
    }

    private static void add(Activity a, LinearLayout col, String label, boolean main,
                            View.OnClickListener onClick) {
        Button b = new Button(a, null, 0, main ? R.style.PrimaryButton : R.style.SecondaryButton);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(main ? 18 : 16);
        b.setOnClickListener(onClick);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(a, main ? 60 : 52));
        lp.topMargin = Ui.dp(a, 10);
        col.addView(b, lp);
    }

    private static void dial(Activity a, String number) {
        open(a, new Intent(Intent.ACTION_DIAL,
                Uri.fromParts("tel", number.replace(" ", ""), null)), number);
    }

    private static void open(Activity a, Intent i, String fallback) {
        try {
            a.startActivity(i);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(a, fallback, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Keeps {@code slot} showing the warning for what the boxes say while someone types.
     *
     * @param setup the coach set-up's wording, where the text does go to the coach
     * @param now   also for the text already there
     */
    static void watch(Activity a, LinearLayout slot, boolean setup, boolean now,
                      EditText... boxes) {
        slot.setOrientation(LinearLayout.VERTICAL);
        slot.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        Handler handler = new Handler(Looper.getMainLooper());
        String[] shown = {""};
        Runnable update = () -> {
            Emergency.Flag worst = null;
            for (EditText box : boxes) {
                Emergency.Flag f = flag(box.getText().toString());
                if (f != null && (worst == null || f.kind > worst.kind)) {
                    worst = f;
                }
            }
            String key = worst == null ? "" : worst.kind + worst.lang;
            if (key.equals(shown[0]) || a.isDestroyed()) {
                return;
            }
            shown[0] = key;
            slot.removeAllViews();
            if (worst == null) {
                return;
            }
            // A set-up answer such as "dizzy spells" is seldom happening right now: words only.
            if (!setup || worst.kind != Emergency.SYMPTOM) {
                slot.addView(buttons(a, worst));
            }
            TextView t = Ui.text(a, setup ? Emergency.setupWarning(worst, country(a))
                    : Emergency.warning(worst, country(a)), 15, Ui.TEXT);
            t.setLineSpacing(0, 1.15f);
            t.setPadding(0, Ui.dp(a, 10), 0, Ui.dp(a, 6));
            slot.addView(t);
        };
        for (EditText box : boxes) {
            box.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int x, int y, int z) {
                }

                @Override
                public void onTextChanged(CharSequence s, int x, int y, int z) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    handler.removeCallbacks(update);
                    handler.postDelayed(update, TYPING_PAUSE_MS);
                }
            });
        }
        if (now) {
            update.run();
        }
    }
}

package com.enftc.hrbuzz;

import android.content.Context;
import android.telephony.TelephonyManager;

import java.util.Locale;

/**
 * The language and country {@link Emergency} needs, from the device. Apart from
 * {@link EmergencyUi} because the watch app shares the coach but not the phone's buttons.
 */
final class EmergencyPlace {

    private EmergencyPlace() {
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
}

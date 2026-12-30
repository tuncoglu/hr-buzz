package com.enftc.hrbuzz;

import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The words on the screen and in the voice, in the phone's language. The English text in the
 * code is the key: a language is one table of pairs ({@link Fr}), and anything missing from it
 * appears in English. Sports, goals and plan reasons are stored and sent to the coach in
 * English, and only translated where they are shown.
 *
 * To add a language: a table like {@link Fr}, a line in {@link #TABLES}, its code in {@link #LANGS}, its name in
 * {@link #coachLanguage} (and {@link #coachAddress}), and an entry in res/xml/locales.xml. I18nTest checks the table.
 */
public final class T {

    /** Every language the app is in, in the order the setting lists them. */
    static final String[] LANGS = {"en", "fr", "es"};

    private static final Map<String, Map<String, String>> TABLES = new HashMap<>();

    static {
        add("fr", Fr.TABLE);
        add("es", Es.TABLE);
    }

    /** Set by tests; null follows the phone. */
    static String forced;

    private T() {
    }

    private static void add(String lang, String[] pairs) {
        if (pairs.length == 0) {
            return;             // the watch app has no translations yet: it stays in English
        }
        Map<String, String> m = new HashMap<>(pairs.length);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            m.put(pairs[i], pairs[i + 1]);
        }
        TABLES.put(lang, m);
    }

    /** "fr" or "es" when the app has that language and the phone is set to it, else "en". */
    public static String lang() {
        String l = forced != null ? forced : Locale.getDefault().getLanguage();
        return TABLES.containsKey(l) ? l : "en";
    }

    /** A language's name in itself: "Fran\u00e7ais". */
    static String nameOf(String lang) {
        Locale l = Locale.forLanguageTag(lang);
        String name = l.getDisplayLanguage(l);
        return name.substring(0, 1).toUpperCase(l) + name.substring(1);
    }

    /** For dates and numbers that sit in translated text. */
    public static Locale locale() {
        String l = lang();
        if ("en".equals(l)) {
            return Locale.ENGLISH;
        }
        Locale phone = Locale.getDefault();         // fr-CA keeps its own voice
        return phone.getLanguage().equals(l) ? phone : Locale.forLanguageTag(l);
    }

    /** For the voice guidance. */
    public static Locale voice() {
        return "en".equals(lang()) ? Locale.UK : locale();
    }

    /** The text in the phone's language. */
    public static String s(String english) {
        if (english == null) {
            return null;
        }
        Map<String, String> table = TABLES.get(lang());
        String t = table == null ? null : table.get(english);
        if (t != null) {
            return t;
        }
        int bar = english.indexOf('|');         // "Off|digestion" tells two "Off"s apart
        return bar < 0 ? english : english.substring(0, bar);
    }

    /** Each of them in the phone's language. */
    public static String[] all(String[] english) {
        String[] out = new String[english.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = s(english[i]);
        }
        return out;
    }

    /** As {@link #s}, with values filled in; a translation may reorder them (%1$s). */
    public static String f(String english, Object... args) {
        return String.format("en".equals(lang()) ? Locale.ROOT : locale(), s(english), args);
    }

    /** A number already written with a point ("5.20"), with a comma where that is usual (not in Mexico). */
    public static String n(String number) {
        return "en".equals(lang()) ? number : number.replace('.',
                DecimalFormatSymbols.getInstance(locale()).getDecimalSeparator());
    }

    /** "82%", or "82 %" where that is usual. */
    public static String pct(Object number) {
        return T.f("%s%%", number);
    }

    /** What the coach is told to write in: "French", or null for English. */
    static String coachLanguage() {
        switch (lang()) {
            case "fr":
                return "French";
            case "es":
                return "Spanish";
            default:
                return null;
        }
    }

    /** How the app addresses the person in that language, so the coach does the same. */
    static String coachAddress() {
        return "es".equals(lang()) ? "Address them informally, as \"tú\"," : "Address them politely";
    }
}

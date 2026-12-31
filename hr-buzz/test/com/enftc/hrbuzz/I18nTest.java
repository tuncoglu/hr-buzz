package com.enftc.hrbuzz;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Every text the app shows has a translation, and every translation still has its text. */
public class I18nTest {

    private static final String LIT = "\"(?:[^\"\\\\]|\\\\.)*\"";
    private static final Pattern CALL = Pattern.compile(
            "\\bT\\.([sf])\\(\\s*(" + LIT + "(?:\\s*\\+\\s*" + LIT + ")*)");
    /** Texts kept in English in an array or constant and translated where they are shown. */
    private static final Pattern LISTS = Pattern.compile("\\b(GOALS|AROUND|SPORTS|NAMES|ZONE_NAMES"
            + "|FEELINGS|TALK|SLEPT|GUT|LABELS|VOICE_LABELS|CUE_LABELS|REASONS|WHY_PLAN|WHY_REST"
            + "|IMPROVING)\\s*=\\s*([^;]*);");
    private static final Pattern PLACEHOLDER =
            Pattern.compile("%(\\d\\$)?[-+,0-9.]*([a-zA-Z])");
    /** Reach T.s through a variable: answers from the watch, move levels, a gait's other name. */
    private static final String[] BY_VARIABLE = {
            "the watch could not read the setup", "update HR Buzz on the watch first",
            "there was no key in it", "the watch could not store the key",
            "no watch with HR Buzz is connected", "Wear OS is not set up on this phone",
            "the watch did not answer. Is it connected, with HR Buzz updated?",
            "sedentary", "lightly active", "active", "unknown", "riding"};

    private static int failures;

    private static void check(String what, boolean ok) {
        if (!ok) {
            failures++;
            System.out.println("FAIL " + what);
        }
    }

    private static String value(String literals) {
        StringBuilder sb = new StringBuilder();
        Matcher m = Pattern.compile(LIT).matcher(literals);
        while (m.find()) {
            String s = m.group();
            for (int i = 1; i < s.length() - 1; i++) {
                char c = s.charAt(i);
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                c = s.charAt(++i);
                if (c == 'u') {
                    sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                    i += 4;
                } else {
                    sb.append(c == 'n' ? '\n' : c == 't' ? '\t' : c);
                }
            }
        }
        return sb.toString();
    }

    /** Text shown -> is it a format (T.f). */
    private static Map<String, Boolean> used() throws java.io.IOException {
        Map<String, Boolean> out = new TreeMap<>();
        try (DirectoryStream<Path> dir = Files.newDirectoryStream(
                Path.of("src/com/enftc/hrbuzz"), "*.java")) {
            for (Path p : dir) {
                String name = p.getFileName().toString();
                String src = Files.readString(p);
                if (name.equals("Fr.java") || name.equals("Es.java")) {
                    continue;
                }
                Matcher m = CALL.matcher(src);
                while (m.find()) {
                    out.merge(value(m.group(2)), m.group(1).equals("f"), (a, b) -> a || b);
                }
                m = LISTS.matcher(src);
                while (m.find()) {
                    // CoachLogic's own lists are what the model is told, never shown
                    if (name.equals("CoachLogic.java") && !m.group(1).matches("WHY.*|IMPROVING")) {
                        continue;
                    }
                    Matcher l = Pattern.compile(LIT).matcher(m.group(2));
                    while (l.find()) {
                        String v = value(l.group());
                        if (!v.isEmpty() && !v.startsWith("com.") && !v.equals("talk")) {
                            out.putIfAbsent(v, false);
                        }
                    }
                }
            }
        }
        Matcher x = Pattern.compile("android:(?:text|hint)=\"([^\"@]*[a-z]{2}[^\"]*)\"").matcher(
                Files.readString(Path.of("res/layout/activity_main.xml")));
        while (x.find()) {
            out.putIfAbsent(x.group(1).replace("&amp;", "&"), false);
        }
        for (String s : BY_VARIABLE) {
            out.putIfAbsent(s, false);
        }
        CoachLogic.ChipState st = new CoachLogic.ChipState();
        for (int i = 0; i < 16; i++) {
            st.hasPlan = (i & 1) > 0;
            st.rest = (i & 2) > 0;
            st.done = (i & 4) > 0;
            st.hardWeek = (i & 8) > 0;
            for (String s : CoachLogic.suggestions(st)) {
                out.putIfAbsent(s, false);
            }
        }
        return out;
    }

    private static List<String> placeholders(String s) {
        List<String> out = new ArrayList<>();
        Matcher m = PLACEHOLDER.matcher(s.replace("%%", ""));
        while (m.find()) {
            out.add(m.group());
        }
        return out;
    }

    private static void table(String lang, String[] pairs, Map<String, Boolean> used) {
        Map<String, String> t = new HashMap<>();
        check(lang + ": pairs", pairs.length % 2 == 0);
        for (int i = 0; i < pairs.length; i += 2) {
            check(lang + ": twice: " + pairs[i], t.put(pairs[i], pairs[i + 1]) == null);
            check(lang + ": empty: " + pairs[i], !pairs[i + 1].isBlank());
            check(lang + ": no longer used: " + pairs[i], used.containsKey(pairs[i]));
        }
        for (Map.Entry<String, Boolean> e : used.entrySet()) {
            String en = e.getKey();
            String tr = t.get(en);
            check(lang + ": missing: " + en, tr != null);
            if (tr == null) {
                continue;
            }
            if (e.getValue()) {
                List<String> want = placeholders(en);
                List<String> got = placeholders(tr);
                if (tr.contains("$")) {
                    check(lang + ": placeholders: " + en, want.size() == got.size());
                } else {
                    check(lang + ": placeholders: " + en, want.equals(got));
                }
                Object[] args = new Object[want.size()];
                for (int i = 0; i < args.length; i++) {
                    char kind = want.get(i).charAt(want.get(i).length() - 1);
                    args[i] = kind == 'd' ? (Object) 7 : kind == 'f' ? (Object) 7.5 : "x";
                }
                try {
                    String shown = String.format(java.util.Locale.ROOT, tr, args);
                    check(lang + ": stray %%: " + en, !shown.contains("%%"));
                } catch (RuntimeException bad) {
                    check(lang + ": does not format: " + en + " (" + bad + ")", false);
                }
            } else {
                check(lang + ": %% in a plain text: " + en, !tr.contains("%%"));
            }
            boolean opens = Character.isWhitespace(en.charAt(0));
            check(lang + ": space at the start: " + en,
                    !opens || Character.isWhitespace(tr.charAt(0)));
            check(lang + ": space at the end: " + en,
                    Character.isWhitespace(en.charAt(en.length() - 1))
                            == Character.isWhitespace(tr.charAt(tr.length() - 1)));
        }
    }

    private static void is(String what, String want, String got) {
        check(what + ": expected " + want + ", got " + got,
                want.equals(got.replace('\u00a0', ' ')));
    }

    /** French to English: new answers and today's plan follow, whatever is in the history. */
    private static void languageChange() {
        java.util.Map<String, Object> brief = Json.map("athlete", Json.map("age", 40));
        java.util.List<String[]> french = new java.util.ArrayList<>();
        french.add(new String[]{"coach", "Bonjour, une sortie facile aujourd'hui."});
        CoachLogic.SessionInfo si = new CoachLogic.SessionInfo();
        si.sport = "Running";
        String[][] langs = {{"en", "English"}, {"fr", "French"}, {"es", "Spanish"}};
        for (String[] l : langs) {
            T.forced = l[0];
            String rule = "Write every text in " + l[1];
            String ask = CoachLogic.askPrompt(brief, french, "How am I doing?");
            check("chat in " + l[1], ask.lastIndexOf(rule) > ask.indexOf("Bonjour"));
            check("plan in " + l[1], CoachLogic.planPrompt(brief, "test").contains(rule));
            check("debrief in " + l[1], CoachLogic.debriefPrompt(brief, si, null).contains(rule));
        }

        T.forced = "fr";
        CoachLogic.Plan p = new CoachLogic.Plan();
        p.date = "2026-12-31";
        p.message = "Une sortie facile.";
        p.title = "Course facile";
        p.lang = "fr";
        CoachLogic.Step step = new CoachLogic.Step();
        step.name = "\u00c9chauffement";
        step.minutes = 25;
        step.zoneLow = 1;
        step.zoneHigh = 2;
        p.steps.add(step);
        CoachLogic.Day day = new CoachLogic.Day();
        day.date = "2027-01-01";
        day.title = "Repos";
        p.week.add(day);
        p.adjusted.add("Raccourci");
        check("same language", !CoachLogic.inOldLanguage(p));
        T.forced = "en";
        check("old language, also in a copy", CoachLogic.inOldLanguage(CoachLogic.copy(p)));
        check("medical wording is left alone",
                !CoachLogic.inOldLanguage(CoachLogic.restPlan("2026-12-31", "Repos")));
        check("translates to English", CoachLogic.translatePrompt(p).contains("into English")
                && CoachLogic.translatePrompt(p).contains("exactly 6 texts"));
        java.util.Map<String, Object> answer = Json.map("texts", java.util.Arrays.<Object>asList(
                "An easy run.", "Easy run", "Warm-up", "", "Rest", "Shortened"));
        CoachLogic.Plan en = CoachLogic.withTexts(p, answer);
        check("translated", en != null && en.title.equals("Easy run")
                && en.steps.get(0).name.equals("Warm-up") && en.week.get(0).title.equals("Rest")
                && en.adjusted.get(0).equals("Shortened") && !CoachLogic.inOldLanguage(en));
        check("the training is untouched", en != null && en.totalMinutes() == 25
                && en.steps.get(0).zoneHigh == 2 && en.sport.equals(p.sport));
        check("an answer that does not fit", CoachLogic.withTexts(p,
                Json.map("texts", java.util.Arrays.<Object>asList("An easy run."))) == null);
    }

    public static void main(String[] args) throws Exception {
        Map<String, Boolean> used = used();
        check("texts found: " + used.size(), used.size() > 650);
        table("fr", Fr.TABLE, used);
        table("es", Es.TABLE, used);

        String locales = Files.readString(Path.of("res/xml/locales.xml"));
        check("languages in Android's list", locales.split("<locale ").length - 1 == T.LANGS.length);
        for (String lang : T.LANGS) {
            check("Android's list has " + lang, locales.contains("android:name=\"" + lang + "\""));
            T.forced = lang;
            is("a table for " + lang, lang, T.lang());
        }
        is("a language's own name", "Fran\u00e7ais", T.nameOf("fr"));
        is("a language's own name", "Espa\u00f1ol", T.nameOf("es"));

        T.forced = "de";
        is("a language without a table stays English", "Running", T.s("Running"));
        check("no language for the coach", CoachLogic.system().equals(CoachLogic.SYSTEM));
        is("the two Offs", "Off", T.s("Off|digestion"));

        T.forced = "fr";
        is("text", "Course", T.s("Running"));
        is("the two Offs", "Pas terrible", T.s("Off|digestion"));
        is("unknown text", "Something new", T.s("Something new"));
        is("km", "5,20", Training.km(5200));
        is("whole km", "11", CoachLogic.kmText(11));
        is("percent", "82 %", T.pct(82));
        is("weekday", "mer.", CoachLogic.weekday("2026-12-30"));
        is("announcement", "12 minutes. 2,31 kilom\u00e8tres. Allure 6 05. "
                + "Fr\u00e9quence cardiaque 142, zone 3.",
                Training.announcement(12 * 60000L, 2310, 1000 / 365.0, true, 142, 3));
        is("plan announcement", "\u00c9tape 2 sur 4. 3 minutes restantes. "
                + "Fr\u00e9quence cardiaque 150, au-dessus de la cible. Ralentissez.",
                Training.planAnnouncement(2, 4, 170000, 150, 1, false, 0));

        String system = CoachLogic.system();
        check("the coach writes French", system.contains("in plain French")
                && !system.contains("in plain English") && system.contains("in French"));
        CoachLogic.Plan rest = CoachLogic.notToday(null, "2026-12-30");
        is("rest day", "Jour de repos", rest.title);
        check("a rest day is still rest", rest.rest);
        String[] changes = {"J'ai mal dormi", "je n'ai qu'une demi-heure", "Reporte \u00e0 demain",
                "Rends la s\u00e9ance plus facile", "je suis crev\u00e9", "j'ai des courbatures",
                "Peux-tu d\u00e9caler la s\u00e9ance ?", "je suis fatigu\u00e9e", "un truc moins long"};
        for (String s : changes) {
            check("may change training: " + s, CoachLogic.needsThinking(s));
        }
        for (String s : new String[]{"C'est quoi la zone 3 ?", "Est-ce que je progresse ?",
                "Bonjour", "Pourquoi courir lentement ?"}) {
            check("a plain question: " + s, !CoachLogic.needsThinking(s));
        }
        for (String s : new String[]{"I only have 20 minutes", "Make it easier",
                "Move today to tomorrow", "My legs are sore", "I feel tired"}) {
            check("chip may change training: " + T.s(s), CoachLogic.needsThinking(T.s(s)));
        }

        T.forced = "es";
        is("text", "Correr", T.s("Running"));
        is("the two Offs", "Regular", T.s("Off|digestion"));
        is("km", "5,20", Training.km(5200));
        is("percent", "82 %", T.pct(82));
        is("announcement", "12 minutos. 2,31 kil\u00f3metros. Ritmo 6 05. Pulso 142, zona 3.",
                Training.announcement(12 * 60000L, 2310, 1000 / 365.0, true, 142, 3));
        is("plan announcement", "Paso 2 de 4. 3 minutos restantes. Pulso 150, por encima del "
                + "objetivo. Baja el ritmo.",
                Training.planAnnouncement(2, 4, 170000, 150, 1, false, 0));
        system = CoachLogic.system();
        check("the coach writes Spanish, as tu", system.contains("in plain Spanish")
                && !system.contains("in plain English") && system.contains("t\u00fa")
                && !system.contains("politely"));
        is("rest day", "D\u00eda de descanso", CoachLogic.notToday(null, "2026-12-30").title);
        for (String s : new String[]{"He dormido mal", "solo tengo media hora",
                "P\u00e1salo a ma\u00f1ana", "Haz la sesi\u00f3n m\u00e1s suave", "estoy reventada",
                "tengo agujetas", "\u00bfPuedes aplazar la sesi\u00f3n?", "algo menos largo"}) {
            check("may change training: " + s, CoachLogic.needsThinking(s));
        }
        for (String s : new String[]{"\u00bfQu\u00e9 es la zona 3?", "\u00bfEstoy mejorando?",
                "Hola", "\u00bfPor qu\u00e9 correr despacio?"}) {
            check("a plain question: " + s, !CoachLogic.needsThinking(s));
        }
        for (String s : new String[]{"I only have 20 minutes", "Make it easier",
                "Move today to tomorrow", "My legs are sore", "I feel tired"}) {
            check("chip may change training: " + T.s(s), CoachLogic.needsThinking(T.s(s)));
        }
        java.util.Locale phone = java.util.Locale.getDefault();
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag("es-MX"));
        is("km in Mexico", "5.20", Training.km(5200));
        is("format in Mexico", "3.5 %  x", T.f("%.1f%%  %s", 3.5, "x"));
        java.util.Locale.setDefault(phone);

        languageChange();

        T.forced = null;
        System.out.println(failures == 0 ? "I18nTest ok (" + used.size() + " texts)"
                : failures + " I18nTest check(s) FAILED");
        System.exit(failures == 0 ? 0 : 1);
    }
}

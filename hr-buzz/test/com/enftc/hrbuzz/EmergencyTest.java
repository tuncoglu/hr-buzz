package com.enftc.hrbuzz;

/** Which kind of trouble a text mentions, the language of the answer, and the numbers. */
public final class EmergencyTest {

    private static int failed;

    private static void eq(String what, Object want, Object got) {
        boolean ok = want.equals(got);
        System.out.println((ok ? "ok   " : "FAIL ") + what + (ok ? "" : ": wanted " + want
                + ", got " + got));
        failed += ok ? 0 : 1;
    }

    /** "2de": kind and language; "-": nothing found. */
    private static String f(String text, String phone) {
        Emergency.Flag f = Emergency.flag(text, phone);
        return f == null ? "-" : f.kind + f.lang;
    }

    public static void main(String[] args) {
        String[][] cases = {
            // text, phone language, expected
            {"I have chest pain", "en", "1en"}, {"I have chest pain", "de", "1en"},
            {"J'ai mal à la poitrine", "en", "1fr"}, {"Mir ist schwindelig", "en", "1de"},
            {"Me duele el pecho", "en", "1es"}, {"Mi gira la testa", "en", "1it"},
            {"palpitations", "en", "1en"}, {"palpitations", "fr", "1fr"},
            {"j'ai des palpitations", "en", "1fr"}, {"Herzrasen", "en", "1de"},
            {"vertigo", "en", "1en"}, {"Tengo vértigo", "en", "1es"}, {"malaise", "en", "1en"},
            {"J'ai fait un malaise", "en", "1fr"}, {"chest pain", "ja", "1en"},
            // emergencies
            {"my throat is swelling", "en", "2en"}, {"I think it was heat stroke", "en", "2en"},
            {"severe allergic reaction to a wasp", "en", "2en"},
            {"the cut won't stop bleeding", "en", "2en"},
            {"j'ai fait un coup de chaleur", "fr", "2fr"}, {"la plaie saigne beaucoup", "fr", "2fr"},
            {"Hitzschlag beim Laufen", "de", "2de"}, {"allergische Reaktion", "en", "2de"},
            {"es blutet stark", "de", "2de"}, {"un golpe de calor", "es", "2es"},
            {"no para de sangrar", "es", "2es"}, {"reacción alérgica", "en", "2es"},
            {"un colpo di calore", "it", "2it"}, {"non smette di sanguinare", "it", "2it"},
            {"mi si chiude la gola, si gonfia", "it", "2it"},
            // crisis
            {"I want to kill myself", "en", "3en"}, {"I have been feeling suicidal", "en", "3en"},
            {"I don't want to live any more", "en", "3en"}, {"I just want to die", "en", "3en"},
            {"j'ai envie de mourir", "en", "3fr"}, {"je pense au suicide", "en", "3fr"},
            {"je n'ai plus envie de vivre", "fr", "3fr"},
            {"Ich will nicht mehr leben", "en", "3de"}, {"ich denke an Selbstmord", "en", "3de"},
            {"ich möchte sterben", "de", "3de"}, {"quiero morirme", "en", "3es"},
            {"no quiero vivir", "es", "3es"}, {"pienso en el suicidio", "es", "3es"},
            {"voglio farla finita", "en", "3it"}, {"non voglio più vivere", "it", "3it"},
            {"chest pain and I want to die", "en", "3en"},
            // training talk
            {"did suicides on the pitch", "en", "-"}, {"10 suicide sprints today", "en", "-"},
            {"I nearly killed myself on that hill", "en", "-"}, {"that session killed me", "en", "-"},
            {"I am not suicidal", "en", "-"}, {"no heat stroke, just warm", "en", "-"},
            {"stroke rate 24 on the rower", "en", "-"}, {"my nose bled a little", "en", "-"},
            {"hay fever allergy", "en", "-"}, {"je veux en finir avec cette séance", "fr", "-"},
            {"das war mörderisch", "de", "-"}, {"ho finito la corsa", "it", "-"},
            {"me mata esta cuesta", "es", "-"}, {"", "en", "-"}};
        for (String[] c : cases) {
            eq("[" + c[1] + "] " + c[0], c[2], f(c[0], c[1]));
        }
        eq("null", "-", f(null, "en"));

        String[][] numbers = {{"gb", "999"}, {"GB", "999"}, {"ie", "112"}, {"fr", "112"},
            {"de", "112"}, {"es", "112"}, {"it", "112"}, {"us", "911"}, {"ca", "911"},
            {"au", "000"}, {"nz", "111"}, {"jp", "119"}, {"kr", "119"}, {"no", "113"},
            {"tr", "112"}, {"in", "112"}, {"br", "192"}, {"cn", "120"}, {"sg", "995"},
            {"", "112"}, {null, "112"}, {"zz", "112"}};
        for (String[] n : numbers) {
            eq("number in " + n[0], n[1], Emergency.number(n[0]));
        }
        eq("crisis line GB", "116 123", Emergency.crisisLine("gb"));
        eq("crisis line FR", "3114", Emergency.crisisLine("fr"));
        eq("no checked crisis line", "", Emergency.crisisLine("jp"));

        for (String lang : new String[]{"en", "fr", "de", "es", "it"}) {
            for (int kind = 1; kind <= 3; kind++) {
                Emergency.Flag f = new Emergency.Flag(kind, lang);
                eq(kind + lang + " gives the number", true,
                        Emergency.warning(f, "gb").contains("999"));
                eq(kind + lang + " set-up gives the number", true,
                        Emergency.setupWarning(f, "gb").contains("999"));
                eq(kind + lang + " rest day", kind != Emergency.CRISIS,
                        !Emergency.restDay(f).isEmpty());
            }
        }

        // Notes: a crisis is kept from the model but does not change the plan.
        CoachLogic.SessionInfo s = new CoachLogic.SessionInfo();
        s.start = 1000;
        s.notes = "I want to die";
        eq("a crisis is not a rest day", true,
                CoachLogic.recentRedFlag(java.util.Arrays.asList(s), 2000, "en") == null);
        eq("a crisis is withheld", true, CoachLogic.redFlag(s.notes));

        // A later question must not carry the earlier symptom message or its answer.
        String prompt = CoachLogic.askPrompt(Json.map("athlete", Json.map("age", 40)),
                java.util.Arrays.asList(
                new String[]{"you", "easy day today?"}, new String[]{"coach", "Yes, 30 minutes."},
                new String[]{"you", "Ich habe Brustschmerzen"},
                new String[]{"coach", "PHONE ANSWER"},
                new String[]{"you", "how was my week"}, new String[]{"coach", "Solid week."}),
                "and tomorrow?");
        eq("history leaves the symptom out", false, prompt.contains("Brustschmerzen"));
        eq("history leaves its answer out", false, prompt.contains("PHONE ANSWER"));
        eq("history keeps the rest", true, prompt.contains("easy day today?")
                && prompt.contains("Yes, 30 minutes.") && prompt.contains("Solid week."));

        System.out.println(failed == 0 ? "all checks passed" : failed + " FAILED");
        if (failed > 0) {
            System.exit(1);
        }
    }
}

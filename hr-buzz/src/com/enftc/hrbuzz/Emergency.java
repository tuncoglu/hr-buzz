package com.enftc.hrbuzz;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * What the app says when someone writes about a symptom, an emergency or suicidal thoughts:
 * which of the three it is, the warning in the language they wrote in, and the number to call
 * in the country they are in. It is a word list, so it can miss things; the app never calls by
 * itself (EmergencyUi opens the dialler with the number filled in).
 */
public final class Emergency {

    /** A symptom that needs a doctor: chest pain, fainting, dizziness, palpitations... */
    public static final int SYMPTOM = 1;
    /** A severe allergic reaction, heat stroke or heavy bleeding. */
    public static final int URGENT = 2;
    /** Suicidal thoughts: a crisis line, and nothing about training. */
    public static final int CRISIS = 3;

    public static final String FIND_HELPLINE = "https://findahelpline.com";

    private static final String[] LANGS = {"en", "fr", "de", "es", "it"};

    public static final class Flag {
        public final int kind;
        /** en, fr, de, es or it: the language to answer in. */
        public final String lang;

        Flag(int kind, String lang) {
            this.kind = kind;
            this.lang = lang;
        }
    }

    private Emergency() {
    }

    // --------------------------------------------------------------- word lists

    // Same order as LANGS. Matched against CoachLogic.plain(): lower case, no accents.
    private static final String NEAR = "[\\s'-]+(?:\\w+[\\s'-]+){0,3}";

    private static final Pattern[] URGENT_WORDS = compile(
            "\\ban(a|o)ph[yi]la\\w*|\\ballergic reaction|\\bthroat" + NEAR
                    + "(closing|swelling|swollen)\\b|\\bheat ?stroke\\b"
                    + "|\\bbleeding (heavily|badly|a lot)|\\b(heavy|severe) bleeding"
                    + "|\\b(won.?t|can.?t|doesn.?t|will not) stop (the )?bleeding",
            "\\breactions? allergiques?|\\banaphyla\\w*|\\bgorge" + NEAR + "(gonfl\\w*|serre\\w*|ferme)\\b"
                    + "|\\bcoup de chaleur|\\bhemorragi\\w*|\\bsaign\\w* (beaucoup|abondamment)"
                    + "|\\barrete pas de saigner",
            "\\ballergische\\w* (reaktion|schock)|\\banaphyla\\w*|\\bhals" + NEAR
                    + "(schwillt|geschwollen|zu)\\b|\\bhitzschlag|\\bblut\\w* (sehr )?stark"
                    + "|\\bstarke blutung|\\bnicht auf zu bluten",
            "\\breaccion alergica|\\banafila\\w*|\\bgarganta" + NEAR + "(hincha\\w*|cierra|cerrando)\\b"
                    + "|\\bgolpe de calor|\\bhemorragia|\\bsangr\\w* mucho|\\bno para de sangrar"
                    + "|\\b(hincha|cierra) la garganta",
            "\\breazione allergica|\\banafila\\w*|\\bgola" + NEAR + "(gonfi\\w*|chiude\\w*)\\b"
                    + "|\\bcolpo di calore|\\bemorragi\\w*|\\bsanguin\\w* (molto|tanto)"
                    + "|\\bnon smette di sanguinare"
                    + "|\\b(gonfia|chiude) la gola");

    // "Suicides" and "suicide sprints" are a running drill.
    private static final Pattern[] CRISIS_WORDS = compile(
            "\\bsuicidal\\b|\\bsuicide\\b(?! (run|sprint|drill|shuttle|interval))"
                    + "|\\b(kill|hang|harm) myself|\\b(end|ending) my (own )?life|\\b(take|taking) my own life"
                    + "|\\bi (just )?(want|wanted) to die\\b|\\bwish i (was|were) dead|\\bbetter off dead"
                    + "|\\b(don.?t|do not) want to (live|be alive)\\b|\\bself.?harm\\w*",
            "\\bsuicid(e|er|aires?)\\b(?! sprint)|\\bme tuer\\b|\\ben finir avec (la|ma) vie"
                    + "|\\b(envie de|veux) mourir|\\b(plus|pas) (envie de )?vivre|\\bfin a (mes jours|ma vie)",
            "\\bsuizid\\w*|\\bselbstmord\\w*|\\bmich umbringen|\\bmich umzubringen|\\bmir das leben nehmen"
                    + "|\\b(will|mochte|moechte) (\\w+ )?sterben|\\bnicht mehr leben",
            "\\bsuicid(io|arme|as?)\\b|\\bmatarme\\b|\\bquitarme la vida|\\bquiero morir(me)?\\b"
                    + "|\\bno quiero (seguir )?viv(ir|iendo)\\b|\\bacabar con mi vida",
            "\\bsuicid(io|armi|a)\\b|\\buccidermi|\\bammazzarmi|\\btogliermi la vita|\\bfarla finita"
                    + "|\\bvoglio morire|\\bnon voglio (piu )?vivere");

    private static Pattern[] compile(String... p) {
        Pattern[] out = new Pattern[p.length];
        for (int i = 0; i < p.length; i++) {
            out[i] = Pattern.compile(p[i]);
        }
        return out;
    }

    /**
     * The most serious thing a text mentions, or null.
     *
     * @param phoneLang the phone's language ("de"): settles texts of one shared word
     */
    public static Flag flag(String text, String phoneLang) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String t = CoachLogic.plain(text);
        int kind = CRISIS;
        boolean[] in = found(CRISIS_WORDS, t);
        if (in == null) {
            kind = URGENT;
            in = found(URGENT_WORDS, t);
        }
        if (in == null) {
            kind = SYMPTOM;
            in = found(CoachLogic.SYMPTOMS, t);
        }
        return in == null ? null : new Flag(kind, language(t, in, phoneLang));
    }

    /** Which languages' lists match; null: none. */
    private static boolean[] found(Pattern[] lists, String t) {
        boolean[] in = new boolean[lists.length];
        boolean any = false;
        for (int i = 0; i < lists.length; i++) {
            in[i] = CoachLogic.mentions(lists[i], t, i == 0);
            any |= in[i];
        }
        return any ? in : null;
    }

    private static final String[] COMMON = {
            "i i'm im my the is was have had feel felt and in on after it am when with just this",
            "je j'ai ai mon ma mes la le les dans des du une un au et est suis pas en j ce depuis",
            "ich mein meine meiner mir mich ist habe hatte der die das im und bei nicht war auf bin seit",
            "me mi el la en los tengo estoy un una de y muy he al se desde que con ayer",
            "ho mi il la al mia mio sono un una di e che non ieri alla da con mentre"};

    /** Everyday words decide; the list that matched and the phone's language settle the rest. */
    private static String language(String t, boolean[] matched, String phoneLang) {
        String[] words = t.split("[^a-z']+");
        double best = -1;
        String lang = "en";
        for (int i = 0; i < LANGS.length; i++) {
            Set<String> common = new HashSet<>(Arrays.asList(COMMON[i].split(" ")));
            double score = matched[i] ? (i == 0 ? 0.5 : 1) : 0;
            if (LANGS[i].equals(phoneLang)) {
                score += 0.9;
            }
            for (String w : words) {
                if (common.contains(w)) {
                    score++;
                }
            }
            if (score > best) {
                best = score;
                lang = LANGS[i];
            }
        }
        return lang;
    }

    // ------------------------------------------------------------------ numbers

    /**
     * Ambulance numbers of the countries where it is not 112, from Android's own emergency
     * number list (AOSP packages/services/Telephony, ecc/input/eccdata.txt, read 2026-12-30).
     * Differences: Korea is 119 (the list has 119 for fire only) and New Zealand 111 (it takes
     * 112 as well). A country with no short ambulance number in it gets 112, which GSM phones
     * treat as an emergency call everywhere.
     */
    private static final String NUMBERS = "000:AU 003:TM 101:IL,PS 102:MV,NP 103:BY,KG,KZ,MN,TJ,UA,UZ 104:CU 110:LK"
            + ",PE,SY,TL 111:NR,NZ,PG,TK 113:GW,NO 114:MU 115:IR,PK,SR,VN 116:AD,GM,HT "
            + "117:CF,MG,MZ 118:BO,ID,MR,SM,VA 119:CM,JP,KH,KR,TW 1195:LA 120:CN 121:LS"
            + " 123:CO,EG,GT 124:BA,ME 127:AL 128:NI 130:CV,IQ 131:CL 15:GF,GP,ML,NC,NE"
            + ",PF,PM,RE,SN,WF 150:MA 1515:LY 1548:DZ 1669:TH 177:GA 18:BF,DJ 185:CI 19"
            + "0:GI,TN 192:BR,MM 193:GH 194:KI,MK,RS,XK 199:NG,YE 333:SD 511:BB 888:SO "
            + "903:MD 911:AG,AI,AM,AR,AS,AW,BM,BZ,CA,CR,DM,DO,EC,FJ,FM,GD,GU,HN,JO,KN,K"
            + "Y,LC,LR,MH,MP,MX,PA,PH,PR,PW,PY,SB,SH,SV,SZ,TC,TV,US,UY,VC,VE,VG,VI,WS 9"
            + "13:GY 919:BS 933:TO 990:TT 991:BN,ET,ZM 995:SG 997:BW,SA 998:AE,MW 999:B"
            + "D,BH,CK,FK,GB,HK,KE,MO,MY,NU,QA,SC,SL,SS,UG,ZW 9999:OM";

    private static final Map<String, String> BY_COUNTRY = new HashMap<>();

    static {
        for (String entry : NUMBERS.split(" ")) {
            int colon = entry.indexOf(':');
            for (String iso : entry.substring(colon + 1).split(",")) {
                BY_COUNTRY.put(iso, entry.substring(0, colon));
            }
        }
    }

    private static String iso(String country) {
        return country == null ? "" : country.trim().toUpperCase(Locale.ROOT);
    }

    /** The number for an ambulance in a country ("gb"); 112 when unknown. */
    public static String number(String country) {
        String n = BY_COUNTRY.get(iso(country));
        return n == null ? "112" : n;
    }

    /**
     * A crisis line that is free or local and answers day and night, as people write it; ""
     * where none was checked (the app then offers findahelpline.com). Checked 2026-12-30.
     */
    public static String crisisLine(String country) {
        switch (iso(country)) {
            case "GB":
            case "IE":
                return "116 123";           // Samaritans
            case "FR":
                return "3114";
            case "DE":
                return "0800 111 0 111";    // TelefonSeelsorge
            case "AT":
                return "142";
            case "CH":
                return "143";
            case "ES":
                return "024";
            case "IT":
                return "02 2327 2327";      // Telefono Amico, day and night since September 2026
            case "US":
            case "CA":
                return "988";
            case "AU":
                return "13 11 14";
            default:
                return "";
        }
    }

    // -------------------------------------------------------------------- words

    private static String pick(String lang, String en, String fr, String de, String es, String it) {
        switch (lang) {
            case "fr":
                return fr;
            case "de":
                return de;
            case "es":
                return es;
            case "it":
                return it;
            default:
                return en;
        }
    }

    /** The warning itself, with the number of the country they are in. */
    public static String warning(Flag f, String country) {
        String n = number(country);
        if (f.kind == CRISIS) {
            return pick(f.lang,
                    "I'm sorry you are going through this. You don't have to face it alone: please "
                            + "talk to someone now, a crisis line or a person you trust. If you "
                            + "are in danger right now, call " + n + ".",
                    "Je suis d\u00e9sol\u00e9 que vous traversiez cela. Vous n'\u00eates pas seul(e) : parlez-en "
                            + "maintenant \u00e0 une ligne d'\u00e9coute ou \u00e0 une personne de confiance. En "
                            + "cas de danger imm\u00e9diat, appelez le " + n + ".",
                    "Es tut mir leid, dass du das durchmachst. Du musst damit nicht allein sein: "
                            + "Sprich jetzt mit einem Krisentelefon oder mit jemandem, dem du "
                            + "vertraust. Wenn du gerade in Gefahr bist, ruf " + n + " an.",
                    "Siento que est\u00e9s pasando por esto. No tienes que afrontarlo a solas: habla ahora "
                            + "con una l\u00ednea de ayuda o con alguien de confianza. Si est\u00e1s en "
                            + "peligro en este momento, llama al " + n + ".",
                    "Mi dispiace che tu stia passando questo momento. Non devi affrontarlo da solo o da "
                            + "sola: parla adesso con una linea di ascolto o con una persona di cui "
                            + "ti fidi. Se sei in pericolo in questo momento, chiama il " + n + ".");
        }
        if (f.kind == URGENT) {
            return pick(f.lang,
                    "This could be an emergency. Stop now, and if it is happening to you or someone "
                            + "near you, call " + n + ".",
                    "Cela peut \u00eatre une urgence. Arr\u00eatez-vous, et si cela vous arrive maintenant, \u00e0 "
                            + "vous ou \u00e0 quelqu'un pr\u00e8s de vous, appelez le " + n + ".",
                    "Das kann ein Notfall sein. H\u00f6r sofort auf, und wenn es gerade dir oder jemandem "
                            + "in deiner N\u00e4he passiert, ruf " + n + " an.",
                    "Esto puede ser una emergencia. Para ahora y, si te est\u00e1 pasando a ti o a alguien "
                            + "cercano, llama al " + n + ".",
                    "Potrebbe essere un'emergenza. Fermati subito e, se sta succedendo a te o a qualcuno "
                            + "vicino a te, chiama il " + n + ".");
        }
        return pick(f.lang,
                "Please stop training for now. Chest pain, fainting, dizziness, a racing or irregular "
                        + "heartbeat or unusual breathlessness need a doctor, not a coach. If it is "
                        + "happening right now or feels severe, call " + n + ".",
                "Arr\u00eatez l'entra\u00eenement pour le moment. Une douleur \u00e0 la poitrine, un \u00e9vanouissement, "
                        + "des vertiges, un c\u0153ur qui s'emballe ou irr\u00e9gulier, ou un essoufflement "
                        + "inhabituel rel\u00e8vent d'un m\u00e9decin, pas d'un coach. Si cela vous arrive "
                        + "maintenant ou vous semble grave, appelez le " + n + ".",
                "Bitte h\u00f6r vorerst mit dem Training auf. Brustschmerzen, Ohnmacht, Schwindel, "
                        + "Herzrasen, ein unregelm\u00e4\u00dfiger Herzschlag oder ungew\u00f6hnliche Atemnot "
                        + "geh\u00f6ren zum Arzt, nicht zum Coach. Wenn es gerade passiert oder sich "
                        + "schlimm anf\u00fchlt, ruf " + n + " an.",
                "Deja de entrenar por ahora. El dolor en el pecho, los desmayos, los mareos, un pulso "
                        + "acelerado o irregular o una falta de aire inusual son cosa de un m\u00e9dico, no "
                        + "de un entrenador. Si te est\u00e1 pasando ahora o te parece grave, llama al "
                        + n + ".",
                "Per ora smetti di allenarti. Dolore al petto, svenimenti, capogiri, battito accelerato "
                        + "o irregolare o un affanno insolito richiedono un medico, non un coach. Se "
                        + "sta succedendo adesso o ti sembra grave, chiama il " + n + ".");
    }

    /** Added when today's plan became a rest day; nothing for a crisis. */
    public static String restDay(Flag f) {
        return f.kind == CRISIS ? "" : pick(f.lang,
                "Today's plan is now a rest day.",
                "Le programme d'aujourd'hui devient un jour de repos.",
                "Der heutige Plan ist jetzt ein Ruhetag.",
                "El plan de hoy pasa a ser un d\u00eda de descanso.",
                "Il piano di oggi diventa un giorno di riposo.");
    }

    /** Under the coach set-up's own-words boxes, where the text does go to the coach. */
    public static String setupWarning(Flag f, String country) {
        if (f.kind != SYMPTOM) {
            return warning(f, country);
        }
        String n = number(country);
        return pick(f.lang,
                "Ask a doctor before you train with this. If it is happening right now or feels "
                        + "severe, call " + n + ". The coach sees what you write here.",
                "Demandez l'avis d'un m\u00e9decin avant de vous entra\u00eener avec cela. Si cela vous "
                        + "arrive maintenant ou vous semble grave, appelez le " + n + ". Le coach voit "
                        + "ce que vous \u00e9crivez ici.",
                "Frag einen Arzt, bevor du damit trainierst. Wenn es gerade passiert oder sich schlimm "
                        + "anf\u00fchlt, ruf " + n + " an. Der Coach sieht, was du hier schreibst.",
                "Consulta a un m\u00e9dico antes de entrenar con esto. Si te est\u00e1 pasando ahora o te "
                        + "parece grave, llama al " + n + ". El entrenador ve lo que escribes aqu\u00ed.",
                "Chiedi a un medico prima di allenarti con questo problema. Se sta succedendo adesso o "
                        + "ti sembra grave, chiama il " + n + ". Il coach vede quello che scrivi qui.");
    }

    /** "Call 112". */
    public static String callLabel(String lang, String number) {
        return pick(lang, "Call " + number, "Appeler le " + number, number + " anrufen",
                "Llamar al " + number, "Chiama il " + number);
    }

    /** The crisis line's button, or the one that opens the list of helplines. */
    public static String crisisLabel(String lang, String line) {
        return line.isEmpty()
                ? pick(lang, "Find a crisis line", "Trouver une ligne d'\u00e9coute",
                        "Krisentelefon finden", "Buscar una l\u00ednea de ayuda",
                        "Trova una linea di ascolto")
                : pick(lang, "Crisis line: " + line, "Ligne d'\u00e9coute : " + line,
                        "Krisentelefon: " + line, "L\u00ednea de ayuda: " + line,
                        "Linea di ascolto: " + line);
    }
}

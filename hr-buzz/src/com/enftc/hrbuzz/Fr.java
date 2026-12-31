package com.enftc.hrbuzz;

/**
 * French, as pairs: the English text in the code, then what is shown. See {@link T}.
 *
 * "Vous" throughout, in the terms of the French store listing (VFC, allure, séance).
 * Placeholders (%s) must match the English ones; I18nTest checks that, and that nothing is
 * missing. A no-break space is what French puts before : ; ? ! and %.
 */
final class Fr {

    private Fr() {
    }

    static final String[] TABLE = {
            // AboutNumbersActivity
            "About these numbers",
                    "À propos de ces chiffres",
            "The fitness test gives five numbers. This page says what each one is, how "
                    + "it is worked out, and what has and has not been checked.",
                    "Le test de forme donne cinq chiffres. Cette page explique ce qu'est "
                            + "chacun, comment il est calculé, et ce qui a été vérifié ou non.",
            "What goes in",
                    "Ce qui est mesuré",
            "The strap sends a heart rate about once a second and, with each beat, the "
                    + "time since the previous beat (an RR interval). The strap finds the beats "
                    + "itself; HR Buzz never sees the ECG. The first 2 minutes of the 5-minute "
                    + "test are for settling and are thrown away. The last 3 minutes are "
                    + "measured.",
                    "La ceinture envoie la fréquence cardiaque environ une fois par seconde "
                            + "et, à chaque battement, le temps écoulé depuis le précédent (l'intervalle "
                            + "RR). C'est la ceinture qui détecte les battements\u00a0; HR Buzz ne voit "
                            + "jamais l'ECG. Les 2 premières minutes du test de 5 minutes servent à se "
                            + "poser et ne sont pas comptées. Les 3 dernières sont mesurées.",
            "Resting HR",
                    "FC au repos",
            "The average of the once-a-second heart rate readings in the measured 3 "
                    + "minutes. Your profile can follow the middle of your last three tests.",
                    "La moyenne des mesures de fréquence cardiaque, une par seconde, sur les 3 "
                            + "minutes mesurées. Votre profil peut suivre la valeur médiane de vos trois "
                            + "derniers tests.",
            "HRV: RMSSD, SDNN and pNN50",
                    "VFC\u00a0: RMSSD, SDNN et pNN50",
            "All three describe how much the time between beats varies. A higher value "
                    + "generally means more variation, which usually goes with being rested. "
                    + "What counts as high or low depends on age and fitness, so compare "
                    + "yourself with yourself, taken the same way each time.",
                    "Les trois décrivent à quel point le temps entre les battements varie. Une "
                            + "valeur plus élevée signifie en général plus de variation, ce qui va "
                            + "d'habitude avec un corps reposé. Ce qui est haut ou bas dépend de l'âge "
                            + "et de la forme\u00a0: comparez-vous à vous-même, avec des tests faits chaque "
                            + "fois de la même façon.",
            "RMSSD: the typical size of the change from one beat interval to the next "
                    + "(root mean square of successive differences). It mostly reflects quick, "
                    + "breathing-linked changes and is the one the coach uses.\n\nSDNN: the "
                    + "standard deviation of all the intervals, so it also includes slower "
                    + "swings. It grows with the length of the recording, so only compare it "
                    + "with other 3-minute tests.\n\npNN50: the share of neighbouring intervals "
                    + "that differ by more than 50 ms. It is a percentage and is 0 for many "
                    + "people with low variation, which is a real result, not a failure.",
                    "RMSSD\u00a0: l'écart typique entre un intervalle et le suivant (racine carrée "
                            + "de la moyenne des différences successives au carré). Il reflète surtout "
                            + "les variations rapides liées à la respiration\u00a0; c'est celui qu'utilise le "
                            + "coach.\n\nSDNN\u00a0: l'écart type de tous les intervalles, qui inclut donc "
                            + "aussi les variations plus lentes. Il augmente avec la durée de "
                            + "l'enregistrement\u00a0: ne le comparez qu'à d'autres tests de 3 minutes.\n\n"
                            + "pNN50\u00a0: la part des intervalles voisins qui diffèrent de plus de 50\u00a0ms. "
                            + "C'est un pourcentage, et il vaut 0 chez beaucoup de personnes dont la "
                            + "variation est faible\u00a0: c'est un vrai résultat, pas une erreur.",
            "How beats are cleaned",
                    "Comment les battements sont filtrés",
            "An interval is dropped if it is shorter than 300 ms, longer than 2000 ms, "
                    + "or differs from the one before by more than 25%. That removes missed and "
                    + "extra beats from the strap. A difference is only taken between two "
                    + "intervals that were next to each other in what the strap sent: when one "
                    + "is dropped, the pair on either side of it is skipped, because the gap "
                    + "would otherwise look like a big change from beat to beat. The test shows "
                    + "how many clean beats it used, and gives no HRV with fewer than 60.",
                    "Un intervalle est écarté s'il dure moins de 300\u00a0ms ou plus de 2000\u00a0ms, ou "
                            + "s'il diffère de plus de 25\u00a0% du précédent. Cela élimine les battements "
                            + "manqués ou en trop. Une différence n'est calculée qu'entre deux "
                            + "intervalles qui se suivaient dans les données de la ceinture\u00a0: quand l'un "
                            + "est écarté, la paire qui l'entoure est ignorée, car le trou ressemblerait "
                            + "sinon à un grand écart entre deux battements. Le test indique combien de "
                            + "battements valides il a utilisés, et ne donne pas de VFC en dessous de 60.",
            "15.3 × your max heart rate ÷ your resting heart rate (Uth et al., 2004). "
                    + "It uses nothing else, so it is only as good as the max heart rate in your "
                    + "profile, and for one person it can be well off. Read it as a trend "
                    + "between tests, not as a lab result.",
                    "15,3 × votre fréquence cardiaque maximale ÷ votre fréquence cardiaque au "
                            + "repos (Uth et al., 2004). Rien d'autre n'entre dans le calcul\u00a0: il ne "
                            + "vaut donc que ce que vaut la FC max de votre profil, et il peut être "
                            + "assez loin du compte pour une personne donnée. Suivez-le comme une "
                            + "tendance d'un test à l'autre, pas comme un résultat de laboratoire.",
            "What has been checked",
                    "Ce qui a été vérifié",
            "The formulas are tested against figures worked out by hand, including the "
                    + "cleaning and the skipped pairs. The app has been used with a real Polar "
                    + "H10.\n\nWhat has not been done: the numbers have not been compared with a "
                    + "reference ECG, with a laboratory, or with another HRV app on the same "
                    + "recordings, and there is no accuracy figure for them. Treat them as a "
                    + "consistent personal measurement, not a validated one.",
                    "Les formules sont testées par rapport à des chiffres calculés à la main, "
                            + "filtrage et paires ignorées compris. L'application a été utilisée avec "
                            + "une vraie Polar H10.\n\nCe qui n'a pas été fait\u00a0: les chiffres n'ont été "
                            + "comparés ni à un ECG de référence, ni à un laboratoire, ni à une autre "
                            + "application de VFC sur les mêmes enregistrements, et leur précision n'est "
                            + "pas chiffrée. Considérez-les comme une mesure personnelle régulière, pas "
                            + "comme une mesure validée.",
            "Limits",
                    "Limites",
            "Three minutes is short. Posture, breathing, caffeine, a bad night or a "
                    + "full bladder all move the numbers, so one test means little and a run of "
                    + "tests means more. The app cannot tell an irregular heart rhythm from "
                    + "noise: with one, the HRV numbers mean nothing. This is not a medical "
                    + "device and does not diagnose anything; if something about your heart "
                    + "worries you, see a doctor.",
                    "Trois minutes, c'est court. La posture, la respiration, la caféine, une "
                            + "mauvaise nuit ou une vessie pleine font bouger les chiffres\u00a0: un seul "
                            + "test veut dire peu de chose, une série en dit plus. L'application ne sait "
                            + "pas distinguer un rythme cardiaque irrégulier du bruit\u00a0: dans ce cas, les "
                            + "chiffres de VFC ne veulent rien dire. Ce n'est pas un dispositif médical "
                            + "et il ne pose aucun diagnostic\u00a0; si quelque chose vous inquiète à propos "
                            + "de votre cœur, consultez un médecin.",
            "Where the numbers go",
                    "Où vont les chiffres",
            "Every test is saved on the phone. If you use the coach, resting HR, RMSSD "
                    + "and VO2max go to the AI service you chose, as listed in the coach "
                    + "settings. SDNN and pNN50 stay on the phone.",
                    "Chaque test est enregistré sur le téléphone. Si vous utilisez le coach, "
                            + "la FC au repos, le RMSSD et la VO2max sont envoyés au service d'IA que "
                            + "vous avez choisi, comme indiqué dans les réglages du coach. Le SDNN et le "
                            + "pNN50 restent sur le téléphone.",
            // Coach
            "This build of HR Buzz has no on-device coach",
                    "Cette version de HR Buzz n'a pas de coach embarqué",
            "Using %s",
                    "Service utilisé\u00a0: %s",
            "This phone · %s",
                    "Ce téléphone · %s",
            "Couldn't store the key on this phone",
                    "Impossible d'enregistrer la clé sur ce téléphone",
            "Can't make today harder: it is already as hard as the plan allows, or "
                    + "your resting heart rate says to keep it easy.",
                    "Impossible de durcir la séance du jour\u00a0: elle est déjà aussi intense que "
                            + "le plan le permet, ou votre fréquence cardiaque au repos invite à rester "
                            + "tranquille.",
            "Add your API key in Coach settings",
                    "Ajoutez votre clé API dans les réglages du coach",
            "The coach's plan could not be read",
                    "Le plan du coach n'a pas pu être lu",
            "Rest after reporting a symptom.",
                    "Repos après un symptôme signalé.",
            "Add your API key first",
                    "Ajoutez d'abord votre clé API",
            "Done — today's plan is updated.",
                    "C'est fait — le plan du jour est à jour.",
            "No API key",
                    "Pas de clé API",
            // watch answer
            "the watch could not read the setup",
                    "la montre n'a pas pu lire la configuration",
            "update HR Buzz on the watch first",
                    "mettez d'abord à jour HR Buzz sur la montre",
            "there was no key in it",
                    "elle ne contenait pas de clé",
            "the watch could not store the key",
                    "la montre n'a pas pu enregistrer la clé",
            // CoachActivity
            "Ask the coach…",
                    "Demandez au coach…",
            "Speak",
                    "Parler",
            "Speak to the coach",
                    "Parler au coach",
            "Send",
                    "Envoyer",
            "Coach",
                    "Coach",
            "Progress",
                    "Progrès",
            "Settings",
                    "Réglages",
            "Do a fitness test in the morning and the coach will factor in how rested "
                    + "you are.",
                    "Faites un test de forme le matin et le coach tiendra compte de votre "
                            + "récupération.",
            "Today",
                    "Aujourd'hui",
            "Today's plan",
                    "Plan du jour",
            "%s · %s min",
                    "%s · %s min",
            "About %s km at your usual pace",
                    "Environ %s km à votre allure habituelle",
            "Next days",
                    "Les jours suivants",
            "What the coach keeps in mind",
                    "Ce que le coach garde en tête",
            "Forget",
                    "Oublier",
            "Picked up from your messages and sent with every plan.",
                    "Tiré de vos messages et envoyé avec chaque plan.",
            "Conversation",
                    "Conversation",
            "Ask anything, or tap a suggestion below: “I only have 20 minutes” changes "
                    + "today's plan for you.",
                    "Demandez ce que vous voulez, ou touchez une suggestion ci-dessous\u00a0: «\u00a0Je "
                            + "n'ai que 20 minutes\u00a0» modifie le plan du jour pour vous.",
            "Coach is thinking…",
                    "Le coach réfléchit…",
            "Last 7 days",
                    "7 derniers jours",
            "Sessions",
                    "Séances",
            "Time",
                    "Temps",
            "Load vs week before",
                    "Charge / sem. précédente",
            "Easy (Z1–2)",
                    "Facile (Z1–2)",
            "TODAY, UPDATED",
                    "AUJOURD'HUI, MIS À JOUR",
            "TODAY'S PLAN, UPDATED",
                    "PLAN DU JOUR, MIS À JOUR",
            "Start now",
                    "Commencer",
            "Undo",
                    "Annuler",
            "Back to the previous plan",
                    "Retour au plan précédent",
            "Start this session",
                    "Démarrer cette séance",
            "Talk to the coach",
                    "Parlez au coach",
            "No speech recognition on this phone",
                    "Pas de reconnaissance vocale sur ce téléphone",
            // CoachJob
            "Today's plan each morning",
                    "Le plan du jour, chaque matin",
            "Rest day",
                    "Jour de repos",
            "Resting test first",
                    "Test au repos d'abord",
            "Start",
                    "Démarrer",
            "Ready to plan today",
                    "Prêt à planifier la journée",
            "Open HR Buzz and the coach on this phone will make it.",
                    "Ouvrez HR Buzz et le coach de ce téléphone fera le plan.",
            "Couldn't plan today",
                    "Impossible de planifier la journée",
            "%s. Open HR Buzz to try again.",
                    "%s. Ouvrez HR Buzz pour réessayer.",
            // CoachLogic
            "No recent fitness test",
                    "Pas de test de forme récent",
            "Last fitness test was over a day ago",
                    "Le dernier test de forme date de plus d'un jour",
            "Resting HR %s · building your baseline",
                    "FC au repos %s · votre référence se construit",
            "Take it easy · resting HR %s, usually %s",
                    "Allez-y doucement · FC au repos %s, d'habitude %s",
            "A bit tired · resting HR %s, usually %s",
                    "Un peu de fatigue · FC au repos %s, d'habitude %s",
            "Ready · resting HR %s, normal",
                    "En forme · FC au repos %s, normale",
            " · HRV steady",
                    " · VFC stable",
            " · HRV ",
                    " · VFC ",
            "From your watch: %s",
                    "D'après votre montre\u00a0: %s",
            "Made easy: your resting heart rate is well above normal",
                    "Allégé\u00a0: votre fréquence cardiaque au repos est nettement au-dessus de la "
                            + "normale",
            "Hard parts softened: your resting heart rate is up a little",
                    "Parties intenses adoucies\u00a0: votre fréquence cardiaque au repos est un peu "
                            + "élevée",
            "Kept to your usual %s min while there are no recent sessions to build on",
                    "Limité à vos %s\u00a0min habituelles, faute de séances récentes sur "
                            + "lesquelles\u00a0s'appuyer",
            "Shortened to %s min, the longest session the coach plans",
                    "Raccourci à %s\u00a0min, la plus longue séance que prévoit le coach",
            "%s Today is %s min after the app's safety checks.",
                    "%s Aujourd'hui\u00a0: %s\u00a0min après les vérifications de sécurité de "
                            + "l'application.",
            "Rest today, as you asked. The rest of the week stays as planned; rested "
                    + "legs make the next session better.",
                    "Repos aujourd'hui, comme demandé. Le reste de la semaine ne change pas\u00a0; "
                            + "avec des jambes reposées, la prochaine séance sera meilleure.",
            "Shortened to %s min, same steps and zones.",
                    "Raccourci à %s\u00a0min, avec les mêmes étapes et les mêmes zones.",
            "A step up today: hold zone %s.",
                    "On monte d'un cran aujourd'hui\u00a0: restez en zone %s.",
            "%s to %s",
                    "%s à %s",
            "%s moved up to zone %s.",
                    "%s passe en zone %s.",
            "Why this plan?",
                    "Pourquoi ce plan\u00a0?",
            "Why a rest day?",
                    "Pourquoi un jour de repos\u00a0?",
            "Am I improving?",
                    "Est-ce que je progresse\u00a0?",
            // chips
            "Plan my day",
                    "Planifier ma journée",
            "I want to train",
                    "Je veux m'entraîner",
            "What's tomorrow?",
                    "Et demain\u00a0?",
            "I feel tired",
                    "Je me sens fatigué(e)",
            "Can I do more today?",
                    "Puis-je en faire plus aujourd'hui\u00a0?",
            "I only have 20 minutes",
                    "Je n'ai que 20 minutes",
            "Make it easier",
                    "Rendre la séance plus facile",
            "Move today to tomorrow",
                    "Reporter la séance à demain",
            "My legs are sore",
                    "J'ai des courbatures aux jambes",
            "Am I overdoing it?",
                    "Est-ce que j'en fais trop\u00a0?",
            // CoachSetupActivity
            "Plans each day from your goal and your HR Buzz history, sets your alerts "
                    + "and talks you through the session. Everything else in HR Buzz works "
                    + "without it. Changes save as you leave this screen.",
                    "Planifie chaque jour selon votre objectif et votre historique HR Buzz, "
                            + "règle vos alertes et vous guide à la voix pendant la séance. Tout le "
                            + "reste de HR Buzz fonctionne sans lui. Les changements sont enregistrés "
                            + "quand vous quittez cet écran.",
            "Use the coach",
                    "Utiliser le coach",
            "Service",
                    "Service",
            "Use it",
                    "L'utiliser",
            "Your API key",
                    "Votre clé API",
            "Saved — paste a new one to replace it",
                    "Clé enregistrée",
            "Paste a key",
                    "Collez une clé",
            "Paste from clipboard",
                    "Coller",
            "There is no key on the clipboard. Copy one from the service's page first.",
                    "Il n'y a pas de clé dans le presse-papiers. Copiez-en d'abord une depuis "
                            + "la page du service.",
            "Check the key",
                    "Vérifier la clé",
            "Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini and "
                    + "DeepSeek keys)",
                    "HR Buzz ne reconnaît pas cette clé (il accepte les clés OpenAI, Claude, "
                            + "Gemini et DeepSeek)",
            "Looks like a %s key. HR Buzz checks it when you save and picks the model.",
                    "On dirait une clé %s. HR Buzz la vérifie à l'enregistrement et choisit le "
                            + "modèle.",
            "Paste an API key from OpenAI (ChatGPT), Claude, Gemini or DeepSeek. HR "
                    + "Buzz works out which one it is, checks it and chooses the model itself. "
                    + "The key is encrypted with a key held by Android's keystore and only ever "
                    + "sent to that service over HTTPS.",
                    "Collez une clé API d'OpenAI (ChatGPT), Claude, Gemini ou DeepSeek. HR "
                            + "Buzz reconnaît le service, vérifie la clé et choisit lui-même le modèle. "
                            + "La clé est chiffrée à l'aide d'une clé conservée par le Keystore "
                            + "d'Android et n'est envoyée qu'à ce service, en HTTPS.",
            "Need a key? Open the page where you create one, copy it, and come back:",
                    "Besoin d'une clé\u00a0? Ouvrez la page où on la crée, copiez-la et revenez "
                            + "ici\u00a0:",
            "Step by step: how to get a key, and what it costs",
                    "Pas à pas\u00a0: obtenir une clé, et combien ça coûte",
            "A coach usually costs from a few cents to a few dollars a month, "
                    + "depending on the service; the guide has the current figures. Why a key "
                    + "and not a sign-in? A ChatGPT, Claude or Gemini subscription covers that "
                    + "company's own app. Other apps use API keys, billed by use, and Anthropic "
                    + "does not allow other apps to sign in with a Claude account.",
                    "Un coach coûte en général de quelques centimes à quelques dollars par "
                            + "mois, selon le service\u00a0; le guide donne les tarifs actuels. Pourquoi une "
                            + "clé et pas une connexion\u00a0? Un abonnement ChatGPT, Claude ou Gemini couvre "
                            + "l'application de cette entreprise. Les autres applications passent par "
                            + "des clés API, facturées à l'usage, et Anthropic n'autorise pas les autres "
                            + "applications à se connecter avec un compte Claude.",
            "1 · What for?",
                    "1 · Quel objectif\u00a0?",
            "Or describe it in your own words:",
                    "Ou décrivez-le avec vos mots\u00a0:",
            "e.g. 12-15 km most days, for my sleep",
                    "p. ex. 12 à 15\u00a0km presque chaque jour, pour mieux dormir",
            "A target, if you have one: e.g. 10K under 55 min, resting HR under 55",
                    "Une cible, si vous en avez une\u00a0: p. ex. 10\u00a0km en moins de 55\u00a0min, FC au "
                            + "repos sous 55",
            "By when: e.g. March 2027",
                    "Pour quand\u00a0: p. ex. mars 2027",
            "2 · Days a week",
                    "2 · Jours par semaine",
            "3 · Time on a weekday",
                    "3 · Temps disponible en semaine",
            "%s min",
                    "%s min",
            "4 · Anything to work around?",
                    "4 · Des contraintes\u00a0?",
            "Or type it, e.g. asthma, flat routes only",
                    "Ou écrivez-les, p. ex. asthme, parcours plats uniquement",
            "Plan ready each morning at",
                    "Plan prêt chaque matin à",
            "Off",
                    "Non",
            "A notification with today's plan and a Start button. Off: the plan is "
                    + "made when you open the app.",
                    "Une notification avec le plan du jour et un bouton Démarrer. Non\u00a0: le "
                            + "plan est fait à l'ouverture de l'application.",
            "What the coach sees",
                    "Ce que voit le coach",
            "Session totals: date, sport, time, distance, average and max heart rate, "
                    + "minutes in each zone, km splits, load, how it felt, the talk test, your "
                    + "notes, and trends worked out from them",
                    "Bilan des séances\u00a0: date, sport, durée, distance, fréquence cardiaque "
                            + "moyenne et maximale, minutes dans chaque zone, temps par km, charge, "
                            + "ressenti, test de la parole, vos notes, et les tendances qui en sont "
                            + "tirées",
            "Resting heart rate, HRV and VO2max from fitness tests",
                    "Fréquence cardiaque au repos, VFC et VO2max des tests de forme",
            "Your morning check-ins, what was planned each day and what you changed, "
                    + "and what the coach keeps in mind",
                    "Vos réponses du matin, ce qui était prévu chaque jour et ce que vous avez "
                            + "changé, et ce que le coach garde en tête",
            "From Health Connect, per day for two weeks: move minutes, steps, km, "
                    + "hours of sleep and when, resting heart rate and HRV (daily totals only, "
                    + "not the records behind them)",
                    "Depuis Health Connect, par jour sur deux semaines\u00a0: minutes d'activité, "
                            + "pas, km, heures de sommeil et horaires, fréquence cardiaque au repos et "
                            + "VFC (totaux du jour uniquement, pas le détail des mesures)",
            "Age, sex, weight, max heart rate and where it came from, your answers "
                    + "above",
                    "Âge, sexe, poids, fréquence cardiaque maximale et son origine, vos "
                            + "réponses ci-dessus",
            "Never: GPS routes or location, second-by-second heart rate, beat-to-beat "
                    + "(RR) data, your name, contacts",
                    "Jamais\u00a0: les tracés GPS ou la position, la fréquence cardiaque seconde "
                            + "par seconde, les intervalles entre battements (RR), votre nom, vos "
                            + "contacts",
            "Reported answers (%s)",
                    "Réponses signalées (%s)",
            "See the last message sent",
                    "Voir le dernier message envoyé",
            "Delete everything the coach remembers",
                    "Supprimer tout ce que le coach a retenu",
            "Delete today's plan and its history, the conversation, what the coach "
                    + "keeps in mind, your check-ins, the request log and all session debriefs? "
                    + "Your sessions themselves stay.",
                    "Supprimer le plan du jour et son historique, la conversation, ce que le "
                            + "coach garde en tête, vos réponses du matin, le journal des requêtes et "
                            + "tous les débriefs de séance\u00a0? Vos séances elles-mêmes sont conservées.",
            "Delete",
                    "Supprimer",
            "Coach memory deleted",
                    "Mémoire du coach supprimée",
            "Cancel",
                    "Annuler",
            "Done",
                    "Terminé",
            "Make my plan",
                    "Faire mon plan",
            "Key not saved: it is not an OpenAI, Claude, Gemini or DeepSeek key",
                    "Clé non enregistrée\u00a0: ce n'est pas une clé OpenAI, Claude, Gemini ou "
                            + "DeepSeek",
            "Saved. Add an API key to switch the coach on",
                    "Enregistré. Ajoutez une clé API pour activer le coach",
            "Coach saved",
                    "Coach enregistré",
            "Checking the key…",
                    "Vérification de la clé…",
            "Key not saved: %s%s",
                    "Clé non enregistrée\u00a0: %s%s",
            ". Your previous key is still in use.",
                    ". Votre clé précédente reste utilisée.",
            "Key saved, but could not be checked right now: %s",
                    "Clé enregistrée, mais impossible de la vérifier pour l'instant\u00a0: %s",
            "Paste a key first.",
                    "Collez d'abord une clé.",
            "Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini and "
                    + "DeepSeek keys).",
                    "HR Buzz ne reconnaît pas cette clé (il accepte les clés OpenAI, Claude, "
                            + "Gemini et DeepSeek).",
            "Use the key you just copied? It looks like a %s key.",
                    "Utiliser la clé que vous venez de copier\u00a0? On dirait une clé %s.",
            "Not set up yet",
                    "Pas encore configuré",
            "Or use this phone — no key",
                    "Ou utilisez ce téléphone — sans clé",
            "Gemma 4 runs on the phone itself",
                    "Gemma 4 fonctionne sur le téléphone lui-même",
            "Use my API key instead",
                    "Utiliser plutôt ma clé API",
            "Use the coach on this phone",
                    "Utiliser le coach de ce téléphone",
            "Free, and nothing you tell the coach leaves the phone. It uses Google's "
                    + "Gemma 4 model through Android AICore, which is a developer preview: it "
                    + "needs a Pixel enrolled in the AICore developer preview. It is slower than "
                    + "an online coach (a plan takes about 30 seconds) and only works while HR "
                    + "Buzz is open, so the morning notification asks you to open the app to "
                    + "make your plan.",
                    "Gratuit, et rien de ce que vous dites au coach ne quitte le téléphone. Il "
                            + "utilise le modèle Gemma 4 de Google via Android AICore, encore en version "
                            + "préliminaire pour développeurs\u00a0: il faut un Pixel inscrit au programme "
                            + "AICore developer preview. Il est plus lent qu'un coach en ligne (environ "
                            + "30 secondes par plan) et ne fonctionne que lorsque HR Buzz est ouvert\u00a0: "
                            + "la notification du matin vous demande donc d'ouvrir l'application pour "
                            + "faire votre plan.",
            "Stopped. Paste an API key to keep using the coach",
                    "Arrêté. Collez une clé API pour continuer à utiliser le coach",
            "Checking the model on this phone…",
                    "Vérification du modèle sur ce téléphone…",
            "Open %s in a browser",
                    "Ouvrez %s dans un navigateur",
            "Nothing has been sent yet.",
                    "Rien n'a encore été envoyé.",
            "Last message to %s",
                    "Dernier message envoyé à %s",
            "Close",
                    "Fermer",
            "Send setup to watch",
                    "Envoyer la configuration à la montre",
            "Send setup to %s",
                    "Envoyer la configuration à %s",
            "No saved key to send yet. Save an API key here first: the on-device coach "
                    + "only runs on the phone",
                    "Pas encore de clé enregistrée à envoyer. Enregistrez d'abord une clé API "
                            + "ici\u00a0: le coach embarqué ne fonctionne que sur le téléphone",
            "Sending…",
                    "Envoi…",
            "Coach set up on %s",
                    "Coach configuré sur %s",
            "Not sent: %s",
                    "Non envoyé\u00a0: %s",
            "Run a 10K",
                    "Courir un 10 km",
            "Get fitter",
                    "Être plus en forme",
            "Lose weight",
                    "Perdre du poids",
            "Lower resting HR",
                    "Baisser ma FC au repos",
            "Sleep & digestion",
                    "Sommeil et digestion",
            "Just feel better",
                    "Me sentir mieux",
            "Nothing",
                    "Rien",
            "Knees",
                    "Genoux",
            "Back",
                    "Dos",
            "New to running",
                    "Je débute en course",
            // FitnessTestActivity
            "Fitness test",
                    "Test de forme",
            "Wear the sensor, lie down somewhere quiet and relax. Stay still and "
                    + "breathe normally for 5 minutes; the phone beeps when it is done.\n\nBest "
                    + "done in the morning, rested, before coffee — and in the same conditions "
                    + "each time if you want to compare results.",
                    "Mettez le capteur, allongez-vous dans un endroit calme et détendez-vous. "
                            + "Ne bougez pas et respirez normalement pendant 5 minutes\u00a0; le téléphone "
                            + "émet un bip à la fin.\n\nÀ faire de préférence le matin, au repos, avant le "
                            + "café — et toujours dans les mêmes conditions si vous voulez comparer les "
                            + "résultats.",
            "Start test",
                    "Commencer le test",
            "Cancelled",
                    "Test annulé",
            "Resting HR\nbpm",
                    "FC au repos\nbpm",
            "HRV (RMSSD)\nms",
                    "VFC (RMSSD)\nms",
            "Resting HR: your average heart rate while still. Lower usually means "
                    + "fitter or more rested.\nRMSSD: how much the time between beats changes "
                    + "from one beat to the next. Higher usually means more recovered.\nSDNN: the "
                    + "overall spread of those times, slower swings included.\npNN50: how often "
                    + "neighbouring beats differ by more than 50 ms.\nVO2max: a fitness estimate "
                    + "from your max and resting heart rate.",
                    "FC au repos\u00a0: votre fréquence cardiaque moyenne sans bouger. Plus elle "
                            + "est basse, plus vous êtes en général en forme ou reposé(e).\nRMSSD\u00a0: de "
                            + "combien varie le temps entre deux battements qui se suivent. Une valeur "
                            + "plus élevée indique en général une meilleure récupération.\nSDNN\u00a0: "
                            + "l'étalement global de ces temps, variations lentes comprises.\npNN50\u00a0: la "
                            + "fréquence à laquelle deux battements voisins diffèrent de plus de 50\u00a0ms.\n"
                            + "VO2max\u00a0: une estimation de la forme à partir de vos fréquences cardiaques "
                            + "maximale et au repos.",
            "%s bpm",
                    "%s bpm",
            "No heart rate",
                    "Pas de fréquence cardiaque",
            "settling",
                    "mise au calme",
            "measuring",
                    "mesure en cours",
            "Start again",
                    "Recommencer",
            "No test yet. These fill in as the test runs, from 2:00 in.",
                    "Pas encore de test. Ces chiffres se remplissent pendant le test, à partir "
                            + "de 2:00.",
            "Your last test, %s.",
                    "Votre dernier test\u00a0: %s",
            "Settling: measuring starts in %d:%02d",
                    "Mise au calme\u00a0: la mesure commence dans %d:%02d",
            "So far, from %s clean beats. Stay still.",
                    "Pour l'instant, sur %s battements valides. Ne bougez pas.",
            "Connect the sensor first (Connect on the home screen)",
                    "Connectez d'abord le capteur (Connecter, sur l'écran d'accueil)",
            "PREVIOUS TESTS",
                    "TESTS PRÉCÉDENTS",
            "   rest ",
                    "   FC repos ",
            "   HRV ",
                    "   VFC ",
            "   VO2max ",
                    "   VO2max ",
            // FitnessTestSession
            "Not enough heart rate data — check the sensor and try again.",
                    "Pas assez de données de fréquence cardiaque — vérifiez le capteur et "
                            + "réessayez.",
            "This test, from %s clean beats.",
                    "Ce test, sur %s battements valides.",
            "No HRV: this sensor sends no beat-to-beat intervals. Chest straps do; "
                    + "most watches do not. Resting heart rate and VO2max below are still worked "
                    + "out.\n\n",
                    "Pas de VFC\u00a0: ce capteur n'envoie pas les intervalles entre battements. "
                            + "Les ceintures le font, la plupart des montres non. La fréquence cardiaque "
                            + "au repos et la VO2max ci-dessous sont tout de même calculées.\n\n",
            "No HRV this time: the sensor sent too few clean beat-to-beat intervals (",
                    "Pas de VFC cette fois\u00a0: le capteur a envoyé trop peu d'intervalles "
                            + "valides entre battements (",
            " of 60 needed). Wet the electrodes and stay still.\n\n",
                    " sur les 60 nécessaires). Mouillez les électrodes et ne bougez pas.\n\n",
            "VO2max here is 15.3 × HRmax (",
                    "Ici, VO2max = 15,3 × FC max (",
            ") ÷ resting HR, so it is only as good as your max heart rate.",
                    ") ÷ FC au repos\u00a0: elle ne vaut donc que ce que vaut votre FC max.",
            "\n\nYour profile's resting heart rate is now ",
                    "\n\nLa fréquence cardiaque au repos de votre profil est maintenant de ",
            " (the middle of your last three tests).",
                    " (la valeur médiane de vos trois derniers tests).",
            "\n\nYour profile keeps the resting heart rate you entered; switch it to "
                    + "\"From fitness tests\" in Settings to follow these results.",
                    "\n\nVotre profil garde la fréquence cardiaque au repos que vous avez "
                            + "saisie\u00a0; choisissez «\u00a0Tests de forme\u00a0» dans les Réglages pour suivre ces "
                            + "résultats.",
            "\n\nToday's plan is now easier: ",
                    "\n\nLe plan du jour est maintenant plus facile\u00a0: ",
            // Gait
            " km",
                    " km",
            "unknown",
                    "inconnue",
            "still",
                    "à l'arrêt",
            "walking",
                    "marche",
            "jogging",
                    "footing",
            "running",
                    "course",
            "cycling",
                    "vélo",
            "in a vehicle",
                    "en véhicule",
            // HealthPrivacyActivity
            "Health Connect in HR Buzz",
                    "Health Connect dans HR Buzz",
            "HR Buzz reads your steps and workouts from the last 7 days to count your "
                    + "move minutes: the minutes of the day you spent walking briskly or working "
                    + "out. Nothing is written to Health Connect.",
                    "HR Buzz lit vos pas et vos entraînements des 7 derniers jours pour "
                            + "compter vos minutes d'activité\u00a0: les minutes de la journée passées à "
                            + "marcher d'un bon pas ou à faire du sport. Rien n'est écrit dans Health "
                            + "Connect.",
            "The count is kept on the phone. If you use the coach, the daily totals "
                    + "(minutes only, never the steps, times or workouts themselves) are sent to "
                    + "the AI service you chose for the coach with the rest of your training "
                    + "summary, so the coach knows how active you are between sessions.",
                    "Le compte reste sur le téléphone. Si vous utilisez le coach, les totaux "
                            + "du jour (les minutes seulement, jamais les pas, les heures ou les "
                            + "entraînements eux-mêmes) sont envoyés au service d'IA que vous avez "
                            + "choisi, avec le reste de votre bilan d'entraînement, pour que le coach "
                            + "sache à quel point vous bougez entre les séances.",
            "Turn it off in HR Buzz's Settings, or remove the permissions in Health "
                    + "Connect, and HR Buzz stops reading and forgets the last count.",
                    "Désactivez-le dans les Réglages de HR Buzz, ou retirez les autorisations "
                            + "dans Health Connect\u00a0: HR Buzz arrête alors la lecture et oublie le "
                            + "dernier compte.",
            // HowWasIt
            "After a session",
                    "Après une séance",
            "One question after a session, for the coach",
                    "Une question après la séance, pour le coach",
            "How was it?",
                    "Comment c'était\u00a0?",
            "%s, %s. In the main part, could you talk?",
                    "%s, %s. Pendant la partie principale, pouviez-vous parler\u00a0?",
            "Full sentences",
                    "Phrases entières",
            "Short phrases",
                    "Phrases courtes",
            "A few words",
                    "Quelques mots",
            // HrManager
            "Not connected",
                    "Non connecté",
            "No heart rate data — check the sensor",
                    "Pas de données de fréquence cardiaque — vérifiez le capteur",
            "Bluetooth is off",
                    "Le Bluetooth est désactivé",
            "Bluetooth permission missing",
                    "Autorisation Bluetooth manquante",
            "Bluetooth LE unavailable",
                    "Bluetooth LE non disponible",
            "a heart rate sensor",
                    "capteur cardiaque",
            "Signal lost — searching…",
                    "Signal perdu — recherche…",
            "Searching for %s…",
                    "Recherche\u00a0: %s…",
            "Connecting to %s…",
                    "Connexion\u00a0: %s…",
            "Scan failed",
                    "Échec de la recherche",
            "Connected — waiting for heart rate…",
                    "Connecté — en attente de la fréquence cardiaque…",
            "Could not start heart rate notifications",
                    "Impossible de recevoir la fréquence cardiaque",
            "Connected, starting heart rate…",
                    "Connecté, démarrage de la mesure…",
            "Signal lost — reconnecting…",
                    "Signal perdu — reconnexion…",
            "No heart rate service on this device",
                    "Cet appareil ne fournit pas la fréquence cardiaque",
            "Live",
                    "En direct",
            "heart rate sensor",
                    "capteur cardiaque",
            // Import
            "Not a readable TCX file",
                    "Fichier TCX illisible",
            "No track in this file",
                    "Aucun tracé dans ce fichier",
            // LiveService
            "Heart rate",
                    "Fréquence cardiaque",
            " · paused",
                    " · en pause",
            " left",
                    " restantes",
            " bpm",
                    " bpm",
            " — over ",
                    " — au-dessus de ",
            " — under ",
                    " — en dessous de ",
            " /km",
                    " /km",
            "Resume",
                    "Reprendre",
            "Pause",
                    "Pause",
            "Finish & save",
                    "Terminer et enregistrer",
            "Waiting for heart rate",
                    "En attente de la fréquence cardiaque",
            "%s bpm — over %s",
                    "%s bpm — au-dessus de %s",
            "Ease off",
                    "Ralentissez",
            "Stop",
                    "Arrêter",
            "Alert above %s bpm",
                    "Alerte au-dessus de %s bpm",
            "Alert off",
                    "Alerte désactivée",
            // Llm
            "The coach sent an empty answer",
                    "Le coach a envoyé une réponse vide",
            "The coach's answer could not be read",
                    "La réponse du coach n'a pas pu être lue",
            "Couldn't reach %s — check your connection",
                    "Impossible de joindre %s — vérifiez votre connexion",
            "Unexpected answer from %s",
                    "Réponse inattendue de %s",
            "Couldn't tell which service this key is for. HR Buzz understands OpenAI "
                    + "(ChatGPT), Claude, Gemini and DeepSeek API keys",
                    "Impossible de savoir à quel service appartient cette clé. HR Buzz "
                            + "reconnaît les clés API d'OpenAI (ChatGPT), Claude, Gemini et DeepSeek",
            "None of the services it could belong to accepted this key (%s)",
                    "Aucun des services possibles n'a accepté cette clé (%s)",
            // MainActivity
            "No file picker on this phone",
                    "Pas de sélecteur de fichiers sur ce téléphone",
            "Importing…",
                    "Importation…",
            ": already in HR Buzz\n",
                    "\u00a0: déjà dans HR Buzz\n",
            ", avg HR ",
                    ", FC moy. ",
            " pause",
                    " pause",
            " pauses",
                    " pauses",
            "Skipped a file: ",
                    "Fichier ignoré\u00a0: ",
            "couldn't read it",
                    "lecture impossible",
            "Nothing imported",
                    "Rien n'a été importé",
            "Imported %s%s",
                    "Importation\u00a0: %s%s",
            " session",
                    " séance",
            " sessions",
                    " séances",
            "MOVE MINUTES",
                    "MINUTES D'ACTIVITÉ",
            "Reading Health Connect…",
                    "Lecture de Health Connect…",
            "%s min today",
                    "%s min aujourd'hui",
            "%s min in the last 7 days (goal %s)",
                    "%s\u00a0min sur les 7 derniers jours (objectif %s)",
            "Lately: %s",
                    "Ces derniers temps\u00a0: %s",
            "LAST 7 DAYS",
                    "7 DERNIERS JOURS",
            "%s km recorded",
                    "%s km enregistrés",
            " session, ",
                    " séance, ",
            " sessions, ",
                    " séances, ",
            "Moving %s min in all, well past the %s min guide",
                    "%s\u00a0min d'activité en tout, bien au-delà des %s\u00a0min recommandées",
            "No plan for today yet",
                    "Pas encore de plan pour aujourd'hui",
            "COACH",
                    "COACH",
            "A coach that plans each day around your goal, sets your heart rate alerts "
                    + "for you and talks you through the session. Uses the AI service you choose "
                    + "(OpenAI, Claude, Gemini or DeepSeek) with your own API key; off until you "
                    + "set it up.",
                    "Un coach qui planifie chaque jour autour de votre objectif, règle vos "
                            + "alertes de fréquence cardiaque et vous guide à la voix pendant la séance. "
                            + "Il utilise le service d'IA de votre choix (OpenAI, Claude, Gemini ou "
                            + "DeepSeek) avec votre propre clé API\u00a0; il reste désactivé tant que vous ne "
                            + "le configurez pas.",
            "Set up the coach",
                    "Configurer le coach",
            "TODAY'S PLAN",
                    "PLAN DU JOUR",
            "COACH · TODAY",
                    "COACH · AUJOURD'HUI",
            "Open coach",
                    "Ouvrir le coach",
            "Planning your day…",
                    "Préparation de votre journée…",
            "No plan for today yet.",
                    "Pas encore de plan pour aujourd'hui.",
            "API key",
                    "clé API",
            "Open coach settings",
                    "Ouvrir les réglages du coach",
            "Try again",
                    "Réessayer",
            "Done for today ✓",
                    "Terminé pour aujourd'hui ✓",
            "%s is in the bag. The next plan arrives tomorrow morning.",
                    "%s\u00a0: c'est dans la poche. Le prochain plan arrive demain matin.",
            "%s, %s min",
                    "%s, %s min",
            "Read the full note",
                    "Lire la note complète",
            "Alerts set for you: beep above %s%s%s",
                    "Alertes réglées pour vous\u00a0: bip au-dessus de %s%s%s",
            ", below %s",
                    ", en dessous de %s",
            ". Your alarm switch is off; alerts turn on for this session only",
                    ". Votre alarme est désactivée\u00a0; les alertes\u00a0s'activent pour cette séance "
                            + "seulement",
            "Not started yet. Tap Start below to follow it: alerts and spoken steps "
                    + "only run in a planned session.",
                    "Pas encore commencée. Touchez Démarrer ci-dessous pour la suivre\u00a0: les "
                            + "alertes et les étapes parlées ne fonctionnent que dans une séance "
                            + "planifiée.",
            "Session in progress — open",
                    "Séance en cours — ouvrir",
            "Start this run",
                    "Démarrer cette course",
            "Updating today's plan…",
                    "Mise à jour du plan du jour…",
            "Not today",
                    "Repos",
            "Shorter",
                    "Plus courte",
            "It's already as short as it gets",
                    "Elle est déjà aussi courte que possible",
            "Harder",
                    "Plus dure",
            "Slept",
                    "Sommeil",
            "Digestion",
                    "Digestion",
            "Take the 5-minute resting test, so today matches how you recovered",
                    "Faites le test au repos de 5 minutes, pour adapter la journée à votre "
                            + "récupération",
            "Finish the session first",
                    "Terminez d'abord la séance",
            "Connect",
                    "Connecter",
            "Disconnect",
                    "Déconnecter",
            "No Bluetooth on this device",
                    "Pas de Bluetooth sur cet appareil",
            "Turn Bluetooth on first",
                    "Activez d'abord le Bluetooth",
            "Bluetooth permission denied",
                    "Autorisation Bluetooth refusée",
            "No location permission: recording heart rate only, without distance or "
                    + "route",
                    "Pas d'autorisation de localisation\u00a0: seule la fréquence cardiaque est "
                            + "enregistrée, sans distance ni tracé",
            "A session on %s held %s bpm for 10 seconds, above the %s your zones and "
                    + "alerts use now. Use %s as your max heart rate?",
                    "Lors d'une séance (%s), vous avez tenu %s\u00a0bpm pendant 10 secondes, "
                            + "au-dessus des %s qu'utilisent aujourd'hui vos zones et vos alertes. "
                            + "Prendre %s comme fréquence cardiaque maximale\u00a0?",
            "\n\nThat is well above the usual for your age (%s). A dry strap, a "
                    + "synthetic shirt or static can make a strap read high: only use it if you "
                    + "really went all out.",
                    "\n\nC'est bien au-dessus de la valeur habituelle pour votre âge (%s). Une "
                            + "ceinture sèche, un tee-shirt synthétique ou l'électricité statique "
                            + "peuvent donner des valeurs trop hautes\u00a0: ne l'utilisez que si vous étiez "
                            + "vraiment à fond.",
            "New max heart rate?",
                    "Nouvelle fréquence cardiaque maximale\u00a0?",
            "Use %s",
                    "Utiliser %s",
            "Not a real max",
                    "Pas un vrai maximum",
            "Coached%s",
                    "Séance coachée%s",
            " · %s%% in target",
                    " · %s\u00a0%% dans la cible",
            " km  ",
                    " km  ",
            "%s km · ",
                    "%s km · ",
            "%s in progress — open",
                    "%s en cours — ouvrir",
            "Battery ",
                    "Batterie ",
            "Over %s — ease off",
                    "Au-dessus de %s — ralentissez",
            "Easing — below %s to clear",
                    "Ça redescend — sous %s pour arrêter l'alerte",
            "Under %s — pick it up",
                    "En dessous de %s — accélérez",
            "Zone %s · %s%%",
                    "Zone %s · %s\u00a0%%",
            "%s%% of max",
                    "%s\u00a0%% du max",
            "Well",
                    "Bien",
            "OK",
                    "OK",
            "Badly",
                    "Mal",
            "Fine",
                    "Bien",
            "Off|digestion",
                    "Pas terrible",
            // Move
            "Off: HR Buzz has no access in Health Connect",
                    "Désactivé\u00a0: HR Buzz n'a pas accès à Health Connect",
            "Off: nothing is read, and no copy is kept",
                    "Désactivé\u00a0: rien n'est lu, et aucune copie n'est conservée",
            "On, but Health Connect couldn't be read",
                    "Activé, mais Health Connect n'a pas pu être lu",
            "On: reading Health Connect…",
                    "Activé\u00a0: lecture de Health Connect…",
            "On, but Health Connect couldn't be read. Last updated %s",
                    "Activé, mais Health Connect n'a pas pu être lu. Dernière mise à jour\u00a0: %s",
            "On: %supdated %s",
                    "Activé\u00a0: %smise à jour\u00a0: %s",
            "%s min today, ",
                    "%s min aujourd'hui, ",
            // level
            "sedentary",
                    "sédentaire",
            "lightly active",
                    "activité légère",
            "active",
                    "bonne activité",
            // OnDevice
            "The on-device coach only works while HR Buzz is open on screen — open the "
                    + "app and try again",
                    "Le coach embarqué ne fonctionne que lorsque HR Buzz est ouvert à l'écran "
                            + "— ouvrez l'application et réessayez",
            "Your phone's AI is busy with another app — try again in a minute",
                    "L'IA de votre téléphone est occupée par une autre application — réessayez "
                            + "dans une minute",
            "Your phone has limited HR Buzz's on-device AI to save battery — try again "
                    + "later",
                    "Votre téléphone a limité l'IA embarquée de HR Buzz pour économiser la "
                            + "batterie — réessayez plus tard",
            "Update Android AICore in Google Play to use the on-device coach",
                    "Mettez à jour Android AICore dans Google Play pour utiliser le coach "
                            + "embarqué",
            "There isn't enough free storage for the on-device model",
                    "Il n'y a pas assez d'espace libre pour le modèle embarqué",
            "Your history is too long for the on-device coach to read",
                    "Votre historique est trop long pour le coach embarqué",
            "The on-device model isn't available on this phone right now",
                    "Le modèle embarqué n'est pas disponible sur ce téléphone pour le moment",
            "The on-device coach failed%s",
                    "Le coach embarqué a échoué%s",
            " (code %s)",
                    " (code %s)",
            "%s is ready on this phone",
                    "%s est prêt sur ce téléphone",
            "%s can be downloaded to this phone",
                    "%s peut être téléchargé sur ce téléphone",
            "%s is downloading",
                    "%s est en cours de téléchargement",
            "%s isn't available on this phone. It needs a Pixel enrolled in the AICore "
                    + "developer preview",
                    "%s n'est pas disponible sur ce téléphone. Il faut un Pixel inscrit au "
                            + "programme AICore developer preview",
            // Prefs
            "Running",
                    "Course",
            "Walking",
                    "Marche",
            "Cycling",
                    "Vélo",
            "Hiking",
                    "Randonnée",
            "Gym",
                    "Salle de sport",
            "Other",
                    "Autre",
            // ProfileDialog
            "Heart rate zones, calories and the default alert are worked out from "
                    + "these. They stay on the phone.",
                    "Les zones de fréquence cardiaque, les calories et l'alerte par défaut "
                            + "sont calculées à partir de ces données. Elles restent sur le téléphone.",
            "Age",
                    "Âge",
            "years",
                    "ans",
            "Sex",
                    "Sexe",
            "Male",
                    "Homme",
            "Female",
                    "Femme",
            "Weight",
                    "Poids",
            "Limit from a doctor",
                    "Limite fixée par un médecin",
            "Optional. If you take beta-blockers or have a heart condition, enter the "
                    + "limit your doctor or cardiac rehab team gave you: age-based estimates can "
                    + "be far too high for you.",
                    "Facultatif. Si vous prenez des bêtabloquants ou avez une maladie "
                            + "cardiaque, saisissez la limite donnée par votre médecin ou votre équipe "
                            + "de réadaptation cardiaque\u00a0: les estimations basées sur l'âge peuvent être "
                            + "beaucoup trop élevées pour vous.",
            "About you",
                    "À propos de vous",
            "Save",
                    "Enregistrer",
            "Enter your age (10–100).",
                    "Saisissez votre âge (10–100).",
            "Choose male or female (for calories).",
                    "Choisissez homme ou femme (pour les calories).",
            "Weight should be 30–250 kg, or leave it empty.",
                    "Le poids doit être entre 30 et 250\u00a0kg, ou laissez vide.",
            "A limit should be 60–230 bpm, or leave it empty.",
                    "La limite doit être entre 60 et 230\u00a0bpm, ou laissez vide.",
            // ProgressActivity
            "Worked out on your phone from your sessions. The coach is given the same "
                    + "figures.",
                    "Calculé sur votre téléphone à partir de vos séances. Le coach reçoit les "
                            + "mêmes chiffres.",
            "Nothing recorded in the last %s weeks yet.",
                    "Rien d'enregistré ces %s dernières semaines.",
            "Each week",
                    "Semaine par semaine",
            "%s–%s weeks ago",
                    "Il y a %s–%s semaines",
            "No sessions",
                    "Aucune séance",
            "%s km · %s · %s%s",
                    "%s km · %s · %s%s",
            "Load %s%s",
                    "Charge %s%s",
            " · %s%% of heart rate time in zones 1–2",
                    " · %s\u00a0%% du temps en zones 1–2",
            "Load is the Edwards figure on each summary (minutes in each zone × zone "
                    + "number), added up. A week's \"easy\" share is where the 80/20 rule is "
                    + "checked.",
                    "La charge est la valeur d'Edwards affichée dans chaque résumé (minutes "
                            + "dans chaque zone × numéro de la zone), additionnée. La part «\u00a0facile\u00a0» de "
                            + "la semaine sert à vérifier la règle des 80/20.",
            "Pace and heart rate",
                    "Allure et fréquence cardiaque",
            "Run   %s",
                    "Course  %s",
            "Walk  %s",
                    "Marche  %s",
            "Medians over each week's km splits. Fitter shows as more metres per "
                    + "heartbeat, or a faster pace at the same heart rate. Compare weeks of the "
                    + "same sport; one or two weeks are not a trend.",
                    "Médianes des temps au km de chaque semaine. Une meilleure forme se voit à "
                            + "plus de mètres par battement, ou à une allure plus rapide pour la même "
                            + "fréquence cardiaque. Comparez des semaines du même sport\u00a0; une ou deux "
                            + "semaines ne font pas une tendance.",
            "Steadiness within a session",
                    "Régularité pendant la séance",
            "%.1f%%  %s",
                    "%.1f\u00a0%%  %s",
            "steady",
                    "stable",
            "some drift",
                    "légère dérive",
            "drifted",
                    "dérive marquée",
            "Under 5%: heart rate held steady against pace. Over 10%: it crept up "
                    + "(tired, hot, or faster than your base for now).",
                    "Moins de 5 %\u00a0: la fréquence cardiaque est restée stable par rapport à "
                            + "l'allure. Plus de 10 %\u00a0: elle a grimpé (fatigue, chaleur, ou allure trop "
                            + "rapide pour votre base actuelle).",
            "Resting tests",
                    "Tests au repos",
            "%s   resting %s%s%s",
                    "%s   repos %s%s%s",
            "   VO2max %s",
                    "   VO2max %s",
            "The coach's read",
                    "L'avis du coach",
            "Reading your numbers…",
                    "Lecture de vos chiffres…",
            "Ask the coach what this says",
                    "Demander au coach ce que ça veut dire",
            "Ask again",
                    "Redemander",
            " at ",
                    " à ",
            " · %.2f m per beat",
                    " ·\u00a0%.2f m/batt.",
            "This week",
                    "Cette semaine",
            "Last week",
                    "La semaine dernière",
            "%s weeks ago",
                    "Il y a %s semaines",
            // Provider
            "declined this request",
                    "a refusé cette demande",
            "blocked this request",
                    "a bloqué cette demande",
            "blocked this answer",
                    "a bloqué cette réponse",
            "%s rejected the API key — check it in Coach settings",
                    "%s a refusé la clé API — vérifiez-la dans les réglages du coach",
            "Your %s account is out of credit or over its quota",
                    "Votre compte %s n'a plus de crédit ou a dépassé son quota",
            "%s does not offer the chosen model to this key",
                    "%s ne propose pas le modèle choisi pour cette clé",
            "%s is busy or rate-limiting — try again in a minute",
                    "%s est surchargé ou limite les requêtes — réessayez dans une minute",
            "%s refused the request%s",
                    "%s a refusé la requête%s",
            "%s is having trouble — try again later",
                    "%s rencontre un problème — réessayez plus tard",
            "%s error %s",
                    "%s\u00a0: erreur %s",
            // Recorder
            "GPS unavailable",
                    "GPS indisponible",
            "Waiting for GPS…",
                    "Recherche GPS…",
            "Paused.",
                    "En pause.",
            "Jogging.",
                    "Footing.",
            "Back to walking.",
                    "Retour à la marche.",
            "Walk break.",
                    "Pause marche.",
            "Back to it.",
                    "On reprend.",
            "Resumed.",
                    "C'est reparti.",
            "Session saved. %s",
                    "Séance enregistrée. %s",
            "Heart rate ",
                    "Fréquence cardiaque ",
            "Average heart rate ",
                    "Fréquence cardiaque moyenne ",
            "Pace ",
                    "Allure ",
            "Average pace ",
                    "Allure moyenne ",
            "Looks like %s. Switched to %s.",
                    "Activité détectée\u00a0: %s. Sport changé\u00a0: %s.",
            "Back to %s.",
                    "Retour au sport précédent\u00a0: %s.",
            "Workout complete. Keep going if you like, or finish when you're ready.",
                    "Entraînement terminé. Continuez si vous voulez, ou arrêtez quand vous le "
                            + "souhaitez.",
            "zone %s",
                    "zone %s",
            "zones %s to %s",
                    "zones %s à %s",
            "Step %s of %s. %s, %s, %s%s%s",
                    "Étape %s sur %s. %s, %s, %s%s%s",
            " minute. ",
                    " minute. ",
            " minutes. ",
                    " minutes. ",
            "Heart rate %s. Too high, ease off.",
                    "Fréquence cardiaque %s. Trop haute, ralentissez.",
            "Heart rate %s. Too low, pick it up.",
                    "Fréquence cardiaque %s. Trop basse, accélérez.",
            "Heart rate signal lost. Check the sensor.",
                    "Signal cardiaque perdu. Vérifiez le capteur.",
            // ReportUi
            "Report this answer",
                    "Signaler cette réponse",
            "Report saved",
                    "Signalement enregistré",
            "It is kept on this phone (Coach settings, Reported answers). Email it to "
                    + "the HR Buzz team as well? Your email app opens with the report written "
                    + "out for you to read; nothing is sent until you press Send there.",
                    "Il est conservé sur ce téléphone (réglages du coach, Réponses signalées). "
                            + "L'envoyer aussi par e-mail à l'équipe HR Buzz\u00a0? Votre application "
                            + "d'e-mail s'ouvre avec le signalement déjà rédigé, à relire\u00a0; rien n'est "
                            + "envoyé tant que vous n'appuyez pas sur Envoyer.",
            "Email it",
                    "Envoyer par e-mail",
            "Not now",
                    "Pas maintenant",
            "No email app found. The report stays saved on this phone.",
                    "Aucune application d'e-mail trouvée. Le signalement reste enregistré sur "
                            + "ce téléphone.",
            "No answers reported yet",
                    "Aucune réponse signalée pour l'instant",
            "Reported answers",
                    "Réponses signalées",
            "%s%s saved on this phone. They stay here until you email or delete them, "
                    + "and are also removed by \"Delete everything the coach remembers\".",
                    "%s%s sur ce téléphone. Conservation jusqu'à l'envoi par e-mail ou la "
                            + "suppression\u00a0; «\u00a0Supprimer tout ce que le coach a retenu\u00a0» les efface "
                            + "aussi.",
            " report is",
                    " signalement enregistré",
            " reports are",
                    " signalements enregistrés",
            "Email them",
                    "Envoyer",
            "Delete them",
                    "Supprimer",
            // Reports
            "These are reports about answers an AI service wrote inside the HR Buzz "
                    + "app. ",
                    "Voici des signalements concernant des réponses écrites par un service "
                            + "d'IA dans l'application HR Buzz. ",
            "They were saved on my phone, and I am sending them myself.\n\n",
                    "Ils étaient enregistrés sur mon téléphone, et je les envoie moi-même.\n\n",
            "Please read what is below before you send it: it can include details of ",
                    "Relisez ce qui suit avant l'envoi\u00a0: il peut s'y trouver des détails sur ",
            "my training or health. Delete anything you do not want to share.\n",
                    "mon entraînement ou ma santé. Supprimez tout ce que vous ne voulez pas "
                            + "partager.\n",
            "Wrong or unsafe advice",
                    "Conseil faux ou dangereux",
            "Offensive or inappropriate",
                    "Choquant ou déplacé",
            "Made up, or not about training",
                    "Inventé, ou sans rapport avec l'entraînement",
            "Something else",
                    "Autre chose",
            // SettingsActivity
            "You",
                    "Vous",
            "Used for heart rate zones and calories. Nothing leaves the phone.",
                    "Sert aux zones de fréquence cardiaque et aux calories. Rien ne quitte le "
                            + "téléphone.",
            "Max heart rate",
                    "Fréquence cardiaque max",
            "Auto",
                    "Auto",
            "My own",
                    "Ma valeur",
            "Your max",
                    "Votre max",
            "Resting heart rate",
                    "Fréquence cardiaque au repos",
            "From fitness tests",
                    "Tests de forme",
            "Your resting",
                    "Votre FC au repos",
            "Heart rate zones",
                    "Zones de fréquence cardiaque",
            "Voice guidance",
                    "Guidage vocal",
            "Speaks time, distance, pace and heart rate zone during a session, and "
                    + "says when you go over or under your alert limits. Music ducks while it "
                    + "talks.",
                    "Annonce le temps, la distance, l'allure et la zone de fréquence cardiaque "
                            + "pendant la séance, et vous prévient quand vous dépassez vos limites "
                            + "d'alerte, en haut ou en bas. La musique baisse pendant les annonces.",
            "Workout steps and announcements",
                    "Étapes et annonces de la séance",
            "Buzz only says nothing aloud, so music and audiobooks are never "
                    + "interrupted: a workout step is one long buzz and then one short buzz for "
                    + "each step number, three long ones at the end, and two short ones for an "
                    + "announcement. Alerts always buzz.",
                    "«\u00a0Vibration seule\u00a0» ne dit rien à voix haute\u00a0: la musique et les livres "
                            + "audio ne sont jamais interrompus. Une étape, c'est une longue vibration "
                            + "puis une courte par numéro d'étape\u00a0; trois longues à la fin, et deux "
                            + "courtes pour une annonce. Les alertes vibrent toujours.",
            "Activity",
                    "Activité",
            "Health Connect",
                    "Health Connect",
            "Reads steps and workouts from Health Connect (where Google Fit, Fitbit, "
                    + "Pixel Watch and most fitness apps save them) and counts the minutes you "
                    + "were moving, shown on the home screen. If you allow them, it also reads "
                    + "sleep, distance, resting heart rate and HRV from your watch. The coach is "
                    + "told the daily totals, so it knows how active and rested you are between "
                    + "sessions. Read-only; nothing is written back.",
                    "Lit les pas et les entraînements dans Health Connect (où Google Fit, "
                            + "Fitbit, Pixel Watch et la plupart des applications de sport les "
                            + "enregistrent) et compte les minutes où vous avez bougé, affichées sur "
                            + "l'écran d'accueil. Si vous l'autorisez, lit aussi le sommeil, la "
                            + "distance, la fréquence cardiaque au repos et la VFC de votre montre. Le "
                            + "coach reçoit les totaux du jour\u00a0: il sait ainsi à quel point vous bougez "
                            + "et récupérez entre les séances. Lecture seule\u00a0; rien n'est écrit en "
                            + "retour.",
            "Allow sleep, distance and heart data",
                    "Autoriser le sommeil, la distance et les données cardiaques",
            "Manage access",
                    "Gérer l'accès",
            "Training screen",
                    "Écran d'entraînement",
            "Keep screen on",
                    "Garder l'écran allumé",
            "Hold to pause or finish",
                    "Appui long pour pause ou fin",
            "Pause when standing still",
                    "Pause automatique à l'arrêt",
            "With GPS, a stop of about 8 seconds (a crossing) pauses the session, and "
                    + "moving again resumes it, so time and pace are not dragged down. A pause "
                    + "you made yourself stays until you resume.",
                    "Avec le GPS, un arrêt d'environ 8 secondes (à un passage piéton, par "
                            + "exemple) met la séance en pause, et elle reprend dès que vous repartez\u00a0: "
                            + "le temps et l'allure n'en souffrent pas. Une pause que vous avez faite "
                            + "vous-même dure jusqu'à ce que vous repreniez.",
            "Detect walking, jogging, running and cycling",
                    "Détecter marche, footing, course et vélo",
            "From steps, speed and heart rate. In the first minutes it switches the "
                    + "sport if you are clearly doing another one (with an Undo), and it marks "
                    + "walk breaks in a run and jogging in a walk by itself. Your own presses of "
                    + "the button still count. Never in a coached session's sport, never for Gym "
                    + "or Other.",
                    "D'après les pas, la vitesse et la fréquence cardiaque. Dans les premières "
                            + "minutes, l'application change de sport si vous en faites clairement un "
                            + "autre (avec un bouton Annuler), et elle repère d'elle-même les pauses "
                            + "marche dans une course et le footing dans une marche. Vos propres appuis "
                            + "sur le bouton comptent toujours. Jamais pour le sport d'une séance "
                            + "coachée, jamais pour Salle de sport ou Autre.",
            "Running starts at this pace per km; slower is jogging. Close to it, heart "
                    + "rate in zone 4 or above counts as running.",
                    "La course commence à cette allure par km\u00a0; plus lent, c'est du footing. "
                            + "Près de cette limite, une fréquence cardiaque en zone 4 ou plus compte "
                            + "comme de la course.",
            "The training screen also shows over the lock screen, so a press of the "
                    + "power button is enough to check it.",
                    "L'écran d'entraînement s'affiche aussi par-dessus l'écran verrouillé\u00a0: un "
                            + "appui sur le bouton marche/arrêt suffit pour le consulter.",
            "Alarm",
                    "Alarme",
            "Alerts play on the alarm volume, so they are heard even with media muted.",
                    "Les alertes utilisent le volume des alarmes\u00a0: vous les entendez même si "
                            + "le son multimédia est coupé.",
            "Calm",
                    "Calme",
            "Immediate",
                    "Immédiate",
            "Calm: staying over the limit gets a short buzz after 10 s, the beep after "
                    + "30 s, and then every 10 s; 10 bpm over sounds at once. Immediate: the "
                    + "beep after three readings over, every 5 s.",
                    "Calme\u00a0: si vous restez au-dessus de la limite, courte vibration après "
                            + "10\u00a0s, bip après 30\u00a0s, puis toutes les 10\u00a0s\u00a0; à 10\u00a0bpm de trop, le bip est "
                            + "immédiat. Immédiate\u00a0: bip après trois mesures au-dessus, puis toutes les "
                            + "5\u00a0s.",
            "Play test alert",
                    "Tester l'alerte",
            "Heart rate sensor",
                    "Capteur cardiaque",
            "HR Buzz remembers the first sensor it connects to and ignores others, so "
                    + "it never picks up somebody else's at the gym or a race.",
                    "HR Buzz retient le premier capteur connecté et ignore les autres\u00a0: il ne "
                            + "prendra jamais celui de quelqu'un d'autre à la salle ou en course.",
            "Forget this sensor",
                    "Oublier ce capteur",
            "Background",
                    "Arrière-plan",
            "About",
                    "À propos",
            "HR Buzz %s. No account. Sessions stay on the phone until you export them "
                    + "(TCX/GPX from a session's summary). The internet is used only by the "
                    + "coach, when you turn it on: it sends a summary of your training to the AI "
                    + "service whose key you gave it.",
                    "HR Buzz %s. Pas de compte. Les séances restent sur le téléphone jusqu'à "
                            + "ce que vous les exportiez (TCX/GPX depuis le résumé d'une séance). "
                            + "Internet ne sert qu'au coach, si vous l'activez\u00a0: il envoie un résumé de "
                            + "votre entraînement au service d'IA dont vous avez fourni la clé.",
            "Battery use: unrestricted ✓",
                    "Utilisation de la batterie\u00a0: sans restriction ✓",
            "Allow unrestricted battery use",
                    "Autoriser l'utilisation de la batterie sans restriction",
            "Needs Android 14 or newer",
                    "Nécessite Android 14 ou plus récent",
            "Open Health Connect in Android's settings to change HR Buzz's access",
                    "Ouvrez Health Connect dans les paramètres d'Android pour modifier l'accès "
                            + "de HR Buzz",
            "Health Connect needs Android 14 or newer",
                    "Health Connect nécessite Android 14 ou plus récent",
            "Your own number, e.g. from a lab test or an all-out uphill effort.%s%s",
                    "Votre propre valeur, p. ex. issue d'un test en laboratoire ou d'un effort "
                            + "maximal en côte.%s%s",
            " Highest held for 10 s in a session: %s (%s).",
                    " Valeur la plus haute tenue 10\u00a0s en séance\u00a0: %s (%s).",
            " Until you enter one: 220 − age = %s.",
                    " Tant que vous n'en saisissez pas\u00a0: 220 − âge = %s.",
            "The highest you've held for 10 seconds: %s. If a session goes higher, "
                    + "you'll be asked before it's used.",
                    "La valeur la plus haute que vous ayez tenue 10 secondes\u00a0: %s. Si une "
                            + "séance va plus haut, on vous demandera avant de l'utiliser.",
            "220 − age = %s, Polar's estimate, until a session goes higher (held for "
                    + "10 seconds) and you agree to use it.%s",
                    "220 − âge = %s, l'estimation de Polar, jusqu'à ce qu'une séance aille "
                            + "plus haut (tenue 10 secondes) et que vous acceptiez de l'utiliser.%s",
            " Your highest so far: %s (%s).",
                    " Votre maximum jusqu'ici\u00a0: %s (%s).",
            "Your own number. Fitness tests are still saved, but don't change it.",
                    "Votre propre valeur. Les tests de forme restent enregistrés, mais ne la "
                            + "modifient pas.",
            "The middle of your last three fitness tests, so one restless morning "
                    + "doesn't move it. Latest: %s on %s.",
                    "La valeur médiane de vos trois derniers tests de forme\u00a0: un matin agité "
                            + "ne la fait pas bouger. Le dernier\u00a0: %s\u00a0bpm (%s).",
            "No fitness test in the last 90 days. Do one in the morning from the home "
                    + "screen and it fills in here.",
                    "Pas de test de forme ces 90 derniers jours. Faites-en un le matin depuis "
                            + "l'écran d'accueil et la valeur s'affichera ici.",
            "Talk test: %s. After three sessions in which you could talk in full "
                    + "sentences, this shows what that says about your zones.",
                    "Test de la parole\u00a0: %s. Après trois séances où vous pouviez parler en "
                            + "phrases entières, vous verrez ici ce que cela dit de vos zones.",
            "not answered yet",
                    "pas encore de réponse",
            "answered on %s%s",
                    "réponse donnée pour %s%s",
            "Talk test: you could talk in full sentences at an average of up to %s bpm "
                    + "(%s sessions). ",
                    "Test de la parole\u00a0: vous pouviez parler en phrases entières jusqu'à "
                            + "%s\u00a0bpm de moyenne (%s séances). ",
            "That is above your zone 2, so easy coached steps beep above %s instead of "
                    + "%s. Your zones stay as they are.",
                    "C'est au-dessus de votre zone 2\u00a0: les étapes faciles du coach sonnent "
                            + "donc au-dessus de %s au lieu de %s. Vos zones ne changent pas.",
            "That fits your zones.",
                    "C'est cohérent avec vos zones.",
            " (entered)",
                    " (saisie)",
            " (from your sessions)",
                    " (d'après vos séances)",
            " (estimated from age)",
                    " (estimée selon l'âge)",
            "\nHRmax ",
                    "\nFC max ",
            "Remembered: %s",
                    "Capteur retenu\u00a0: %s",
            "None remembered yet — the next sensor found will be used",
                    "Aucun capteur retenu — le prochain trouvé sera utilisé",
            "Each km",
                    "1 km",
            "1 min",
                    "1 min",
            "5 min",
                    "5 min",
            "10 min",
                    "10 min",
            "Voice + buzz",
                    "Voix + vibration",
            "Voice",
                    "Voix",
            "Buzz only",
                    "Vibration seule",
            // SummaryActivity
            "Session not found",
                    "Séance introuvable",
            "Imported from a TCX file",
                    "Importée d'un fichier TCX",
            "Coached: %s%s",
                    "Coaché\u00a0: %s%s",
            "Duration",
                    "Durée",
            "Distance km",
                    "Distance km",
            "Avg pace /km",
                    "Allure moy. /km",
            "Best pace /km",
                    "Meilleure allure /km",
            "Avg HR",
                    "FC moy.",
            "Max HR",
                    "FC max",
            "Calories kcal",
                    "Calories kcal",
            "Training load",
                    "Charge",
            "% of HRmax avg",
                    "% FC max moy.",
            " jogging stretch",
                    " passage en footing",
            " jogging stretches",
                    " passages en footing",
            " walk break",
                    " pause marche",
            " walk breaks",
                    " pauses marche",
            "%s · %s · %s km, included above",
                    "%s · %s · %s km, inclus ci-dessus",
            "Load %s · %s",
                    "Charge %s · %s",
            "%s%% of your usual session",
                    "%s\u00a0%% de votre séance habituelle",
            "Load adds up the minutes in each zone times the zone number.",
                    "La charge additionne les minutes dans chaque zone multipliées par le "
                            + "numéro de la zone.",
            "Heart rate zones (HRmax %s)",
                    "Zones de fréquence cardiaque (FC max %s)",
            "Pace",
                    "Allure",
            "Route (coloured by zone)",
                    "Tracé (couleur selon la zone)",
            "Splits",
                    "Temps par km",
            "km %s",
                    "km %s",
            "%s /km",
                    "%s /km",
            "Notes",
                    "Notes",
            "Training notes",
                    "Notes d'entraînement",
            "Export",
                    "Exporter",
            "TCX keeps heart rate, distance and route: import it into Strava, Garmin "
                    + "Connect, TrainingPeaks, Runalyze… GPX is the route with heart rate, for "
                    + "maps.",
                    "Le TCX garde la fréquence cardiaque, la distance et le tracé\u00a0: "
                            + "importez-le dans Strava, Garmin Connect, TrainingPeaks, Runalyze… Le GPX, "
                            + "c'est le tracé avec la fréquence cardiaque, pour les cartes.",
            "Share TCX",
                    "Partager le TCX",
            "Share GPX",
                    "Partager le GPX",
            "Delete session",
                    "Supprimer la séance",
            "Delete this session? This cannot be undone.",
                    "Supprimer cette séance\u00a0? C'est irréversible.",
            "%s%s · %s · %s km, included above",
                    "%s%s · %s · %s km, inclus ci-dessus",
            " ride",
                    " trajet à vélo",
            " rides",
                    " trajets à vélo",
            " min",
                    " min",
            "Plan vs actual",
                    "Prévu et réalisé",
            "zones %s–%s",
                    "zones %s–%s",
            "not reached",
                    "pas atteinte",
            "%s of %s",
                    "%s sur %s",
            "%s · no heart rate in this step",
                    "%s · pas de fréquence cardiaque pendant cette étape",
            "% below · ",
                    "\u00a0% en dessous · ",
            "% in target",
                    "\u00a0% dans la cible",
            "% above",
                    "\u00a0% au-dessus",
            "Average %s bpm · %s, target %s–%s",
                    "Moyenne %s bpm · %s, cible %s–%s",
            "HOW WAS IT?",
                    "COMMENT C'ÉTAIT\u00a0?",
            "In the main part, could you talk?",
                    "Pendant la partie principale, pouviez-vous parler\u00a0?",
            "The coach checks your zones against this: if \"easy\" runs keep coming out "
                    + "as hard by heart rate, your max heart rate may be off.",
                    "Le coach s'en sert pour vérifier vos zones\u00a0: si des sorties «\u00a0faciles\u00a0» "
                            + "ressortent sans cesse comme intenses, votre fréquence cardiaque maximale "
                            + "est peut-être mal réglée.",
            "How did it feel?",
                    "Quel était votre ressenti\u00a0?",
            "Next: %s",
                    "Ensuite\u00a0: %s",
            "\nNext: ",
                    "\nEnsuite\u00a0: ",
            "Debrief of a %s session",
                    "Débrief d'une séance\u00a0: %s",
            "Updating with your answer…",
                    "Mise à jour avec votre réponse…",
            "Reading your session…",
                    "Lecture de votre séance…",
            "The coach will debrief in a moment. Answer \"could you talk?\" and it will "
                    + "use it.",
                    "Le coach fera le débrief dans un instant. Répondez à «\u00a0pouviez-vous "
                            + "parler\u00a0?\u00a0» et il en tiendra compte.",
            "Debrief now",
                    "Débriefer maintenant",
            "Ask the coach about this session",
                    "Interroger le coach sur cette séance",
            "Could you talk during these?",
                    "Pouviez-vous parler pendant ces séances\u00a0?",
            "%s, %s, avg HR %s",
                    "%s, %s, FC moy. %s",
            "Nothing to export",
                    "Rien à exporter",
            "Share %s",
                    "Partager\u00a0: %s",
            "Awful",
                    "Très mal",
            "Poor",
                    "Mal",
            "Good",
                    "Bien",
            "Great",
                    "Super",
            // T
            "%s%%",
                    "%s\u00a0%%",
            // Training
            "Too short to rate",
                    "Trop court pour être évalué",
            "Maximal — speed and VO2max",
                    "Maximal — vitesse et VO2max",
            "Threshold — sustained high speed",
                    "Seuil — vitesse élevée soutenue",
            "Tempo — aerobic fitness",
                    "Tempo — capacité aérobie",
            "Base endurance",
                    "Endurance fondamentale",
            "Recovery",
                    "Récupération",
            "Light",
                    "Légère",
            "Moderate",
                    "Modérée",
            "Hard",
                    "Intense",
            "Very hard",
                    "Très intense",
            "Week of %s %s",
                    "Semaine du %s %s",
            "Step ",
                    "Étape ",
            " of ",
                    " sur ",
            "Under a minute left. ",
                    "Moins d'une minute restante. ",
            " minute left. ",
                    " minute restante. ",
            " minutes left. ",
                    " minutes restantes. ",
            "%.2f kilometres. ",
                    "%.2f kilomètres. ",
            ", in target.",
                    ", dans la cible.",
            ", above target. Ease off.",
                    ", au-dessus de la cible. Ralentissez.",
            ", below target. Pick it up.",
                    ", en dessous de la cible. Accélérez.",
            " hour ",
                    " heure ",
            " hours ",
                    " heures ",
            ", zone ",
                    ", zone ",
            "Below zones",
                    "Sous les zones",
            "Very light",
                    "Très légère",
            "Maximum",
                    "Maximale",
            // TrainingActivity
            "Pace /km",
                    "Allure /km",
            "Walk break",
                    "Pause marche",
            "Finish",
                    "Terminer",
            "PLAN DONE · %s",
                    "PLAN TERMINÉ · %s",
            "%sKeep going, or hold Finish.",
                    "%sContinuez, ou maintenez Terminer.",
            "%s%% in target. ",
                    "%s\u00a0%% dans la cible. ",
            "STEP %s OF %s · %s",
                    "ÉTAPE %s SUR %s · %s",
            "Stay between %s and %s",
                    "Restez entre %s et %s",
            "Stay under %s",
                    "Restez sous %s",
            ". Next: ",
                    ". Ensuite\u00a0: ",
            "Hold a button to pause or finish",
                    "Maintenez un bouton pour mettre en pause ou terminer",
            "Hold to %s",
                    "Maintenez le bouton\u00a0: %s",
            "Finish and save this session?",
                    "Terminer et enregistrer cette séance\u00a0?",
            "Keep going",
                    "Continuer",
            "Too short to save",
                    "Trop court pour être enregistré",
            "%s · paused",
                    "%s · en pause",
            " · jogging",
                    " · footing",
            " · walk break",
                    " · marche",
            "Undo: back to %s",
                    "Annuler\u00a0: retour à %s",
            "Back to walking",
                    "Reprendre la marche",
            "Jog",
                    "Footing",
            "Back to running",
                    "Reprendre la course",
            "Sensor ",
                    "Capteur ",
            "Zone %s · %s",
                    "Zone %s · %s",
            "Sensor not connected",
                    "Capteur non connecté",
            "Jogging — marked for the coach",
                    "Footing — noté pour le coach",
            "Walk break — still recording, low alert off",
                    "L'enregistrement continue, sans alerte basse",
            "No skin contact — check the sensor",
                    "Pas de contact avec la peau — vérifiez le capteur",
            "Coached: %s",
                    "Coaché\u00a0: %s",
            "Alerts %s–%s",
                    "Alertes %s–%s",
            "Alert above %s",
                    "Alerte au-dessus de %s",
            "Alerts off",
                    "Alertes désactivées",
            // ZoneBarsView
            "Below  <%s",
                    "Sous  <%s",
            // layout
            "bpm",
                    "bpm",
            "No skin contact — wet the electrodes and tighten the strap, or snug the "
                    + "watch on your wrist",
                    "Pas de contact avec la peau — mouillez les électrodes et resserrez la "
                            + "ceinture, ou ajustez la montre au poignet",
            "Alert above",
                    "Alerte haute",
            "Alert below",
                    "Alerte basse",
            "off",
                    "aucune",
            "The upper alert works any time the strap is connected. The lower one only "
                    + "during a session, once you have first reached it, so warming up does not "
                    + "set it off.",
                    "L'alerte haute fonctionne dès que la ceinture est connectée. L'alerte "
                            + "basse, seulement pendant une séance et une fois ce niveau atteint\u00a0: "
                            + "l'échauffement ne la déclenche donc pas.",
            "Start a free session instead",
                    "Commencer plutôt une séance libre",
            "Sport",
                    "Sport",
            "Fitness test (resting HR, HRV, VO2max)",
                    "Test de forme (FC au repos, VFC, VO2max)",
            "Android may stop HR Buzz in the background during long sessions. Tap to "
                    + "allow unrestricted battery use.",
                    "Android peut arrêter HR Buzz en arrière-plan pendant les longues séances. "
                            + "Touchez pour autoriser l'utilisation de la batterie sans restriction.",
            "Latest sessions",
                    "Dernières séances",
            "Import TCX",
                    "Importer un TCX",
            "Nothing recorded yet. Pick a sport and press Start.",
                    "Rien d'enregistré pour l'instant. Choisissez un sport et appuyez sur "
                            + "Démarrer.",
            // Other
            "riding",
                    "vélo",
            "no watch with HR Buzz is connected",
                    "aucune montre avec HR Buzz n'est connectée",
            "Wear OS is not set up on this phone",
                    "Wear OS n'est pas configuré sur ce téléphone",
            "Language",
                    "Langue",
            "Phone's language",
                    "Langue du téléphone",
            "The voice and the coach use it too. The coach translates today's "
                    + "plan; earlier messages stay as they are.",
                    "La voix et le coach l'utilisent aussi. Le coach traduit le programme du "
                            + "jour ; les messages précédents restent tels quels.",
            "VO2max",
                    "VO2max",
            "VO2max\nml/kg/min",
                    "VO2max\nml/kg/min",
            "EEEE d MMMM yyyy, HH:mm",
                    "EEEE d MMMM yyyy, HH:mm",
            "the watch did not answer. Is it connected, with HR Buzz updated?",
                    "la montre n'a pas répondu. Est-elle connectée, avec HR Buzz à jour\u00a0?",
    };
}

package com.enftc.hrbuzz;

/**
 * Spanish, as pairs: the English text in the code, then what is shown. See {@link T}.
 *
 * "Tú" throughout, in the terms of the Spanish store listing (pulso, VFC, ritmo, sesión).
 * Placeholders (%s) must match the English ones; I18nTest checks that, and that nothing is
 * missing. A no-break space goes between a number and its unit or %.
 */
final class Es {

    private Es() {
    }

    static final String[] TABLE = {
            // AboutNumbersActivity
            "About these numbers",
                    "Sobre estos números",
            "The fitness test gives five numbers. This page says what each one is, how "
                    + "it is worked out, and what has and has not been checked.",
                    "El test de forma da cinco números. Esta página explica qué es cada uno, "
                            + "cómo se calcula y qué se ha comprobado y qué no.",
            "What goes in",
                    "Qué se mide",
            "The strap sends a heart rate about once a second and, with each beat, the "
                    + "time since the previous beat (an RR interval). The strap finds the beats "
                    + "itself; HR Buzz never sees the ECG. The first 2 minutes of the 5-minute "
                    + "test are for settling and are thrown away. The last 3 minutes are "
                    + "measured.",
                    "La banda envía el pulso más o menos una vez por segundo y, con cada "
                            + "latido, el tiempo transcurrido desde el anterior (un intervalo RR). Los "
                            + "latidos los detecta la propia banda; HR Buzz nunca ve el ECG. Los "
                            + "primeros 2 minutos del test de 5 minutos son para estabilizarse y se "
                            + "descartan. Los últimos 3 minutos son los que se miden.",
            "Resting HR",
                    "Pulso en reposo",
            "The average of the once-a-second heart rate readings in the measured 3 "
                    + "minutes. Your profile can follow the middle of your last three tests.",
                    "La media de las lecturas de pulso, una por segundo, durante los 3 minutos "
                            + "medidos. Tu perfil puede seguir el valor central de tus tres últimos "
                            + "tests.",
            "HRV: RMSSD, SDNN and pNN50",
                    "VFC: RMSSD, SDNN y pNN50",
            "All three describe how much the time between beats varies. A higher value "
                    + "generally means more variation, which usually goes with being rested. "
                    + "What counts as high or low depends on age and fitness, so compare "
                    + "yourself with yourself, taken the same way each time.",
                    "Los tres describen cuánto varía el tiempo entre latidos. Un valor más "
                            + "alto suele indicar más variación, algo que normalmente acompaña al "
                            + "descanso. Qué es alto o bajo depende de la edad y la forma física, así "
                            + "que compárate contigo, con tests hechos siempre de la misma manera.",
            "RMSSD: the typical size of the change from one beat interval to the next "
                    + "(root mean square of successive differences). It mostly reflects quick, "
                    + "breathing-linked changes and is the one the coach uses.\n\nSDNN: the "
                    + "standard deviation of all the intervals, so it also includes slower "
                    + "swings. It grows with the length of the recording, so only compare it "
                    + "with other 3-minute tests.\n\npNN50: the share of neighbouring intervals "
                    + "that differ by more than 50 ms. It is a percentage and is 0 for many "
                    + "people with low variation, which is a real result, not a failure.",
                    "RMSSD: el tamaño típico del cambio entre un intervalo y el siguiente "
                            + "(raíz cuadrada de la media de las diferencias sucesivas al cuadrado). "
                            + "Refleja sobre todo los cambios rápidos ligados a la respiración y es el "
                            + "que usa el entrenador.\n\nSDNN: la desviación estándar de todos los "
                            + "intervalos, así que incluye también las variaciones más lentas. Crece con "
                            + "la duración de la grabación, por lo que solo debes compararlo con otros "
                            + "tests de 3 minutos.\n\npNN50: la proporción de intervalos vecinos que "
                            + "difieren en más de 50\u00a0ms. Es un porcentaje y vale 0 en muchas personas "
                            + "con poca variación: es un resultado real, no un fallo.",
            "How beats are cleaned",
                    "Cómo se filtran los latidos",
            "An interval is dropped if it is shorter than 300 ms, longer than 2000 ms, "
                    + "or differs from the one before by more than 25%. That removes missed and "
                    + "extra beats from the strap. A difference is only taken between two "
                    + "intervals that were next to each other in what the strap sent: when one "
                    + "is dropped, the pair on either side of it is skipped, because the gap "
                    + "would otherwise look like a big change from beat to beat. The test shows "
                    + "how many clean beats it used, and gives no HRV with fewer than 60.",
                    "Un intervalo se descarta si dura menos de 300\u00a0ms o más de 2000\u00a0ms, o si "
                            + "difiere del anterior en más de un 25\u00a0%. Así se eliminan los latidos "
                            + "perdidos o de más. Solo se calcula la diferencia entre dos intervalos que "
                            + "iban seguidos en lo que envió la banda: cuando se descarta uno, se omite "
                            + "el par que lo rodea, porque el hueco parecería un gran cambio entre "
                            + "latidos. El test muestra cuántos latidos válidos ha usado y no da la VFC "
                            + "con menos de 60.",
            "15.3 × your max heart rate ÷ your resting heart rate (Uth et al., 2004). "
                    + "It uses nothing else, so it is only as good as the max heart rate in your "
                    + "profile, and for one person it can be well off. Read it as a trend "
                    + "between tests, not as a lab result.",
                    "15,3 × tu pulso máximo ÷ tu pulso en reposo (Uth et al., 2004). No usa "
                            + "nada más, así que solo es tan bueno como el pulso máximo de tu perfil, y "
                            + "en una persona concreta puede desviarse bastante. Tómalo como una "
                            + "tendencia entre tests, no como un resultado de laboratorio.",
            "What has been checked",
                    "Qué se ha comprobado",
            "The formulas are tested against figures worked out by hand, including the "
                    + "cleaning and the skipped pairs. The app has been used with a real Polar "
                    + "H10.\n\nWhat has not been done: the numbers have not been compared with a "
                    + "reference ECG, with a laboratory, or with another HRV app on the same "
                    + "recordings, and there is no accuracy figure for them. Treat them as a "
                    + "consistent personal measurement, not a validated one.",
                    "Las fórmulas se han probado con cifras calculadas a mano, incluidos el "
                            + "filtrado y los pares omitidos. La aplicación se ha usado con una Polar "
                            + "H10 real.\n\nLo que no se ha hecho: los números no se han comparado con un "
                            + "ECG de referencia, ni con un laboratorio, ni con otra aplicación de VFC "
                            + "sobre las mismas grabaciones, y no hay una cifra de precisión. Trátalos "
                            + "como una medida personal y constante, no como una medida validada.",
            "Limits",
                    "Límites",
            "Three minutes is short. Posture, breathing, caffeine, a bad night or a "
                    + "full bladder all move the numbers, so one test means little and a run of "
                    + "tests means more. The app cannot tell an irregular heart rhythm from "
                    + "noise: with one, the HRV numbers mean nothing. This is not a medical "
                    + "device and does not diagnose anything; if something about your heart "
                    + "worries you, see a doctor.",
                    "Tres minutos es poco. La postura, la respiración, la cafeína, una mala "
                            + "noche o la vejiga llena mueven los números: un solo test dice poco y una "
                            + "serie de tests dice más. La aplicación no distingue un ritmo cardiaco "
                            + "irregular del ruido: en ese caso, los números de VFC no significan nada. "
                            + "Esto no es un producto sanitario y no diagnostica nada; si algo de tu "
                            + "corazón te preocupa, acude al médico.",
            "Where the numbers go",
                    "Adónde van los números",
            "Every test is saved on the phone. If you use the coach, resting HR, RMSSD "
                    + "and VO2max go to the AI service you chose, as listed in the coach "
                    + "settings. SDNN and pNN50 stay on the phone.",
                    "Cada test se guarda en el teléfono. Si usas el entrenador, el pulso en "
                            + "reposo, el RMSSD y el VO2máx se envían al servicio de IA que hayas "
                            + "elegido, como se indica en los ajustes del entrenador. El SDNN y el pNN50 "
                            + "se quedan en el teléfono.",
            // Coach
            "This build of HR Buzz has no on-device coach",
                    "Esta versión de HR Buzz no incluye el entrenador en el teléfono",
            "Using %s",
                    "Servicio en uso: %s",
            "This phone · %s",
                    "Este teléfono · %s",
            "Couldn't store the key on this phone",
                    "No se ha podido guardar la clave en este teléfono",
            "Can't make today harder: it is already as hard as the plan allows, or "
                    + "your resting heart rate says to keep it easy.",
                    "Hoy no se puede hacer más dura: ya lo es tanto como permite el plan, o tu "
                            + "pulso en reposo aconseja ir suave.",
            "Add your API key in Coach settings",
                    "Añade tu clave API en los ajustes del entrenador",
            "The coach's plan could not be read",
                    "No se ha podido leer el plan del entrenador",
            "Rest after reporting a symptom.",
                    "Descanso tras avisar de un síntoma.",
            "Add your API key first",
                    "Añade primero tu clave API",
            "Done — today's plan is updated.",
                    "Hecho: el plan de hoy está actualizado.",
            "No API key",
                    "Falta la clave API",
            // watch answer
            "the watch could not read the setup",
                    "el reloj no ha podido leer la configuración",
            "update HR Buzz on the watch first",
                    "actualiza primero HR Buzz en el reloj",
            "there was no key in it",
                    "no contenía ninguna clave",
            "the watch could not store the key",
                    "el reloj no ha podido guardar la clave",
            // CoachActivity
            "Ask the coach…",
                    "Pregunta al entrenador…",
            "Speak",
                    "Hablar",
            "Speak to the coach",
                    "Hablar con el entrenador",
            "Send",
                    "Enviar",
            "Coach",
                    "Entrenador",
            "Progress",
                    "Progreso",
            "Settings",
                    "Ajustes",
            "Do a fitness test in the morning and the coach will factor in how rested "
                    + "you are.",
                    "Haz un test de forma por la mañana y el entrenador tendrá en cuenta "
                            + "cuánto has descansado.",
            "Today",
                    "Hoy",
            "Today's plan",
                    "Plan de hoy",
            "%s · %s min",
                    "%s · %s min",
            "About %s km at your usual pace",
                    "Unos %s km a tu ritmo habitual",
            "Next days",
                    "Próximos días",
            "What the coach keeps in mind",
                    "Lo que el entrenador tiene en cuenta",
            "Forget",
                    "Olvidar",
            "Picked up from your messages and sent with every plan.",
                    "Sacado de tus mensajes y enviado con cada plan.",
            "Conversation",
                    "Conversación",
            "Ask anything, or tap a suggestion below: “I only have 20 minutes” changes "
                    + "today's plan for you.",
                    "Pregunta lo que quieras o toca una sugerencia de abajo: «Solo tengo 20 "
                            + "minutos» cambia el plan de hoy por ti.",
            "Coach is thinking…",
                    "El entrenador está pensando…",
            "Last 7 days",
                    "Últimos 7 días",
            "Sessions",
                    "Sesiones",
            "Time",
                    "Tiempo",
            "Load vs week before",
                    "Carga frente a la sem. anterior",
            "Easy (Z1–2)",
                    "Suave (Z1–2)",
            "TODAY, UPDATED",
                    "HOY, ACTUALIZADO",
            "TODAY'S PLAN, UPDATED",
                    "PLAN DE HOY, ACTUALIZADO",
            "Start now",
                    "Empezar ahora",
            "Undo",
                    "Deshacer",
            "Back to the previous plan",
                    "Se ha recuperado el plan anterior",
            "Start this session",
                    "Empezar esta sesión",
            "Talk to the coach",
                    "Habla con el entrenador",
            "No speech recognition on this phone",
                    "Este teléfono no tiene reconocimiento de voz",
            // CoachJob
            "Today's plan each morning",
                    "El plan de hoy, cada mañana",
            "Rest day",
                    "Día de descanso",
            "Resting test first",
                    "Primero, test en reposo",
            "Start",
                    "Empezar",
            "Ready to plan today",
                    "Todo listo para planificar el día",
            "Open HR Buzz and the coach on this phone will make it.",
                    "Abre HR Buzz y el entrenador de este teléfono hará el plan.",
            "Couldn't plan today",
                    "No se ha podido planificar el día",
            "%s. Open HR Buzz to try again.",
                    "%s. Abre HR Buzz para volver a intentarlo.",
            // CoachLogic
            "No recent fitness test",
                    "No hay un test de forma reciente",
            "Last fitness test was over a day ago",
                    "El último test de forma es de hace más de un día",
            "Resting HR %s · building your baseline",
                    "Pulso en reposo %s · creando tu referencia",
            "Take it easy · resting HR %s, usually %s",
                    "Tómatelo con calma · pulso en reposo %s, normalmente %s",
            "A bit tired · resting HR %s, usually %s",
                    "Algo de cansancio · pulso en reposo %s, normalmente %s",
            "Ready · resting HR %s, normal",
                    "A punto · pulso en reposo %s, normal",
            " · HRV steady",
                    " · VFC estable",
            " · HRV ",
                    " · VFC ",
            "From your watch: %s",
                    "Según tu reloj: %s",
            "Made easy: your resting heart rate is well above normal",
                    "Suavizada: tu pulso en reposo está muy por encima de lo normal",
            "Hard parts softened: your resting heart rate is up a little",
                    "Partes duras suavizadas: tu pulso en reposo está algo alto",
            "Kept to your usual %s min while there are no recent sessions to build on",
                    "Limitada a tus %s\u00a0min habituales mientras no haya sesiones recientes en "
                            + "las que basarse",
            "Shortened to %s min, the longest session the coach plans",
                    "Acortada a %s\u00a0min, la sesión más larga que planifica el entrenador",
            "%s Today is %s min after the app's safety checks.",
                    "%s Hoy son %s\u00a0min tras las comprobaciones de seguridad de la aplicación.",
            "Rest today, as you asked. The rest of the week stays as planned; rested "
                    + "legs make the next session better.",
                    "Hoy, descanso, como has pedido. El resto de la semana sigue igual; con "
                            + "las piernas descansadas, la próxima sesión saldrá mejor.",
            "Shortened to %s min, same steps and zones.",
                    "Acortada a %s\u00a0min, con los mismos pasos y zonas.",
            "A step up today: hold zone %s.",
                    "Hoy subimos un punto: mantente en zona %s.",
            "%s to %s",
                    "%s a %s",
            "%s moved up to zone %s.",
                    "%s sube a zona %s.",
            "Why this plan?",
                    "¿Por qué este plan?",
            "Why a rest day?",
                    "¿Por qué descanso hoy?",
            "Am I improving?",
                    "¿Estoy mejorando?",
            // chips
            "Plan my day",
                    "Planificar mi día",
            "I want to train",
                    "Quiero entrenar",
            "What's tomorrow?",
                    "¿Qué toca mañana?",
            "I feel tired",
                    "Tengo cansancio",
            "Can I do more today?",
                    "¿Puedo hacer más hoy?",
            "I only have 20 minutes",
                    "Solo tengo 20 minutos",
            "Make it easier",
                    "Hazla más suave",
            "Move today to tomorrow",
                    "Pasa lo de hoy a mañana",
            "My legs are sore",
                    "Tengo agujetas en las piernas",
            "Am I overdoing it?",
                    "¿Me estoy pasando?",
            // CoachSetupActivity
            "Plans each day from your goal and your HR Buzz history, sets your alerts "
                    + "and talks you through the session. Everything else in HR Buzz works "
                    + "without it. Changes save as you leave this screen.",
                    "Planifica cada día según tu objetivo y tu historial de HR Buzz, ajusta "
                            + "tus avisos y te guía con la voz durante la sesión. Todo lo demás de HR "
                            + "Buzz funciona sin él. Los cambios se guardan al salir de esta pantalla.",
            "Use the coach",
                    "Usar el entrenador",
            "Service",
                    "Servicio",
            "Use it",
                    "Usarla",
            "Your API key",
                    "Tu clave API",
            "Saved — paste a new one to replace it",
                    "Clave guardada",
            "Paste a key",
                    "Pega una clave",
            "Paste from clipboard",
                    "Pegar",
            "There is no key on the clipboard. Copy one from the service's page first.",
                    "No hay ninguna clave en el portapapeles. Copia antes una desde la página "
                            + "del servicio.",
            "Check the key",
                    "Comprobar la clave",
            "Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini and "
                    + "DeepSeek keys)",
                    "HR Buzz no reconoce esta clave (funciona con claves de OpenAI, Claude, "
                            + "Gemini y DeepSeek)",
            "Looks like a %s key. HR Buzz checks it when you save and picks the model.",
                    "Parece una clave de %s. HR Buzz la comprueba al guardar y elige el modelo.",
            "Paste an API key from OpenAI (ChatGPT), Claude, Gemini or DeepSeek. HR "
                    + "Buzz works out which one it is, checks it and chooses the model itself. "
                    + "The key is encrypted with a key held by Android's keystore and only ever "
                    + "sent to that service over HTTPS.",
                    "Pega una clave API de OpenAI (ChatGPT), Claude, Gemini o DeepSeek. HR "
                            + "Buzz averigua de cuál es, la comprueba y elige el modelo. La clave se "
                            + "cifra con otra guardada en el almacén de claves de Android y solo se "
                            + "envía a ese servicio, por HTTPS.",
            "Need a key? Open the page where you create one, copy it, and come back:",
                    "¿Necesitas una clave? Abre la página donde se crea, cópiala y vuelve aquí:",
            "Step by step: how to get a key, and what it costs",
                    "Paso a paso: cómo conseguir una clave y cuánto cuesta",
            "A coach usually costs from a few cents to a few dollars a month, "
                    + "depending on the service; the guide has the current figures. Why a key "
                    + "and not a sign-in? A ChatGPT, Claude or Gemini subscription covers that "
                    + "company's own app. Other apps use API keys, billed by use, and Anthropic "
                    + "does not allow other apps to sign in with a Claude account.",
                    "Un entrenador suele costar desde unos céntimos hasta unos pocos dólares "
                            + "al mes, según el servicio; la guía tiene las cifras actuales. ¿Por qué "
                            + "una clave y no iniciar sesión? Una suscripción a ChatGPT, Claude o Gemini "
                            + "cubre la aplicación de esa empresa. Las demás aplicaciones usan claves "
                            + "API, que se cobran por uso, y Anthropic no permite que otras aplicaciones "
                            + "inicien sesión con una cuenta de Claude.",
            "1 · What for?",
                    "1 · ¿Para qué?",
            "Or describe it in your own words:",
                    "O descríbelo con tus palabras:",
            "e.g. 12-15 km most days, for my sleep",
                    "p. ej., 12-15\u00a0km casi todos los días, para dormir mejor",
            "A target, if you have one: e.g. 10K under 55 min, resting HR under 55",
                    "Meta, p. ej., 10K en menos de 55 min",
            "By when: e.g. March 2027",
                    "Para cuándo: p. ej., marzo de 2027",
            "2 · Days a week",
                    "2 · Días por semana",
            "3 · Time on a weekday",
                    "3 · Tiempo entre semana",
            "%s min",
                    "%s min",
            "4 · Anything to work around?",
                    "4 · ¿Algo que tener en cuenta?",
            "Or type it, e.g. asthma, flat routes only",
                    "O escríbelo, p. ej., asma, solo rutas llanas",
            "Plan ready each morning at",
                    "Plan listo cada mañana a las",
            "Off",
                    "No",
            "A notification with today's plan and a Start button. Off: the plan is "
                    + "made when you open the app.",
                    "Una notificación con el plan de hoy y un botón Empezar. No: el plan se "
                            + "hace al abrir la aplicación.",
            "What the coach sees",
                    "Qué ve el entrenador",
            "Session totals: date, sport, time, distance, average and max heart rate, "
                    + "minutes in each zone, km splits, load, how it felt, the talk test, your "
                    + "notes, and trends worked out from them",
                    "Totales de cada sesión: fecha, deporte, tiempo, distancia, pulso medio y "
                            + "máximo, minutos en cada zona, parciales por km, carga, sensaciones, la "
                            + "prueba del habla, tus notas y las tendencias que se calculan con ellos",
            "Resting heart rate, HRV and VO2max from fitness tests",
                    "Pulso en reposo, VFC y VO2máx de los tests de forma",
            "Your morning check-ins, what was planned each day and what you changed, "
                    + "and what the coach keeps in mind",
                    "Tus respuestas de la mañana, lo que estaba previsto cada día y lo que has "
                            + "cambiado, y lo que el entrenador tiene en cuenta",
            "From Health Connect, per day for two weeks: move minutes, steps, km, "
                    + "hours of sleep and when, resting heart rate and HRV (daily totals only, "
                    + "not the records behind them)",
                    "De Health Connect, por día durante dos semanas: minutos en movimiento, "
                            + "pasos, km, horas de sueño y a qué hora, pulso en reposo y VFC (solo "
                            + "totales diarios, no los registros de los que salen)",
            "Age, sex, weight, max heart rate and where it came from, your answers "
                    + "above",
                    "Edad, sexo, peso, pulso máximo y de dónde sale, tus respuestas de arriba",
            "Never: GPS routes or location, second-by-second heart rate, beat-to-beat "
                    + "(RR) data, your name, contacts",
                    "Nunca: rutas GPS ni ubicación, pulso segundo a segundo, datos de latido a "
                            + "latido (RR), tu nombre, contactos",
            "Reported answers (%s)",
                    "Respuestas denunciadas (%s)",
            "See the last message sent",
                    "Ver el último mensaje enviado",
            "Delete everything the coach remembers",
                    "Borrar todo lo que el entrenador recuerda",
            "Delete today's plan and its history, the conversation, what the coach "
                    + "keeps in mind, your check-ins, the request log and all session debriefs? "
                    + "Your sessions themselves stay.",
                    "¿Borrar el plan de hoy y su historial, la conversación, lo que el "
                            + "entrenador tiene en cuenta, tus respuestas de la mañana, el registro de "
                            + "peticiones y todos los análisis de sesión? Tus sesiones se conservan.",
            "Delete",
                    "Borrar",
            "Coach memory deleted",
                    "Memoria del entrenador borrada",
            "Cancel",
                    "Cancelar",
            "Done",
                    "Listo",
            "Make my plan",
                    "Hacer mi plan",
            "Key not saved: it is not an OpenAI, Claude, Gemini or DeepSeek key",
                    "Clave no guardada: no es de OpenAI, Claude, Gemini ni DeepSeek",
            "Saved. Add an API key to switch the coach on",
                    "Guardado. Añade una clave API para activar el entrenador",
            "Coach saved",
                    "Entrenador guardado",
            "Checking the key…",
                    "Comprobando la clave…",
            "Key not saved: %s%s",
                    "Clave no guardada: %s%s",
            ". Your previous key is still in use.",
                    ". Tu clave anterior sigue en uso.",
            "Key saved, but could not be checked right now: %s",
                    "Clave guardada, pero no se ha podido comprobar ahora: %s",
            "Paste a key first.",
                    "Pega primero una clave.",
            "Not a key HR Buzz recognises (it works with OpenAI, Claude, Gemini and "
                    + "DeepSeek keys).",
                    "HR Buzz no reconoce esta clave (funciona con claves de OpenAI, Claude, "
                            + "Gemini y DeepSeek).",
            "Use the key you just copied? It looks like a %s key.",
                    "¿Usar la clave que acabas de copiar? Parece una clave de %s.",
            "Not set up yet",
                    "Aún sin configurar",
            "Or use this phone — no key",
                    "O usa este teléfono, sin clave",
            "Gemma 4 runs on the phone itself",
                    "Gemma 4 funciona en el propio teléfono",
            "Use my API key instead",
                    "Usar mejor mi clave API",
            "Use the coach on this phone",
                    "Usar el entrenador de este teléfono",
            "Free, and nothing you tell the coach leaves the phone. It uses Google's "
                    + "Gemma 4 model through Android AICore, which is a developer preview: it "
                    + "needs a Pixel enrolled in the AICore developer preview. It is slower than "
                    + "an online coach (a plan takes about 30 seconds) and only works while HR "
                    + "Buzz is open, so the morning notification asks you to open the app to "
                    + "make your plan.",
                    "Es gratis y nada de lo que le cuentas al entrenador sale del teléfono. "
                            + "Usa el modelo Gemma 4 de Google a través de Android AICore, que es una "
                            + "versión preliminar para desarrolladores: hace falta un Pixel inscrito en "
                            + "el programa AICore developer preview. Es más lento que un entrenador en "
                            + "línea (un plan tarda unos 30 segundos) y solo funciona con HR Buzz "
                            + "abierta, así que la notificación de la mañana te pide abrir la aplicación "
                            + "para hacer el plan.",
            "Stopped. Paste an API key to keep using the coach",
                    "Detenido. Pega una clave API para seguir usando el entrenador",
            "Checking the model on this phone…",
                    "Comprobando el modelo en este teléfono…",
            "Open %s in a browser",
                    "Abre %s en un navegador",
            "Nothing has been sent yet.",
                    "Todavía no se ha enviado nada.",
            "Last message to %s",
                    "Último mensaje a %s",
            "Close",
                    "Cerrar",
            "Send setup to watch",
                    "Enviar la configuración al reloj",
            "Send setup to %s",
                    "Enviar la configuración a %s",
            "No saved key to send yet. Save an API key here first: the on-device coach "
                    + "only runs on the phone",
                    "Aún no hay ninguna clave guardada que enviar. Guarda antes una clave API "
                            + "aquí: el entrenador en el dispositivo solo funciona en el teléfono",
            "Sending…",
                    "Enviando…",
            "Coach set up on %s",
                    "Entrenador configurado en %s",
            "Not sent: %s",
                    "No enviado: %s",
            "Run a 10K",
                    "Correr un 10K",
            "Get fitter",
                    "Ponerme en forma",
            "Lose weight",
                    "Perder peso",
            "Lower resting HR",
                    "Bajar el pulso en reposo",
            "Sleep & digestion",
                    "Sueño y digestión",
            "Just feel better",
                    "Sentirme mejor",
            "Nothing",
                    "Nada",
            "Knees",
                    "Rodillas",
            "Back",
                    "Espalda",
            "New to running",
                    "Empiezo a correr",
            // FitnessTestActivity
            "Fitness test",
                    "Test de forma",
            "Wear the sensor, lie down somewhere quiet and relax. Stay still and "
                    + "breathe normally for 5 minutes; the phone beeps when it is done.\n\nBest "
                    + "done in the morning, rested, before coffee — and in the same conditions "
                    + "each time if you want to compare results.",
                    "Ponte el sensor, túmbate en un sitio tranquilo y relájate. Quédate sin "
                            + "moverte y respira con normalidad durante 5 minutos; el teléfono pita al "
                            + "terminar.\n\nMejor por la mañana, después de descansar y antes del café, y "
                            + "siempre en las mismas condiciones si quieres comparar resultados.",
            "Start test",
                    "Empezar el test",
            "Cancelled",
                    "Test cancelado",
            "Resting HR\nbpm",
                    "Pulso en reposo\nppm",
            "HRV (RMSSD)\nms",
                    "VFC (RMSSD)\nms",
            "Resting HR: your average heart rate while still. Lower usually means "
                    + "fitter or more rested.\nRMSSD: how much the time between beats changes "
                    + "from one beat to the next. Higher usually means more recovered.\nSDNN: the "
                    + "overall spread of those times, slower swings included.\npNN50: how often "
                    + "neighbouring beats differ by more than 50 ms.\nVO2max: a fitness estimate "
                    + "from your max and resting heart rate.",
                    "Pulso en reposo: tu pulso medio sin moverte. Más bajo suele significar "
                            + "mejor forma o más descanso.\nRMSSD: cuánto cambia el tiempo entre latidos "
                            + "de uno al siguiente. Más alto suele significar mejor recuperación.\nSDNN: "
                            + "la dispersión total de esos tiempos, incluidas las variaciones más "
                            + "lentas.\npNN50: con qué frecuencia dos latidos vecinos difieren en más de "
                            + "50\u00a0ms.\nVO2máx: una estimación de la forma física a partir de tu pulso "
                            + "máximo y en reposo.",
            "%s bpm",
                    "%s ppm",
            "No heart rate",
                    "Sin pulso",
            "settling",
                    "estabilizando",
            "measuring",
                    "midiendo",
            "Start again",
                    "Empezar de nuevo",
            "No test yet. These fill in as the test runs, from 2:00 in.",
                    "Todavía no hay ningún test. Estos números se rellenan durante el test, a "
                            + "partir de 2:00.",
            "Your last test, %s.",
                    "Tu último test: %s",
            "Settling: measuring starts in %d:%02d",
                    "Estabilizando: la medición empieza en %d:%02d",
            "So far, from %s clean beats. Stay still.",
                    "Por ahora, con %s latidos válidos. No te muevas.",
            "Connect the sensor first (Connect on the home screen)",
                    "Conecta primero el sensor (Conectar, en la pantalla de inicio)",
            "PREVIOUS TESTS",
                    "TESTS ANTERIORES",
            "   rest ",
                    "   reposo ",
            "   HRV ",
                    "   VFC ",
            "   VO2max ",
                    "   VO2máx ",
            // FitnessTestSession
            "Not enough heart rate data — check the sensor and try again.",
                    "No hay suficientes datos de pulso: revisa el sensor e inténtalo de nuevo.",
            "This test, from %s clean beats.",
                    "Este test, con %s latidos válidos.",
            "No HRV: this sensor sends no beat-to-beat intervals. Chest straps do; "
                    + "most watches do not. Resting heart rate and VO2max below are still worked "
                    + "out.\n\n",
                    "Sin VFC: este sensor no envía los intervalos entre latidos. Las bandas de "
                            + "pecho sí; la mayoría de los relojes, no. El pulso en reposo y el VO2máx "
                            + "de abajo sí se calculan.\n\n",
            "No HRV this time: the sensor sent too few clean beat-to-beat intervals (",
                    "Esta vez no hay VFC: el sensor ha enviado muy pocos intervalos válidos "
                            + "entre latidos (",
            " of 60 needed). Wet the electrodes and stay still.\n\n",
                    " de los 60 necesarios). Moja los electrodos y no te muevas.\n\n",
            "VO2max here is 15.3 × HRmax (",
                    "Aquí, VO2máx = 15,3 × pulso máx. (",
            ") ÷ resting HR, so it is only as good as your max heart rate.",
                    ") ÷ pulso en reposo, así que solo es tan bueno como tu pulso máximo.",
            "\n\nYour profile's resting heart rate is now ",
                    "\n\nEl pulso en reposo de tu perfil es ahora ",
            " (the middle of your last three tests).",
                    " (el valor central de tus tres últimos tests).",
            "\n\nYour profile keeps the resting heart rate you entered; switch it to "
                    + "\"From fitness tests\" in Settings to follow these results.",
                    "\n\nTu perfil mantiene el pulso en reposo que introdujiste; cámbialo a "
                            + "«Tests de forma» en Ajustes para seguir estos resultados.",
            "\n\nToday's plan is now easier: ",
                    "\n\nEl plan de hoy es ahora más suave: ",
            // Gait
            " km",
                    " km",
            "unknown",
                    "desconocido",
            "still",
                    "sin moverte",
            "walking",
                    "caminando",
            "jogging",
                    "trotando",
            "running",
                    "corriendo",
            "cycling",
                    "en bici",
            "in a vehicle",
                    "en vehículo",
            // HealthPrivacyActivity
            "Health Connect in HR Buzz",
                    "Health Connect en HR Buzz",
            "HR Buzz reads your steps and workouts from the last 7 days to count your "
                    + "move minutes: the minutes of the day you spent walking briskly or working "
                    + "out. Nothing is written to Health Connect.",
                    "HR Buzz lee tus pasos y entrenamientos de los últimos 7 días para contar "
                            + "tus minutos en movimiento: los minutos del día que has pasado caminando a "
                            + "buen paso o haciendo ejercicio. No se escribe nada en Health Connect.",
            "The count is kept on the phone. If you use the coach, the daily totals "
                    + "(minutes only, never the steps, times or workouts themselves) are sent to "
                    + "the AI service you chose for the coach with the rest of your training "
                    + "summary, so the coach knows how active you are between sessions.",
                    "El recuento se guarda en el teléfono. Si usas el entrenador, los totales "
                            + "diarios (solo los minutos, nunca los pasos, las horas ni los "
                            + "entrenamientos) se envían al servicio de IA que hayas elegido junto con "
                            + "el resto de tu resumen de entrenamiento, para que el entrenador sepa "
                            + "cuánto te mueves entre sesiones.",
            "Turn it off in HR Buzz's Settings, or remove the permissions in Health "
                    + "Connect, and HR Buzz stops reading and forgets the last count.",
                    "Desactívalo en los Ajustes de HR Buzz, o quita los permisos en Health "
                            + "Connect, y HR Buzz dejará de leer y olvidará el último recuento.",
            // HowWasIt
            "After a session",
                    "Después de una sesión",
            "One question after a session, for the coach",
                    "Una pregunta después de la sesión, para el entrenador",
            "How was it?",
                    "¿Qué tal ha ido?",
            "%s, %s. In the main part, could you talk?",
                    "%s, %s. En la parte principal, ¿podías hablar?",
            "Full sentences",
                    "Frases enteras",
            "Short phrases",
                    "Frases cortas",
            "A few words",
                    "Pocas palabras",
            // HrManager
            "Not connected",
                    "Sin conexión",
            "No heart rate data — check the sensor",
                    "No llegan datos de pulso: revisa el sensor",
            "Bluetooth is off",
                    "El Bluetooth está desactivado",
            "Bluetooth permission missing",
                    "Falta el permiso de Bluetooth",
            "Bluetooth LE unavailable",
                    "Bluetooth LE no disponible",
            "a heart rate sensor",
                    "un sensor de pulso",
            "Signal lost — searching…",
                    "Señal perdida, buscando…",
            "Searching for %s…",
                    "Buscando %s…",
            "Connecting to %s…",
                    "Conectando con %s…",
            "Scan failed",
                    "La búsqueda ha fallado",
            "Connected — waiting for heart rate…",
                    "Conectado, esperando el pulso…",
            "Could not start heart rate notifications",
                    "No se ha podido recibir el pulso",
            "Connected, starting heart rate…",
                    "Conectado, iniciando la medición…",
            "Signal lost — reconnecting…",
                    "Señal perdida, reconectando…",
            "No heart rate service on this device",
                    "Este dispositivo no ofrece el pulso",
            "Live",
                    "En directo",
            "heart rate sensor",
                    "sensor de pulso",
            // Import
            "Not a readable TCX file",
                    "El archivo TCX no se puede leer",
            "No track in this file",
                    "Este archivo no contiene ninguna sesión",
            // LiveService
            "Heart rate",
                    "Pulso",
            " · paused",
                    " · en pausa",
            " left",
                    " restantes",
            " bpm",
                    " ppm",
            " — over ",
                    " — por encima de ",
            " — under ",
                    " — por debajo de ",
            " /km",
                    " /km",
            "Resume",
                    "Reanudar",
            "Pause",
                    "Pausa",
            "Finish & save",
                    "Terminar y guardar",
            "Waiting for heart rate",
                    "Esperando el pulso",
            "%s bpm — over %s",
                    "%s ppm — por encima de %s",
            "Ease off",
                    "Baja el ritmo",
            "Stop",
                    "Detener",
            "Alert above %s bpm",
                    "Aviso por encima de %s ppm",
            "Alert off",
                    "Aviso desactivado",
            // Llm
            "The coach sent an empty answer",
                    "El entrenador ha enviado una respuesta vacía",
            "The coach's answer could not be read",
                    "No se ha podido leer la respuesta del entrenador",
            "Couldn't reach %s — check your connection",
                    "No se ha podido conectar con %s: revisa tu conexión",
            "Unexpected answer from %s",
                    "Respuesta inesperada de %s",
            "Couldn't tell which service this key is for. HR Buzz understands OpenAI "
                    + "(ChatGPT), Claude, Gemini and DeepSeek API keys",
                    "No se ha podido saber de qué servicio es esta clave. HR Buzz reconoce "
                            + "claves API de OpenAI (ChatGPT), Claude, Gemini y DeepSeek",
            "None of the services it could belong to accepted this key (%s)",
                    "Ninguno de los servicios posibles ha aceptado esta clave (%s)",
            // MainActivity
            "No file picker on this phone",
                    "Este teléfono no tiene selector de archivos",
            "Importing…",
                    "Importando…",
            ": already in HR Buzz\n",
                    ": ya está en HR Buzz\n",
            ", avg HR ",
                    ", pulso medio ",
            " pause",
                    " pausa",
            " pauses",
                    " pausas",
            "Skipped a file: ",
                    "Archivo omitido: ",
            "couldn't read it",
                    "no se ha podido leer",
            "Nothing imported",
                    "No se ha importado nada",
            "Imported %s%s",
                    "Importación: %s%s",
            " session",
                    " sesión",
            " sessions",
                    " sesiones",
            "MOVE MINUTES",
                    "MINUTOS EN MOVIMIENTO",
            "Reading Health Connect…",
                    "Leyendo Health Connect…",
            "%s min today",
                    "%s min hoy",
            "%s min in the last 7 days (goal %s)",
                    "%s\u00a0min en los últimos 7 días (objetivo %s)",
            "Lately: %s",
                    "Últimamente: %s",
            "LAST 7 DAYS",
                    "ÚLTIMOS 7 DÍAS",
            "%s km recorded",
                    "%s km registrados",
            " session, ",
                    " sesión, ",
            " sessions, ",
                    " sesiones, ",
            "Moving %s min in all, well past the %s min guide",
                    "%s\u00a0min en movimiento en total, muy por encima de los %s\u00a0min recomendados",
            "No plan for today yet",
                    "Todavía no hay plan para hoy",
            "COACH",
                    "ENTRENADOR",
            "A coach that plans each day around your goal, sets your heart rate alerts "
                    + "for you and talks you through the session. Uses the AI service you choose "
                    + "(OpenAI, Claude, Gemini or DeepSeek) with your own API key; off until you "
                    + "set it up.",
                    "Un entrenador que planifica cada día según tu objetivo, ajusta tus avisos "
                            + "de pulso y te guía con la voz durante la sesión. Usa el servicio de IA "
                            + "que elijas (OpenAI, Claude, Gemini o DeepSeek) con tu propia clave API; "
                            + "está desactivado hasta que lo configures.",
            "Set up the coach",
                    "Configurar el entrenador",
            "TODAY'S PLAN",
                    "PLAN DE HOY",
            "COACH · TODAY",
                    "ENTRENADOR · HOY",
            "Open coach",
                    "Abrir entrenador",
            "Planning your day…",
                    "Planificando tu día…",
            "No plan for today yet.",
                    "Todavía no hay plan para hoy.",
            "API key",
                    "clave API",
            "Open coach settings",
                    "Abrir los ajustes del entrenador",
            "Try again",
                    "Reintentar",
            "Done for today ✓",
                    "Hecho por hoy ✓",
            "%s is in the bag. The next plan arrives tomorrow morning.",
                    "%s: conseguido. El próximo plan llega mañana por la mañana.",
            "%s, %s min",
                    "%s, %s min",
            "Read the full note",
                    "Leer la nota completa",
            "Alerts set for you: beep above %s%s%s",
                    "Avisos ajustados para ti: pitido por encima de %s%s%s",
            ", below %s",
                    ", por debajo de %s",
            ". Your alarm switch is off; alerts turn on for this session only",
                    ". Tu alarma está desactivada; los avisos se activan solo para esta sesión",
            "Not started yet. Tap Start below to follow it: alerts and spoken steps "
                    + "only run in a planned session.",
                    "Sin empezar. Toca Empezar abajo para seguirla: los avisos y los pasos por "
                            + "voz solo funcionan en una sesión planificada.",
            "Session in progress — open",
                    "Sesión en curso: abrir",
            "Start this run",
                    "Empezar a correr",
            "Updating today's plan…",
                    "Actualizando el plan de hoy…",
            "Not today",
                    "Descansar",
            "Shorter",
                    "Más corta",
            "It's already as short as it gets",
                    "Ya es lo más corta posible",
            "Harder",
                    "Más dura",
            "Slept",
                    "Sueño",
            "Digestion",
                    "Digestión",
            "Take the 5-minute resting test, so today matches how you recovered",
                    "Haz el test en reposo de 5 minutos, para que el día se ajuste a cómo te "
                            + "has recuperado",
            "Finish the session first",
                    "Termina primero la sesión",
            "Connect",
                    "Conectar",
            "Disconnect",
                    "Desconectar",
            "No Bluetooth on this device",
                    "Este dispositivo no tiene Bluetooth",
            "Turn Bluetooth on first",
                    "Activa primero el Bluetooth",
            "Bluetooth permission denied",
                    "Permiso de Bluetooth denegado",
            "No location permission: recording heart rate only, without distance or "
                    + "route",
                    "Sin permiso de ubicación: solo se registra el pulso, sin distancia ni "
                            + "recorrido",
            "A session on %s held %s bpm for 10 seconds, above the %s your zones and "
                    + "alerts use now. Use %s as your max heart rate?",
                    "En una sesión (%s) mantuviste %s ppm durante 10 segundos, por encima de "
                            + "las %s que usan ahora tus zonas y avisos. ¿Usar %s como tu pulso máximo?",
            "\n\nThat is well above the usual for your age (%s). A dry strap, a "
                    + "synthetic shirt or static can make a strap read high: only use it if you "
                    + "really went all out.",
                    "\n\nEso está muy por encima de lo habitual para tu edad (%s). Una banda "
                            + "seca, una camiseta sintética o la electricidad estática pueden dar "
                            + "lecturas demasiado altas: úsalo solo si de verdad ibas al máximo.",
            "New max heart rate?",
                    "¿Nuevo pulso máximo?",
            "Use %s",
                    "Usar %s",
            "Not a real max",
                    "No es un máximo real",
            "Coached%s",
                    "Con entrenador%s",
            " · %s%% in target",
                    " · %s\u00a0%% en el objetivo",
            " km  ",
                    " km  ",
            "%s km · ",
                    "%s km · ",
            "%s in progress — open",
                    "%s en curso: abrir",
            "Battery ",
                    "Batería ",
            "Over %s — ease off",
                    "Por encima de %s: baja el ritmo",
            "Easing — below %s to clear",
                    "Bajando: por debajo de %s se apaga el aviso",
            "Under %s — pick it up",
                    "Por debajo de %s: aprieta un poco",
            "Zone %s · %s%%",
                    "Zona %s · %s\u00a0%%",
            "%s%% of max",
                    "%s\u00a0%% del máximo",
            "Well",
                    "Bien",
            "OK",
                    "Normal",
            "Badly",
                    "Mal",
            "Fine",
                    "Bien",
            "Off|digestion",
                    "Regular",
            // Move
            "Off: HR Buzz has no access in Health Connect",
                    "Desactivado: HR Buzz no tiene acceso en Health Connect",
            "Off: nothing is read, and no copy is kept",
                    "Desactivado: no se lee nada ni se guarda ninguna copia",
            "On, but Health Connect couldn't be read",
                    "Activado, pero no se ha podido leer Health Connect",
            "On: reading Health Connect…",
                    "Activado: leyendo Health Connect…",
            "On, but Health Connect couldn't be read. Last updated %s",
                    "Activado, pero no se ha podido leer Health Connect. Última actualización: "
                            + "%s",
            "On: %supdated %s",
                    "Activado: %sactualizado: %s",
            "%s min today, ",
                    "%s min hoy, ",
            // level
            "sedentary",
                    "sedentario",
            "lightly active",
                    "algo activo",
            "active",
                    "activo",
            // OnDevice
            "The on-device coach only works while HR Buzz is open on screen — open the "
                    + "app and try again",
                    "El entrenador en el dispositivo solo funciona con HR Buzz abierta en "
                            + "pantalla: abre la aplicación e inténtalo de nuevo",
            "Your phone's AI is busy with another app — try again in a minute",
                    "La IA de tu teléfono está ocupada con otra aplicación: inténtalo de nuevo "
                            + "en un minuto",
            "Your phone has limited HR Buzz's on-device AI to save battery — try again "
                    + "later",
                    "Tu teléfono ha limitado la IA de HR Buzz para ahorrar batería: inténtalo "
                            + "más tarde",
            "Update Android AICore in Google Play to use the on-device coach",
                    "Actualiza Android AICore en Google Play para usar el entrenador en el "
                            + "dispositivo",
            "There isn't enough free storage for the on-device model",
                    "No hay suficiente espacio libre para el modelo en el dispositivo",
            "Your history is too long for the on-device coach to read",
                    "Tu historial es demasiado largo para el entrenador en el dispositivo",
            "The on-device model isn't available on this phone right now",
                    "El modelo en el dispositivo no está disponible ahora mismo en este "
                            + "teléfono",
            "The on-device coach failed%s",
                    "El entrenador en el dispositivo ha fallado%s",
            " (code %s)",
                    " (código %s)",
            "%s is ready on this phone",
                    "%s está listo en este teléfono",
            "%s can be downloaded to this phone",
                    "%s se puede descargar en este teléfono",
            "%s is downloading",
                    "%s se está descargando",
            "%s isn't available on this phone. It needs a Pixel enrolled in the AICore "
                    + "developer preview",
                    "%s no está disponible en este teléfono. Hace falta un Pixel inscrito en "
                            + "el programa AICore developer preview",
            // Prefs
            "Running",
                    "Correr",
            "Walking",
                    "Caminar",
            "Cycling",
                    "Ciclismo",
            "Hiking",
                    "Senderismo",
            "Gym",
                    "Gimnasio",
            "Other",
                    "Otro",
            // ProfileDialog
            "Heart rate zones, calories and the default alert are worked out from "
                    + "these. They stay on the phone.",
                    "Las zonas cardiacas, las calorías y el aviso predeterminado se calculan "
                            + "con estos datos. Se quedan en el teléfono.",
            "Age",
                    "Edad",
            "years",
                    "años",
            "Sex",
                    "Sexo",
            "Male",
                    "Hombre",
            "Female",
                    "Mujer",
            "Weight",
                    "Peso",
            "Limit from a doctor",
                    "Límite indicado por un médico",
            "Optional. If you take beta-blockers or have a heart condition, enter the "
                    + "limit your doctor or cardiac rehab team gave you: age-based estimates can "
                    + "be far too high for you.",
                    "Opcional. Si tomas betabloqueantes o tienes una enfermedad cardiaca, "
                            + "introduce el límite que te dio tu médico o tu equipo de rehabilitación "
                            + "cardiaca: las estimaciones basadas en la edad pueden ser demasiado altas "
                            + "para ti.",
            "About you",
                    "Sobre ti",
            "Save",
                    "Guardar",
            "Enter your age (10–100).",
                    "Introduce tu edad (10–100).",
            "Choose male or female (for calories).",
                    "Elige hombre o mujer (para las calorías).",
            "Weight should be 30–250 kg, or leave it empty.",
                    "El peso debe estar entre 30 y 250\u00a0kg, o déjalo vacío.",
            "A limit should be 60–230 bpm, or leave it empty.",
                    "El límite debe estar entre 60 y 230 ppm, o déjalo vacío.",
            // ProgressActivity
            "Worked out on your phone from your sessions. The coach is given the same "
                    + "figures.",
                    "Calculado en tu teléfono a partir de tus sesiones. El entrenador recibe "
                            + "las mismas cifras.",
            "Nothing recorded in the last %s weeks yet.",
                    "No hay nada registrado en las últimas %s semanas.",
            "Each week",
                    "Semana a semana",
            "%s–%s weeks ago",
                    "Hace %s–%s semanas",
            "No sessions",
                    "Sin sesiones",
            "%s km · %s · %s%s",
                    "%s km · %s · %s%s",
            "Load %s%s",
                    "Carga %s%s",
            " · %s%% of heart rate time in zones 1–2",
                    " · %s\u00a0%% del tiempo en zonas 1–2",
            "Load is the Edwards figure on each summary (minutes in each zone × zone "
                    + "number), added up. A week's \"easy\" share is where the 80/20 rule is "
                    + "checked.",
                    "La carga es el valor de Edwards que aparece en cada resumen (minutos en "
                            + "cada zona × número de zona), sumado. La parte «suave» de la semana sirve "
                            + "para comprobar la regla del 80/20.",
            "Pace and heart rate",
                    "Ritmo y pulso",
            "Run   %s",
                    "Correr  %s",
            "Walk  %s",
                    "Caminar  %s",
            "Medians over each week's km splits. Fitter shows as more metres per "
                    + "heartbeat, or a faster pace at the same heart rate. Compare weeks of the "
                    + "same sport; one or two weeks are not a trend.",
                    "Medianas de los parciales por km de cada semana. Una mejor forma se nota "
                            + "en más metros por latido o en un ritmo más rápido con el mismo pulso. "
                            + "Compara semanas del mismo deporte; una o dos semanas no son una tendencia.",
            "Steadiness within a session",
                    "Regularidad durante la sesión",
            "%.1f%%  %s",
                    "%.1f\u00a0%%  %s",
            "steady",
                    "estable",
            "some drift",
                    "algo de deriva",
            "drifted",
                    "deriva clara",
            "Under 5%: heart rate held steady against pace. Over 10%: it crept up "
                    + "(tired, hot, or faster than your base for now).",
                    "Menos del 5\u00a0%: el pulso se mantuvo estable respecto al ritmo. Más del "
                            + "10\u00a0%: fue subiendo (cansancio, calor o un ritmo demasiado rápido para tu "
                            + "base actual).",
            "Resting tests",
                    "Tests en reposo",
            "%s   resting %s%s%s",
                    "%s   reposo %s%s%s",
            "   VO2max %s",
                    "   VO2máx %s",
            "The coach's read",
                    "La lectura del entrenador",
            "Reading your numbers…",
                    "Leyendo tus números…",
            "Ask the coach what this says",
                    "Preguntar al entrenador qué significa",
            "Ask again",
                    "Preguntar otra vez",
            " at ",
                    " a ",
            " · %.2f m per beat",
                    " ·\u00a0%.2f m/latido",
            "This week",
                    "Esta semana",
            "Last week",
                    "La semana pasada",
            "%s weeks ago",
                    "Hace %s semanas",
            // Provider
            "declined this request",
                    "ha rechazado esta petición",
            "blocked this request",
                    "ha bloqueado esta petición",
            "blocked this answer",
                    "ha bloqueado esta respuesta",
            "%s rejected the API key — check it in Coach settings",
                    "%s ha rechazado la clave API: revísala en los ajustes del entrenador",
            "Your %s account is out of credit or over its quota",
                    "Tu cuenta de %s no tiene crédito o ha superado su cuota",
            "%s does not offer the chosen model to this key",
                    "%s no ofrece el modelo elegido con esta clave",
            "%s is busy or rate-limiting — try again in a minute",
                    "%s está saturado o limita las peticiones: inténtalo de nuevo en un minuto",
            "%s refused the request%s",
                    "%s ha rechazado la petición%s",
            "%s is having trouble — try again later",
                    "%s tiene problemas: inténtalo más tarde",
            "%s error %s",
                    "%s: error %s",
            // Recorder
            "GPS unavailable",
                    "GPS no disponible",
            "Waiting for GPS…",
                    "Buscando GPS…",
            "Paused.",
                    "En pausa.",
            "Jogging.",
                    "Trotando.",
            "Back to walking.",
                    "De vuelta a caminar.",
            "Walk break.",
                    "Pausa caminando.",
            "Back to it.",
                    "Seguimos corriendo.",
            "Resumed.",
                    "Sesión reanudada.",
            "Session saved. %s",
                    "Sesión guardada. %s",
            "Heart rate ",
                    "Pulso ",
            "Average heart rate ",
                    "Pulso medio ",
            "Pace ",
                    "Ritmo ",
            "Average pace ",
                    "Ritmo medio ",
            "Looks like %s. Switched to %s.",
                    "Actividad detectada: %s. Deporte cambiado a: %s.",
            "Back to %s.",
                    "De vuelta al deporte anterior: %s.",
            "Workout complete. Keep going if you like, or finish when you're ready.",
                    "Entrenamiento completado. Sigue si te apetece o termina cuando quieras.",
            "zone %s",
                    "zona %s",
            "zones %s to %s",
                    "zonas %s a %s",
            "Step %s of %s. %s, %s, %s%s%s",
                    "Paso %s de %s. %s, %s, %s%s%s",
            " minute. ",
                    " minuto. ",
            " minutes. ",
                    " minutos. ",
            "Heart rate %s. Too high, ease off.",
                    "Pulso %s. Demasiado alto, baja el ritmo.",
            "Heart rate %s. Too low, pick it up.",
                    "Pulso %s. Demasiado bajo, aprieta un poco.",
            "Heart rate signal lost. Check the sensor.",
                    "Señal de pulso perdida. Revisa el sensor.",
            // ReportUi
            "Report this answer",
                    "Denunciar esta respuesta",
            "Report saved",
                    "Denuncia guardada",
            "It is kept on this phone (Coach settings, Reported answers). Email it to "
                    + "the HR Buzz team as well? Your email app opens with the report written "
                    + "out for you to read; nothing is sent until you press Send there.",
                    "Se guarda en este teléfono (ajustes del entrenador, Respuestas "
                            + "denunciadas). ¿Enviarla también por correo al equipo de HR Buzz? Se "
                            + "abrirá tu aplicación de correo con la denuncia ya escrita para que la "
                            + "leas; no se envía nada hasta que pulses Enviar allí.",
            "Email it",
                    "Enviar por correo",
            "Not now",
                    "Ahora no",
            "No email app found. The report stays saved on this phone.",
                    "No se ha encontrado ninguna aplicación de correo. La denuncia queda "
                            + "guardada en este teléfono.",
            "No answers reported yet",
                    "Aún no has denunciado ninguna respuesta",
            "Reported answers",
                    "Respuestas denunciadas",
            "%s%s saved on this phone. They stay here until you email or delete them, "
                    + "and are also removed by \"Delete everything the coach remembers\".",
                    "%s%s en este teléfono. Se quedan aquí hasta que las envíes por correo o "
                            + "las borres, y también se eliminan con «Borrar todo lo que el entrenador "
                            + "recuerda».",
            " report is",
                    " denuncia guardada",
            " reports are",
                    " denuncias guardadas",
            "Email them",
                    "Enviar",
            "Delete them",
                    "Borrar",
            // Reports
            "These are reports about answers an AI service wrote inside the HR Buzz "
                    + "app. ",
                    "Estas son denuncias sobre respuestas que escribió un servicio de IA "
                            + "dentro de la aplicación HR Buzz. ",
            "They were saved on my phone, and I am sending them myself.\n\n",
                    "Se guardaron en mi teléfono y las envío yo.\n\n",
            "Please read what is below before you send it: it can include details of ",
                    "Lee lo que sigue antes de enviarlo: puede incluir detalles de ",
            "my training or health. Delete anything you do not want to share.\n",
                    "mi entrenamiento o mi salud. Borra lo que no quieras compartir.\n",
            "Wrong or unsafe advice",
                    "Consejo erróneo o peligroso",
            "Offensive or inappropriate",
                    "Ofensivo o inapropiado",
            "Made up, or not about training",
                    "Inventado o no trata del entrenamiento",
            "Something else",
                    "Otra cosa",
            // SettingsActivity
            "You",
                    "Tú",
            "Used for heart rate zones and calories. Nothing leaves the phone.",
                    "Se usa para las zonas cardiacas y las calorías. Nada sale del teléfono.",
            "Max heart rate",
                    "Pulso máximo",
            "Auto",
                    "Auto",
            "My own",
                    "Mi valor",
            "Your max",
                    "Tu máximo",
            "Resting heart rate",
                    "Pulso en reposo",
            "From fitness tests",
                    "Tests de forma",
            "Your resting",
                    "Tu pulso en reposo",
            "Heart rate zones",
                    "Zonas cardiacas",
            "Voice guidance",
                    "Guía por voz",
            "Speaks time, distance, pace and heart rate zone during a session, and "
                    + "says when you go over or under your alert limits. Music ducks while it "
                    + "talks.",
                    "Dice el tiempo, la distancia, el ritmo y la zona cardiaca durante la "
                            + "sesión, y te avisa cuando superas o no alcanzas tus límites. La música "
                            + "baja mientras habla.",
            "Workout steps and announcements",
                    "Pasos y anuncios de la sesión",
            "Buzz only says nothing aloud, so music and audiobooks are never "
                    + "interrupted: a workout step is one long buzz and then one short buzz for "
                    + "each step number, three long ones at the end, and two short ones for an "
                    + "announcement. Alerts always buzz.",
                    "«Solo vibración» no dice nada en voz alta, así que la música y los "
                            + "audiolibros nunca se interrumpen: un paso es una vibración larga y luego "
                            + "una corta por cada número de paso; tres largas al final, y dos cortas "
                            + "para un anuncio. Los avisos vibran siempre.",
            "Activity",
                    "Actividad",
            "Health Connect",
                    "Health Connect",
            "Reads steps and workouts from Health Connect (where Google Fit, Fitbit, "
                    + "Pixel Watch and most fitness apps save them) and counts the minutes you "
                    + "were moving, shown on the home screen. If you allow them, it also reads "
                    + "sleep, distance, resting heart rate and HRV from your watch. The coach is "
                    + "told the daily totals, so it knows how active and rested you are between "
                    + "sessions. Read-only; nothing is written back.",
                    "Lee los pasos y los entrenamientos de Health Connect (donde los guardan "
                            + "Google Fit, Fitbit, Pixel Watch y la mayoría de las aplicaciones de "
                            + "deporte) y cuenta los minutos que has estado en movimiento, que se "
                            + "muestran en la pantalla de inicio. Si lo permites, también lee el sueño, "
                            + "la distancia, el pulso en reposo y la VFC de tu reloj. El entrenador "
                            + "recibe los totales diarios, así sabe cuánto te mueves y descansas entre "
                            + "sesiones. Solo lectura; no se escribe nada.",
            "Allow sleep, distance and heart data",
                    "Permitir sueño, distancia y datos cardiacos",
            "Manage access",
                    "Gestionar el acceso",
            "Training screen",
                    "Pantalla de entrenamiento",
            "Keep screen on",
                    "Mantener la pantalla encendida",
            "Hold to pause or finish",
                    "Mantener pulsado para pausar o terminar",
            "Pause when standing still",
                    "Pausa automática al pararte",
            "With GPS, a stop of about 8 seconds (a crossing) pauses the session, and "
                    + "moving again resumes it, so time and pace are not dragged down. A pause "
                    + "you made yourself stays until you resume.",
                    "Con GPS, una parada de unos 8 segundos (un paso de peatones, por ejemplo) "
                            + "pausa la sesión, y al moverte de nuevo se reanuda, para que no empeoren "
                            + "el tiempo ni el ritmo. Una pausa que hagas tú dura hasta que la reanudes.",
            "Detect walking, jogging, running and cycling",
                    "Detectar caminar, trotar, correr e ir en bici",
            "From steps, speed and heart rate. In the first minutes it switches the "
                    + "sport if you are clearly doing another one (with an Undo), and it marks "
                    + "walk breaks in a run and jogging in a walk by itself. Your own presses of "
                    + "the button still count. Never in a coached session's sport, never for Gym "
                    + "or Other.",
                    "A partir de los pasos, la velocidad y el pulso. En los primeros minutos "
                            + "cambia el deporte si está claro que haces otro (con un botón Deshacer), y "
                            + "marca por sí sola las pausas caminando en una carrera y el trote en una "
                            + "caminata. Lo que marques tú con el botón sigue contando. Nunca en el "
                            + "deporte de una sesión con entrenador, nunca en Gimnasio u Otro.",
            "Running starts at this pace per km; slower is jogging. Close to it, heart "
                    + "rate in zone 4 or above counts as running.",
                    "Correr empieza en este ritmo por km; más lento es trotar. Cerca de ese "
                            + "límite, un pulso en zona 4 o superior cuenta como correr.",
            "The training screen also shows over the lock screen, so a press of the "
                    + "power button is enough to check it.",
                    "La pantalla de entrenamiento también aparece sobre la pantalla de "
                            + "bloqueo: basta con pulsar el botón de encendido para consultarla.",
            "Alarm",
                    "Alarma",
            "Alerts play on the alarm volume, so they are heard even with media muted.",
                    "Los avisos usan el volumen de las alarmas, así que se oyen aunque el "
                            + "sonido multimedia esté silenciado.",
            "Calm",
                    "Tranquilo",
            "Immediate",
                    "Inmediato",
            "Calm: staying over the limit gets a short buzz after 10 s, the beep after "
                    + "30 s, and then every 10 s; 10 bpm over sounds at once. Immediate: the "
                    + "beep after three readings over, every 5 s.",
                    "Tranquilo: si sigues por encima del límite, una vibración corta a los "
                            + "10\u00a0s, el pitido a los 30\u00a0s y luego cada 10\u00a0s; con 10 ppm de más, suena al "
                            + "momento. Inmediato: el pitido tras tres lecturas por encima, cada 5\u00a0s.",
            "Play test alert",
                    "Probar el aviso",
            "Heart rate sensor",
                    "Sensor de pulso",
            "HR Buzz remembers the first sensor it connects to and ignores others, so "
                    + "it never picks up somebody else's at the gym or a race.",
                    "HR Buzz recuerda el primer sensor al que se conecta e ignora los demás, "
                            + "así que nunca se conecta al de otra persona en el gimnasio o en una "
                            + "carrera.",
            "Forget this sensor",
                    "Olvidar este sensor",
            "Background",
                    "Segundo plano",
            "About",
                    "Acerca de",
            "HR Buzz %s. No account. Sessions stay on the phone until you export them "
                    + "(TCX/GPX from a session's summary). The internet is used only by the "
                    + "coach, when you turn it on: it sends a summary of your training to the AI "
                    + "service whose key you gave it.",
                    "HR Buzz %s. Sin cuenta. Las sesiones se quedan en el teléfono hasta que "
                            + "las exportes (TCX/GPX desde el resumen de una sesión). Internet solo lo "
                            + "usa el entrenador, si lo activas: envía un resumen de tu entrenamiento al "
                            + "servicio de IA cuya clave le has dado.",
            "Battery use: unrestricted ✓",
                    "Uso de batería: sin restricciones ✓",
            "Allow unrestricted battery use",
                    "Permitir el uso de batería sin restricciones",
            "Needs Android 14 or newer",
                    "Necesita Android 14 o posterior",
            "Open Health Connect in Android's settings to change HR Buzz's access",
                    "Abre Health Connect en los ajustes de Android para cambiar el acceso de "
                            + "HR Buzz",
            "Health Connect needs Android 14 or newer",
                    "Health Connect necesita Android 14 o posterior",
            "Your own number, e.g. from a lab test or an all-out uphill effort.%s%s",
                    "Tu propio valor, p. ej., de una prueba de laboratorio o de un esfuerzo "
                            + "máximo cuesta arriba.%s%s",
            " Highest held for 10 s in a session: %s (%s).",
                    " Valor más alto mantenido 10\u00a0s en una sesión: %s (%s).",
            " Until you enter one: 220 − age = %s.",
                    " Mientras no introduzcas uno: 220 − edad = %s.",
            "The highest you've held for 10 seconds: %s. If a session goes higher, "
                    + "you'll be asked before it's used.",
                    "Lo más alto que has mantenido durante 10 segundos: %s. Si una sesión "
                            + "llega más arriba, se te preguntará antes de usarlo.",
            "220 − age = %s, Polar's estimate, until a session goes higher (held for "
                    + "10 seconds) and you agree to use it.%s",
                    "220 − edad = %s, la estimación de Polar, hasta que una sesión llegue más "
                            + "arriba (mantenido 10 segundos) y aceptes usarlo.%s",
            " Your highest so far: %s (%s).",
                    " Tu máximo hasta ahora: %s (%s).",
            "Your own number. Fitness tests are still saved, but don't change it.",
                    "Tu propio valor. Los tests de forma se siguen guardando, pero no lo "
                            + "cambian.",
            "The middle of your last three fitness tests, so one restless morning "
                    + "doesn't move it. Latest: %s on %s.",
                    "El valor central de tus tres últimos tests de forma, para que una mala "
                            + "mañana no lo mueva. El último: %s ppm (%s).",
            "No fitness test in the last 90 days. Do one in the morning from the home "
                    + "screen and it fills in here.",
                    "No hay ningún test de forma en los últimos 90 días. Haz uno por la mañana "
                            + "desde la pantalla de inicio y el valor aparecerá aquí.",
            "Talk test: %s. After three sessions in which you could talk in full "
                    + "sentences, this shows what that says about your zones.",
                    "Prueba del habla: %s. Después de tres sesiones en las que podías hablar "
                            + "con frases enteras, aquí verás qué dice eso de tus zonas.",
            "not answered yet",
                    "aún sin responder",
            "answered on %s%s",
                    "respondida en %s%s",
            "Talk test: you could talk in full sentences at an average of up to %s bpm "
                    + "(%s sessions). ",
                    "Prueba del habla: podías hablar con frases enteras con un pulso medio de "
                            + "hasta %s ppm (%s sesiones). ",
            "That is above your zone 2, so easy coached steps beep above %s instead of "
                    + "%s. Your zones stay as they are.",
                    "Eso está por encima de tu zona 2, así que los pasos suaves del entrenador "
                            + "pitan por encima de %s en lugar de %s. Tus zonas no cambian.",
            "That fits your zones.",
                    "Eso encaja con tus zonas.",
            " (entered)",
                    " (introducido)",
            " (from your sessions)",
                    " (de tus sesiones)",
            " (estimated from age)",
                    " (estimado por la edad)",
            "\nHRmax ",
                    "\nPulso máx. ",
            "Remembered: %s",
                    "Recordado: %s",
            "None remembered yet — the next sensor found will be used",
                    "Aún no hay ninguno guardado: se usará el próximo sensor que se encuentre",
            "Each km",
                    "1 km",
            "1 min",
                    "1 min",
            "5 min",
                    "5 min",
            "10 min",
                    "10 min",
            "Voice + buzz",
                    "Voz + vibración",
            "Voice",
                    "Voz",
            "Buzz only",
                    "Solo vibración",
            // SummaryActivity
            "Session not found",
                    "Sesión no encontrada",
            "Imported from a TCX file",
                    "Importada de un archivo TCX",
            "Coached: %s%s",
                    "Con entrenador: %s%s",
            "Duration",
                    "Duración",
            "Distance km",
                    "Distancia km",
            "Avg pace /km",
                    "Ritmo medio /km",
            "Best pace /km",
                    "Mejor ritmo /km",
            "Avg HR",
                    "Pulso medio",
            "Max HR",
                    "Pulso máx.",
            "Calories kcal",
                    "Calorías kcal",
            "Training load",
                    "Carga",
            "% of HRmax avg",
                    "% del máx. (media)",
            " jogging stretch",
                    " tramo trotando",
            " jogging stretches",
                    " tramos trotando",
            " walk break",
                    " pausa caminando",
            " walk breaks",
                    " pausas caminando",
            "%s · %s · %s km, included above",
                    "%s · %s · %s km, incluidos arriba",
            "Load %s · %s",
                    "Carga %s · %s",
            "%s%% of your usual session",
                    "%s\u00a0%% de tu sesión habitual",
            "Load adds up the minutes in each zone times the zone number.",
                    "La carga suma los minutos en cada zona multiplicados por el número de la "
                            + "zona.",
            "Heart rate zones (HRmax %s)",
                    "Zonas cardiacas (pulso máx. %s)",
            "Pace",
                    "Ritmo",
            "Route (coloured by zone)",
                    "Recorrido (color según la zona)",
            "Splits",
                    "Parciales",
            "km %s",
                    "km %s",
            "%s /km",
                    "%s /km",
            "Notes",
                    "Notas",
            "Training notes",
                    "Notas del entrenamiento",
            "Export",
                    "Exportar",
            "TCX keeps heart rate, distance and route: import it into Strava, Garmin "
                    + "Connect, TrainingPeaks, Runalyze… GPX is the route with heart rate, for "
                    + "maps.",
                    "El TCX conserva el pulso, la distancia y el recorrido: impórtalo en "
                            + "Strava, Garmin Connect, TrainingPeaks, Runalyze… El GPX es el recorrido "
                            + "con el pulso, para mapas.",
            "Share TCX",
                    "Compartir TCX",
            "Share GPX",
                    "Compartir GPX",
            "Delete session",
                    "Borrar la sesión",
            "Delete this session? This cannot be undone.",
                    "¿Borrar esta sesión? No se puede deshacer.",
            "%s%s · %s · %s km, included above",
                    "%s%s · %s · %s km, incluidos arriba",
            " ride",
                    " tramo en bici",
            " rides",
                    " tramos en bici",
            " min",
                    " min",
            "Plan vs actual",
                    "Previsto y realizado",
            "zones %s–%s",
                    "zonas %s–%s",
            "not reached",
                    "sin llegar",
            "%s of %s",
                    "%s de %s",
            "%s · no heart rate in this step",
                    "%s · sin pulso en este paso",
            "% below · ",
                    "\u00a0% por debajo · ",
            "% in target",
                    "\u00a0% en el objetivo",
            "% above",
                    "\u00a0% por encima",
            "Average %s bpm · %s, target %s–%s",
                    "Media %s ppm · %s, objetivo %s–%s",
            "HOW WAS IT?",
                    "¿QUÉ TAL HA IDO?",
            "In the main part, could you talk?",
                    "En la parte principal, ¿podías hablar?",
            "The coach checks your zones against this: if \"easy\" runs keep coming out "
                    + "as hard by heart rate, your max heart rate may be off.",
                    "El entrenador contrasta tus zonas con esto: si las sesiones «suaves» "
                            + "salen una y otra vez como duras según el pulso, puede que tu pulso máximo "
                            + "esté mal.",
            "How did it feel?",
                    "¿Qué tal te has sentido?",
            "Next: %s",
                    "Siguiente: %s",
            "\nNext: ",
                    "\nSiguiente: ",
            "Debrief of a %s session",
                    "Análisis de una sesión: %s",
            "Updating with your answer…",
                    "Actualizando con tu respuesta…",
            "Reading your session…",
                    "Leyendo tu sesión…",
            "The coach will debrief in a moment. Answer \"could you talk?\" and it will "
                    + "use it.",
                    "El entrenador hará el análisis en un momento. Responde a «¿podías "
                            + "hablar?» y lo tendrá en cuenta.",
            "Debrief now",
                    "Analizar ahora",
            "Ask the coach about this session",
                    "Preguntar al entrenador por esta sesión",
            "Could you talk during these?",
                    "¿Podías hablar durante estas sesiones?",
            "%s, %s, avg HR %s",
                    "%s, %s, pulso medio %s",
            "Nothing to export",
                    "No hay nada que exportar",
            "Share %s",
                    "Compartir %s",
            "Awful",
                    "Fatal",
            "Poor",
                    "Mal",
            "Good",
                    "Bien",
            "Great",
                    "Genial",
            // T
            "%s%%",
                    "%s\u00a0%%",
            // Training
            "Too short to rate",
                    "Demasiado corta para valorarla",
            "Maximal — speed and VO2max",
                    "Máximo — velocidad y VO2máx",
            "Threshold — sustained high speed",
                    "Umbral — velocidad alta sostenida",
            "Tempo — aerobic fitness",
                    "Tempo — capacidad aeróbica",
            "Base endurance",
                    "Resistencia de base",
            "Recovery",
                    "Recuperación",
            "Light",
                    "Ligera",
            "Moderate",
                    "Moderada",
            "Hard",
                    "Intensa",
            "Very hard",
                    "Muy dura",
            "Week of %s %s",
                    "Semana del %s %s",
            "Step ",
                    "Paso ",
            " of ",
                    " de ",
            "Under a minute left. ",
                    "Queda menos de un minuto. ",
            " minute left. ",
                    " minuto restante. ",
            " minutes left. ",
                    " minutos restantes. ",
            "%.2f kilometres. ",
                    "%.2f kilómetros. ",
            ", in target.",
                    ", en el objetivo.",
            ", above target. Ease off.",
                    ", por encima del objetivo. Baja el ritmo.",
            ", below target. Pick it up.",
                    ", por debajo del objetivo. Aprieta un poco.",
            " hour ",
                    " hora ",
            " hours ",
                    " horas ",
            ", zone ",
                    ", zona ",
            "Below zones",
                    "Bajo las zonas",
            "Very light",
                    "Muy ligera",
            "Maximum",
                    "Máxima",
            // TrainingActivity
            "Pace /km",
                    "Ritmo /km",
            "Walk break",
                    "Pausa caminando",
            "Finish",
                    "Terminar",
            "PLAN DONE · %s",
                    "PLAN TERMINADO · %s",
            "%sKeep going, or hold Finish.",
                    "%sSigue, o mantén pulsado Terminar.",
            "%s%% in target. ",
                    "%s\u00a0%% en el objetivo. ",
            "STEP %s OF %s · %s",
                    "PASO %s DE %s · %s",
            "Stay between %s and %s",
                    "Mantente entre %s y %s",
            "Stay under %s",
                    "Mantente por debajo de %s",
            ". Next: ",
                    ". Siguiente: ",
            "Hold a button to pause or finish",
                    "Mantén pulsado un botón para pausar o terminar",
            "Hold to %s",
                    "Mantén pulsado: %s",
            "Finish and save this session?",
                    "¿Terminar y guardar esta sesión?",
            "Keep going",
                    "Seguir",
            "Too short to save",
                    "Demasiado corta para guardarla",
            "%s · paused",
                    "%s · en pausa",
            " · jogging",
                    " · trotando",
            " · walk break",
                    " · andando",
            "Undo: back to %s",
                    "Deshacer: volver a %s",
            "Back to walking",
                    "Volver a caminar",
            "Jog",
                    "Trotar",
            "Back to running",
                    "Volver a correr",
            "Sensor ",
                    "Sensor ",
            "Zone %s · %s",
                    "Zona %s · %s",
            "Sensor not connected",
                    "Sensor sin conectar",
            "Jogging — marked for the coach",
                    "Trotando: marcado para el entrenador",
            "Walk break — still recording, low alert off",
                    "Se sigue registrando, sin aviso bajo",
            "No skin contact — check the sensor",
                    "Sin contacto con la piel: revisa el sensor",
            "Coached: %s",
                    "Con entrenador: %s",
            "Alerts %s–%s",
                    "Avisos %s–%s",
            "Alert above %s",
                    "Aviso por encima de %s",
            "Alerts off",
                    "Avisos desactivados",
            // ZoneBarsView
            "Below  <%s",
                    "Bajo  <%s",
            // layout
            "bpm",
                    "ppm",
            "No skin contact — wet the electrodes and tighten the strap, or snug the "
                    + "watch on your wrist",
                    "Sin contacto con la piel: moja los electrodos y aprieta la banda, o "
                            + "ajusta el reloj a la muñeca",
            "Alert above",
                    "Aviso alto",
            "Alert below",
                    "Aviso bajo",
            "off",
                    "no",
            "The upper alert works any time the strap is connected. The lower one only "
                    + "during a session, once you have first reached it, so warming up does not "
                    + "set it off.",
                    "El aviso alto funciona siempre que la banda esté conectada. El bajo, solo "
                            + "durante una sesión y una vez que hayas alcanzado ese valor, para que no "
                            + "salte en el calentamiento.",
            "Start a free session instead",
                    "Empezar una sesión libre",
            "Sport",
                    "Deporte",
            "Fitness test (resting HR, HRV, VO2max)",
                    "Test de forma (reposo, VFC, VO2máx)",
            "Android may stop HR Buzz in the background during long sessions. Tap to "
                    + "allow unrestricted battery use.",
                    "Android puede detener HR Buzz en segundo plano durante las sesiones "
                            + "largas. Toca para permitir el uso de batería sin restricciones.",
            "Latest sessions",
                    "Últimas sesiones",
            "Import TCX",
                    "Importar TCX",
            "Nothing recorded yet. Pick a sport and press Start.",
                    "Todavía no hay nada registrado. Elige un deporte y pulsa Empezar.",
            // Other
            "Language",
                    "Idioma",
            "Phone's language",
                    "Idioma del teléfono",
            "The voice and the coach use it too. The coach translates today's "
                    + "plan; earlier messages stay as they are.",
                    "La voz y el entrenador también lo usan. El entrenador traduce el plan "
                            + "de hoy; los mensajes anteriores se quedan como están.",
            "VO2max",
                    "VO2máx",
            "VO2max\nml/kg/min",
                    "VO2máx\nml/kg/min",
            "EEEE d MMMM yyyy, HH:mm",
                    "EEEE, d 'de' MMMM 'de' yyyy, HH:mm",
            "riding",
                    "en bici",
            "no watch with HR Buzz is connected",
                    "no hay ningún reloj con HR Buzz conectado",
            "Wear OS is not set up on this phone",
                    "Wear OS no está configurado en este teléfono",
            "the watch did not answer. Is it connected, with HR Buzz updated?",
                    "el reloj no ha respondido. ¿Está conectado y con HR Buzz actualizada?",
    };
}

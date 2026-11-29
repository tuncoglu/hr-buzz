# Automatic activity detection: research (2026-11-29)

Goal: HR Buzz tells, by itself, whether the user is **walking, jogging, running or cycling**,
on the phone (with or without the Polar strap) and on the watch.

Status: research only. No code changed. Measurements are from the user's Pixel 10 Pro XL
(Android 17, API 37, Play services 26.45) over USB. The Pixel Watch 5 was not reachable
(not paired to this phone, no wireless adb advertised), so the watch section comes from the docs.

## What can tell the activities apart

| Signal | Walking | Jogging | Running | Cycling | Where we get it |
|---|---|---|---|---|---|
| Step cadence (steps/min) | 90-130 | ~140-165 | ~160-190 | ~0 (pedalling seldom counts) | phone step detector, watch step counter, strap accel |
| Speed (km/h) | < 7 | ~7-10 | > ~10 | 10-40 | GPS (already recorded) |
| Vertical bounce (accel) | low | medium | high | almost none | phone accel (depends on pocket), **H10 chest accel** |
| Wrist arm swing | at half the cadence | stronger | strongest | wrist still, road buzz | watch accel/gyro |
| Heart rate vs the user's zones | low | mid | high | any | strap / watch (helps jog vs run only) |
| Google's classifier | WALKING | RUNNING | RUNNING | ON_BICYCLE | Play services Activity Recognition |

The thresholds are typical figures to start from. **Jogging vs running is the user's own
line**, so it should be a pace or cadence boundary taken from their history (sessions already
store `avgSpeed`), not a fixed number. No API has a "jogging" class.

The hardest case is **cycling vs driving**: both are fast with no steps. A raised heart rate
(strap or watch), speeds under about 40 km/h, and Google's `ON_BICYCLE` vs `IN_VEHICLE` separate them.

## Phone (Pixel 10 Pro XL), measured

**Sensors present** (`dumpsys sensorservice`): accelerometer and gyroscope (ICM45631, up to 400 Hz,
3000-event FIFO), magnetometer, barometer (SPL07003, up to 25 Hz), **step detector** and **step
counter** (both need `ACTIVITY_RECOGNITION`), significant motion (wake-up), tilt detector,
linear acceleration, gravity, rotation vectors, plus Pixel-only motion-detect and stationary-detect
one-shots. No activity-type sensor is exposed by the platform itself.

**Google Play services Activity Recognition is already running on the phone.** The GMS dump showed
a result about every 60 s with probabilities across STILL, ON_FOOT, WALKING, RUNNING, ON_BICYCLE,
IN_VEHICLE, IN_ROAD_VEHICLE and IN_RAIL_VEHICLE. Other apps already hold transition requests.
- Transition API: enter/exit events for `WALKING`, `RUNNING`, `ON_BICYCLE`, `STILL`, `IN_VEHICLE`.
  Google gives no latency figure ("varies by device"). The ~60 s sample rate seen here
  means about 1-2 minutes before a change is reported.
- Needs `com.google.android.gms:play-services-location` (latest **21.4.0**) and the
  `ACTIVITY_RECOGNITION` runtime permission. That library brings play-services-base, basement and
  tasks AARs. **HR Buzz builds without Gradle** (`build.sh`: aapt2/javac/d8), so this means either a
  Gradle build like `ondevice/`, or vendoring the AARs' classes and resources into `build.sh`.
- Good for: a "you seem to be running/cycling" prompt, and telling cycling from driving.
  Too slow and coarse on its own for walk/jog/run inside a session.

**Signals the app already has:** GPS speed (`Recorder`, with auto-pause on speed) and strap heart
rate. The phone app does not read the step detector yet.

**Polar H10 (bonded to this phone):** besides heart rate, the H10 can stream its **chest
accelerometer** over Polar's PMD measurement service (documented in Polar's BLE SDK). A chest
sensor is the best place to measure running cadence and bounce, and it gives nothing like a step
signal on a bike. HR Buzz uses only the standard HR service (0x180D) today.
*Unverified on this strap:* needs a probe that starts the PMD ACC stream next to HR notifications.

**Health Connect, after the fact:** the app already holds `READ_EXERCISE`. Pixel Watch / Google
Health auto-detects walks, runs and rides (Health 5.11, Oct 2026: 100+ activities on Pixel Watch
3-5; the expanded set needs Premium). *Unverified:* whether those auto-detected sessions are written to
Health Connect as `ExerciseSessionRecord` with the right exercise type. If they are, HR Buzz could
match them against its own sessions, but only after the activity is over.

## Watch (Pixel Watch 5, Wear OS 7), from the docs

- **Raw sensors** (no library needed): the watch app already reads `TYPE_STEP_COUNTER`
  (`StepSensor`, cadence in `WearLogic.Cadence`) and `TYPE_HEART_RATE` (`WristHr`). Adding the
  accelerometer and gyroscope gives arm swing (walking and running) or a still wrist with road
  vibration (cycling). Cadence plus GPS speed already covers most of the table above.
- **Health Services, passive** (`androidx.health:health-services-client` **1.1.0**):
  `PassiveListenerConfig.setShouldUserActivityInfoBeRequested(true)` delivers `UserActivityInfo`
  with a state (EXERCISE, PASSIVE, ASLEEP, UNKNOWN). In the EXERCISE state, `ExerciseInfo.exerciseType`
  says which exercise is running, including one another app started (`OTHER_APP_IN_PROGRESS`).
  That only reports an exercise someone already started. It is not a walk/run/cycle classifier.
  *Unverified:* whether Google Health's auto-detected workouts show up there.
  Updates arrive in batches; no latency is given.
- **Health Services, active exercise:** auto-pause/resume, but the app sets the exercise type.
  There is no type detection, and only one exercise can run on the watch at a time across all apps.
- **Play services Activity Recognition on Wear OS:** the docs don't mention Wear.
  *Unverified:* needs a test on the watch.
- Health Services is a Kotlin/Guava androidx library, so the watch would need a Gradle build too.
  The current watch build is pure Java like the phone's.

## Recommendation

1. **A rule-based classifier in plain Java** (a `MoveLogic`-style class with unit tests in
   `test.sh`, like `HrLogicTest`). It would use cadence, GPS speed, the share of time with steps, and
   heart rate, scored over a sliding 30-60 s window with hysteresis so it doesn't flicker. The same
   class would run on the phone (step detector + GPS) and the watch (step counter + GPS).
   It needs no new library and no Gradle.
2. **Add Play services Activity Recognition later**, only for what the rules can't do: telling
   cycling from driving, and a "Looks like you're cycling, tap to start" notification when no
   session is running. A tap counts as a user action, so starting the location foreground service
   is allowed. Android blocks starting it from the background.
3. **Try the H10 chest accelerometer** as a strap-side cadence source. It would make run/jog/walk
   work with the phone anywhere (bag, armband, bike mount).
4. **Collect labelled data first:** a debug-only logger that records cadence, speed, HR, bounce and
   Google's AR result per 5 s. The user then does one walk, one jog, one run and one ride, and the
   thresholds are tuned from those recordings, not guessed.

### Answers (2026-11-29)

- Automatic should do **(a)** switch the session's sport and **(b)** mark walk/jog/run stretches
  inside a session. Not (c) for now.
- Phone sits in a **pocket or armband** on foot, on the **handlebar** when cycling.
- Jogging vs running: **heart rate and pace**; the exact rule is left to Claude (see below).
- Watch: later.

## Sources

- Android: [Detect when users start or end an activity](https://developer.android.com/develop/sensors-and-location/location/transitions), [Transition API codelab](https://developer.android.com/codelabs/activity-recognition-transition)
- Wear OS: [Health Services](https://developer.android.com/training/wearables/health-services), [passive data](https://developer.android.com/training/wearables/health-services/passive), [active exercise](https://developer.android.com/training/wearables/health-services/active), [UserActivityInfo](https://developer.android.com/reference/kotlin/androidx/health/services/client/data/UserActivityInfo), [ExerciseInfo](https://developer.android.com/reference/kotlin/androidx/health/services/client/data/ExerciseInfo)
- Pixel Watch auto-detection: [Pixel Watch help](https://support.google.com/googlepixelwatch/answer/12759285), [9to5Google, Oct 2026](https://9to5google.com/2026/10/23/google-health-expanded-activity-detection), [Google blog](https://blog.google/intl/en-in/products/hardware/how-were-continuing-to-make-fitbit-and-google-health-better)
- Versions: Google Maven metadata (play-services-location 21.4.0, health-services-client 1.1.0), 2026-11-29

## Watch, measured (2026-11-29 afternoon)

Pixel Watch 5 (API 37) over wireless adb. Besides accelerometer, gyroscope, barometer, step
detector/counter and heart rate, it has **Google's own `Step Cadence` sensor**
(`com.google.sensor.step_cadence`, type 131087), which only needs `ACTIVITY_RECOGNITION`: the
cadence for the watch version comes ready-made. Play services Activity Recognition is
effectively idle on the watch (its last result is UNKNOWN, 15 h old). The Pixel/Fitbit apps
subscribe to Health Services passive data with `includeUserActivityState=true` and do their
own detection privately. HR Buzz was not installed on the watch at the time.

# Design: phone v1 (2026-11-29; first cut built the same day, see "Build status")

Written without the phone; nothing here has been measured outdoors. Thresholds are starting
values, tuned from the logger (step 6) after one walk, one jog/run and one ride.

## 1. Gaits

`STILL`, `WALK`, `JOG`, `RUN`, `CYCLE`, `VEHICLE`, `UNKNOWN`. One label per second, from the last
30 s of data:

| Rule, in order | Label |
|---|---|
| speed < 0.5 m/s and < 20 steps/min | STILL |
| speed > 45 km/h, or > 30 km/h with no steps and heart rate under zone 2 (or no strap) | VEHICLE |
| steps < 30/min and speed 8-45 km/h | CYCLE |
| steps 30-135/min and speed < 7.5 km/h | WALK |
| steps >= 135/min, or speed 7.5-20 km/h with steps | JOG or RUN, see below |
| anything else (no GPS and no steps, a GPS gap) | UNKNOWN, keeps the last label |

**Jog vs run, using pace and heart rate:** pace is the main signal and heart rate breaks ties.
- RUN when speed is at or above the **run line**, default **10 km/h (6:00/km)**, a setting.
- JOG when speed is below the run line minus 0.5 km/h.
- In the ±0.5 km/h band around the line, or with no GPS speed (tunnel, treadmill): RUN if heart rate
  is in zone 4 or above (80% of HRmax), else JOG. With no strap and no speed, it's JOG.

Phone placement: in a pocket or armband the **step detector** gives cadence. On the handlebar the
phone sees no steps, which is exactly the cycling signature. Pocket on a bike (not planned, but
it will happen) can count pedalling as steps, so the **accelerometer bounce** check breaks that tie:
- Bounce is the 95th percentile of |a| minus g over the window, sampled at 50 Hz.
- At speed > 12 km/h with a "running" cadence but bounce under the running level, the label is CYCLE.
- Starting bounce levels: walking 0.3-0.8 g, running > 1.2 g, cycling < 0.4 g. These come from the
  logger, not this table.

**Hysteresis:** a new label needs 20 s of agreement to replace the current one. Changes between
foot and bike need 45 s. Stretches shorter than 30 s never mark anything.

## 2. (a) Switching the session's sport

- Only among the GPS sports: Running, Walking, Hiking, Cycling.
  - Gym and Other never switch, either way: switching into a GPS sport would start the location
    foreground service mid-session, which Android blocks from the background.
  - Hiking counts as "walking family", so Hiking is never switched to Walking.
- Gaits map to sports: WALK → Walking, JOG/RUN → Running, CYCLE → Cycling. VEHICLE and STILL never switch.
- Decide once, between 2 and 10 minutes of moving time. The switch happens when **at least 75%** of
  the moving time so far is in a different sport family from the chosen sport.
- Never in a **coached** session: the plan was written for its sport. Gaits are still recorded.
- On switching:
  - set `session.sport` (gps stays true) and save the session file;
  - say "Looks like cycling. Switched to cycling." (buzz-only cue: a double buzz);
  - show an **Undo** bar on the training screen for 30 s and on the live notification until tapped
    away. Undo restores the sport and locks it for the rest of the session.
- `Prefs.sport` (the home screen's default) is not changed.

## 3. (b) Marking stretches inside a session

Reuses the existing parts model (`Sample.walk`, `Summary.parts`, coach `parts`), so the summary,
coach brief and exports keep working. The detector drives `Recorder.toggleWalkBreak` when the gait
**changes**:

| Session | Marked as a stretch | Effect today (unchanged) |
|---|---|---|
| Running | WALK → "walk break" | the low HR alert is off during it |
| Walking, Hiking | JOG or RUN → "jogging" | none on the alerts |
| Cycling | nothing marked | gait still recorded |

The trigger is the change, not the current state. A press of the button by the user holds until the
detector sees the next real change, so the user can always overrule a wrong mark.
Spoken cues stay as they are ("Walk break." / "Back to it.", "Jogging." / "Back to walking.").

**Jog vs run inside a run** has no button today. It is recorded per second (§4) and shown as a
breakdown, not as parts.

## 4. Data

- `Training.Sample.gait`: one letter s/w/j/r/c/v, written as a new 9th CSV column. Column 8
  (`w` or empty) is now always written, so the old parser still reads new files, and new files
  without the column read as UNKNOWN.
- `Training.Stats.gaitMs[]` adds up moving time per gait. It goes into `Summary.gaitMs`
  (JSON `gaitMs`), and the rebuild from samples recomputes it like the other totals.
- Summary screen: one line, e.g. "Running 18 min · jogging 22 min · walking 3 min".
  Shown only when two or more gaits each have at least 1 min.
- Coach brief: `gaitMinutes` per session, plus one sentence in the prompt saying that the
  parts may be marked automatically.
- `Summary.steps` and `cadence` (watch-only today) are filled on the phone too, from the step detector.
- Exports: TCX keeps the session's sport. GPX is unchanged.

## 5. Code

| New / changed | What |
|---|---|
| `Gait.java` (new, pure Java) | labels; `classify(window, bounds)`; `Tracker` (window, hysteresis, change events); `SportVote` (2-10 min, 75%) |
| `MotionSensors.java` (new) | step detector + accelerometer (50 Hz, 5 s batching), per-second steps and bounce; app scoped, main thread, like the watch's `StepSensor` |
| `Recorder` | feeds the tracker each `record()` tick, sets `s.gait`, calls `toggleWalkBreak` / switches the sport, exposes the Undo state |
| `TrainingActivity` | Undo bar; the sport line shows the live gait ("Running · jogging") |
| `LiveService` | Undo action on the notification |
| `Training.Sample`/`Stats`, `SessionStore.Summary` | gait column, `gaitMs`, steps |
| `SummaryActivity`, `CoachLogic` | breakdown line, `gaitMinutes`, prompt text |
| `Prefs` + `SettingsActivity` | "Detect walking, jogging, running and cycling" (on by default) and "Running starts at" pace (6:00/km) |
| `AndroidManifest.xml` | `ACTIVITY_RECOGNITION`; asked for in MainActivity's start-of-session permission batch |
| `test/GaitTest.java` + `test.sh` | classify, hysteresis, sport vote, CSV round trip |

**Without the activity permission** it falls back to speed only. That still tells foot from
bike and walk from jog/run by pace; cadence and bounce are just missing.

No Play services library in v1. Cycling vs driving relies on the speed cap and heart rate. Add Google
Activity Recognition (with a Gradle build) only if the logger shows car rides being labelled CYCLE.

## 6. Logger (debug builds only)

`DEBUG_BUILD=1` writes `files/gait/<session id>.csv`, one row every 5 s:
- the time
- steps/min
- GPS speed and its accuracy
- bounce (p50, p95)
- bpm
- the raw rule label and the label after hysteresis
- whether a marker or sport switch fired

Pull it with `adb shell run-as com.enftc.hrbuzz cat files/gait/...`.
Release builds don't write it.

## 7. Store and docs to update when built

- Play **Data safety**: physical activity (steps) is read and used only on the device; check the
  current answers in `store/play-console-answers.md`.
- Privacy policy / `DATA-HANDLING.md`: step and motion sensors are used during a session to label
  the activity, not stored apart from the per-second label.
- README (features + settings) and the in-app "About the numbers" text.

## 8. Plan for the next session (with the phone)

1. Build `Gait` + `GaitTest` (offline), then `MotionSensors` + logger; `DEBUG_BUILD=1 ./build.sh`, install.
2. Indoor check over adb: steps/min and bounce while walking around the room with the phone in a pocket.
3. User: an outdoor walk with a jog, and a short ride on the handlebar, with the logger on.
4. Tune the thresholds from the logs, then wire up (a) and (b), the UI and the docs.
5. Watch v2: the same `Gait` class with the watch's step counter + accelerometer.

## Build status (2026-11-29)

Built, uncommitted:
- `Gait.java` + `GaitTest` (all tests pass)
- `MotionSensors.java`
- in `Recorder`: per-second gait, automatic marks, the sport vote, Undo and the debug log
- `Sample.gait` CSV column, `Stats.gaitMs`, `Summary.gaitMs`
- Training-screen gait label and Undo button
- summary breakdown line
- settings switch and run-line pace chips
- `ACTIVITY_RECOGNITION` in the manifest, asked once at launch
- `DEV_ID=1` in `build.sh`: a separate `com.enftc.hrbuzz.dev` app next to the Play build
- `ExportProvider` authority taken from the package name

Not done yet:
- Undo on the notification
- coach `gaitMinutes` and its prompt sentence
- the Data safety, privacy and README updates
- threshold tuning from real logs
- the watch

Local SDK: `/opt/android-sdk` has been gone since about 5 Nov 2026. The build-tools 36.0.0 and
android-37.0 platform were copied from btrfs snapshot 1 into
`~/.cache/polar-hr-toolchain/android-sdk`, so build with `ANDROID_HOME` set to that folder.

## Outdoor test 1 (2026-11-29, 15:45–15:51)

One Walking session, phone in a trouser pocket, H10 on (HR max 171): 2:20 walking, about 1:20
jogging, a short stop, about 1:35 on a bike (phone still in the pocket), then stop. Debug gait
log `files/gait/1795967113353.csv` (copy in the session scratchpad).

| stretch | steps/min | GPS km/h (10 s median) | bounce p95 (g) | raw label | label |
|---|---|---|---|---|---|
| walk | 118–120 | 5.2–6.3 | 0.96–1.12 | walking | walking |
| jog | 142–162 | 8.5–10.9 | 1.52–1.77 | jogging, now and then running (near the 10 km/h line, HR at zone 4) | jogging |
| ride, pocket | 4–54 (pedalling counted now and then) | 14–18 | 0.44–0.86 | cycling | cycling |

What worked:
- Every stretch got the right label, and no stretch flipped back and forth.
- The jog mark went on and off by itself.
- Step detector: 10 steps per 5 s walking, 13–14 jogging.
- The pocket-on-a-bike rule caught the ride even though some pedalling was counted as steps.

What it showed:
- **The label lags:** jog by 26–31 s, back to walking by about 20 s, onto the bike by 45 s.
  Half of a 1 min jog was filed as walking. **Fixed:** `Tracker.heldFor()` and
  `Recorder.rewriteSamples` now date the gait (and an automatic mark) back to when the new label
  first showed. The file is rewritten and the stats replayed on each change.
- **The sport switch was not tested:** the vote settled at 2 min as Walking (everything until
  then was walking), so the later ride could never switch it. That is by design; to test (a), a
  session has to be on the bike from the start.
- **Bounce limit:** `RUN_BOUNCE_G` 1.0 → 1.2, between riding (≤0.86) and jogging (≥1.52).
  Walking reaches 1.1, but nobody walks at 12 km/h.
- **Ride inside a walk or run (user decided 2026-11-29: its own part). Done:**
  - A part row's first field is now a kind: `Stats.PART_MAIN` 0, `PART_MARKED` 1 (walk break
    or jog), `PART_RIDE` 2.
  - `Stats.ridesApart` (set from `Gait.ridesApart(sport)`: Walking, Hiking, Running) cuts a part
    wherever the gait is cycling, even while a jog or walk-break mark is still on.
  - A Cycling session never has ride parts.
  - The summary adds "1 ride · 1:07 · 0.22 km, included above". The coach gets parts of type
    "riding", and its prompt says their pace is a bike's.
  - Walk totals count only kind 1, so old sessions (0/1 only) read the same.
- **Open:** the H10 dropped out for 10 s mid-jog (bpm -1).

## Planned sessions: walking, jogging and running with no button (2026-11-29)

The user asked for this: in a coach-planned session such as a 10 min walk warm-up, 100 min of
walk / jog / run and a 10 min cool-down, every stretch is captured automatically.

- **Marks** already ran in a plan. The plan only stops the sport vote (`vote.settle()`), and
  step changes leave the walk break alone. `setSessionLimits` keeps the low alert off during an
  automatic walk break.
- **Parts by gait:** in a foot sport (`Stats.footSport`, from `Gait.footSport`: Walking,
  Hiking, Running) a part is also cut wherever the gait changes between walking, jogging and
  running.
  - A part row gains an 8th field, its `Gait`. Rides store CYCLE; older rows have only 7.
  - Standing still or an unknown gait joins the part it falls in.
  - `parts()` is non-empty when anything is marked, or when two parts have different gaits.
- **Per plan step:** `StepResult.gaitMs` is saved as `gaitMs` in `stepResults`.
  - `CoachLogic.addStepGaits` fills it at stop from the samples as saved, so the backdated gaits
    count. The live tracker could not know them yet.
  - The "Plan vs actual" card shows "Walking 25:00 · jogging 49:40 · running 25:00" under each
    step.
- **Summary card:** `partsByGait` gives "Walking 40:12, 4.10 km · jogging … · running …". When it
  shows, it replaces the walk-totals, ride and gait-minutes lines.
- **Coach:**
  - Parts are typed by gait (`CoachLogic.partType`); old rows keep "walk break" etc.
  - `gaitMinutes` is sent per session and per step.
  - The system prompt explains both, and tells the coach to use sport "Running" for mixed
    walk/jog/run sessions and not to write cues asking for the button.
- **Tests:** `GaitTest.plannedWalkJogRun` covers the user's exact shape (16 parts, step minutes,
  a 20 s stop that cuts nothing, legacy labels).

## Planned test session (2026-11-29, 16:12–16:23)

Dev "test plan": Running, warm-up walk 3, walk/jog/run 10, cool-down walk 3, phone in a pocket,
H10 on. Stopped after 11:09, 8:09 into the main step, so the cool-down was never reached. No
button was pressed. Files: `files/sessions/1795968751287.*`, `files/gait/1795968751287.csv`.

- **Detected parts:** walk 3:32 · run 0:57 · walk 1:16 · jog 1:02 · walk 1:30 · jog 1:09 ·
  walk 0:25 · run 0:45 · walk 0:28. Every stretch was found.
- **Step minutes:** warm-up walking 2:55; main step walking 4:16 · jogging 2:11 · running 1:42.
  The summary and coach data came out as designed.
- **Timing against the log:**
  - Jog starts and ends were within about 5 s.
  - Runs started 28 s late and ended 12–15 s late. Speeding up, the raw label flickered
    jog/run/jog/run, so the candidate kept restarting. Slowing down, it read jogging for about
    20 s before walking, because the 30 s cadence window lags.
  - **Fixed:** the `Tracker` counts `away`, the readings in a row that are not the label. Once
    away for a whole hold, the latest reading takes over after `CONFIRM_S` = 3 s. The change is
    dated from where the readings left the old label (`awayFrom`). Replayed by eye on this log,
    runs would start about 8 s late and end on time.
  - The first label is dated from the session start, so the 4.7 s "unknown" stub part is gone.
- **Fixed: voice.** The first automatic mark of a session is silent; the warm-up walk had been
  announced as "Walk break."
- **Bounce depends on where the phone is.** The user held it in a hand for the first ~4:50 (warm-up and
  the first run), then put it in a pocket.
  - In the hand: walking 0.38–0.66, running 2.7–5.1.
  - In the pocket: walking 0.94–1.25, jogging 1.1–1.36 (1.52–1.77 in test 1).
  - The step detector counted fine in the hand too (10 per 5 s walking).
  - So bounce stays only a bike-vs-run check at ≥12 km/h (line 1.2), never walk vs jog. Walking
    in the hand sits well under the line, but that rule needs bike speed anyway.
- **HR:** above zone 4 for 69 s in the main step while running. The high alert is expected
  there.

## Watch v1 (2026-11-29)

The watch records its own sessions (`WearRecorder`) and shares `Training`, `SessionStore`,
`CoachLogic` and `Gait` with the phone, so the rules, parts and coach data are the same.

- **Inputs:**
  - Step counter deltas each second (the existing `StepSensor`, capped at 10/s). The counter
    delivers in batches, which the 30 s window evens out.
  - GPS speed (fresh fix, accuracy ≤25 m).
  - Wrist heart rate.
  - No bounce: the wrist swings whatever the legs do.
  - Not used yet: the step detector and `com.google.sensor.step_cadence` (type 131087), which
    the watch also has.
- **Marks:** automatic walk break or jog (`setWalkBreak`). `WristHr.setWalkBreak` turns the
  low alert off during a walk break in a run, as on the phone. There is no mark button on the
  watch, and no voice.
- **Gait timing:** backdated with `rewriteSamples`, a copy of the phone's. It keeps
  `lastActiveMs` in step with the replay.
- **Sport switch:** `SportVote` as on the phone. A plan settles it.
  - On a switch the watch chimes, and the run page shows "<new sport> · Undo" in place of the
    zone pill for 30 s.
- **Plans:** the watch now keeps a `CoachLogic.StepTracker` and saves `stepResults` (it did
  not before), with `addStepGaits` at stop.
- **Screens:**
  - Live screen: the line under bpm reads "jogging · 152 spm".
  - Summary: `Gait.partsByGait` line.
  - Settings: toggle "Detect walk, jog, run, ride" (pref `autoGait`, shared with the phone's
    key).
- **Debug gait log:** `files/gait/<id>.csv` with columns
  `t,sport,steps5s,spm,kmh,kmhMed,bpm,raw,gait,walkFlag,event`.
- **Shared code:** `partsByGait` and `stepGaits` moved from `SummaryActivity` into `Gait`.
- **Install:** debug build installed 2026-11-29 on the Pixel Watch 5 (no Play copy there).
  Wireless adb: the mDNS name `adb-66301WRDTL51ZR-PVREEO._adb-tls-connect._tcp`; the port
  changes each time.

## Watch test 1 (2026-11-29, 16:34–16:40)

Started as Running, no phone, 6:10 moving. Files on the watch: `files/sessions/1795970045697.*`
and `files/gait/1795970045697.csv`.

- **Sport switch:** after 2:00 of walking, Running became Walking (`sport Walking` at 120.4 s).
  The earlier samples were re-marked, so the first walk is the main part, not a walk break.
- **Parts:** walk 2:37 · jog 0:57 · run 0:37 · walk 1:01 · jog 0:57 (the user jogged at the end
  too). The jog was dated within about 5 s, and the run's start and end matched the speed trace.
- **Inputs:** the step counter gave 10–14 steps per 5 s, so batching is no problem. GPS speed
  read 5.5–6.5 km/h walking, 8.5–10 jogging, 10–12 running.
- **Gaps found:**
  - The watch had no run-line setting; it used 10 km/h (6:00/km). The first ~20 s of the run at
    9.3–10 km/h counted as jogging. **Fixed:** the watch settings have a "Running from 6:00 /km"
    button under the detect toggle. Each tap moves to the next of the phone's paces (7:00–5:00)
    and saves the same `runLineKmh` pref. It is per device; the phone's value does not sync.
  - The last ~10 s of walking before End stayed in the jog part, because the hold had not
    passed yet.
  - The watch profile is still at its defaults (HR max 180, age 40, weight 75). The phone has
    171 / 49 / 77. The watch does not sync the profile, so the watch zones were off for this
    test.

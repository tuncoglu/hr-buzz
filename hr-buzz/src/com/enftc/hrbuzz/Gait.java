package com.enftc.hrbuzz;

/**
 * Tells walking, jogging, running and cycling apart from steps a minute, GPS speed, how hard
 * the phone bounces and heart rate. One reading a second goes in; a label comes out that only
 * changes after the new one has held for a while, so it does not flicker. Pure Java, tested;
 * shared by the phone and the watch. The rules and their starting numbers are in
 * ACTIVITY-DETECTION.md; they are tuned from logged sessions, not guessed twice.
 */
public final class Gait {

    public static final int UNKNOWN = 0;
    public static final int STILL = 1;
    public static final int WALK = 2;
    public static final int JOG = 3;
    public static final int RUN = 4;
    public static final int CYCLE = 5;
    public static final int VEHICLE = 6;

    /** Letters in the session file's gait column, by label; UNKNOWN writes nothing. */
    private static final String LETTERS = " swjrcv";
    public static final String[] NAMES = {
            "unknown", "still", "walking", "jogging", "running", "cycling", "in a vehicle"};

    /** Standing still: slower than this, with fewer steps than {@link #STILL_SPM}. */
    static final double STILL_KMH = 1.8;
    static final int STILL_SPM = 20;
    /** Fewer steps than this while moving is not walking: a bike or a vehicle. */
    static final int NO_STEPS_SPM = 30;
    /** Walking ends and jogging begins: either the cadence or the speed says so. */
    static final int JOG_SPM = 135;
    static final double JOG_KMH = 7.5;
    /** Fastest jog or run there is; above it with steps is a GPS jump or a bike. */
    static final double FOOT_MAX_KMH = 20;
    /** Bike speeds; without step data, nobody jogs faster than {@link #NO_STEP_BIKE_KMH}. */
    static final double BIKE_MIN_KMH = 8;
    static final double NO_STEP_BIKE_KMH = 21;
    /** Faster than this is a vehicle; faster than {@link #LAZY_VEHICLE_KMH} with a calm heart too. */
    static final double VEHICLE_KMH = 45;
    static final double LAZY_VEHICLE_KMH = 30;
    /** A pocket on a bike can count pedalling as steps: above this speed, low bounce means a bike. */
    static final double POCKET_BIKE_KMH = 12;
    /**
     * The bounce (g above gravity, 95th percentile) running gives; pedalling stays under it.
     * Measured 2026-11-29, phone in a pocket: walking 0.96-1.12, jogging 1.52-1.77, riding
     * 0.44-0.86. The line sits between the ride and the jog.
     */
    static final double RUN_BOUNCE_G = 1.2;
    /** Default line between jogging and running, km/h (6:00/km); a setting. */
    public static final double RUN_LINE_KMH = 10;
    /** Around the line, heart rate decides: zone 4 or above is running. */
    static final double RUN_BAND_KMH = 0.5;
    static final int RUN_ZONE = 4;

    private Gait() {
    }

    public static char letter(int gait) {
        return gait > 0 && gait < LETTERS.length() ? LETTERS.charAt(gait) : 0;
    }

    /** @return the label for a letter from the session file, UNKNOWN for anything else */
    public static int fromLetter(String s) {
        if (s == null || s.length() != 1 || s.charAt(0) == ' ') {
            return UNKNOWN;
        }
        int i = LETTERS.indexOf(s.charAt(0));
        return Math.max(i, UNKNOWN);
    }

    public static boolean onFoot(int gait) {
        return gait == WALK || gait == JOG || gait == RUN;
    }

    /** Moving under their own power: what counts towards a sport. */
    public static boolean moving(int gait) {
        return onFoot(gait) || gait == CYCLE;
    }

    /**
     * The raw label for one window of readings, before any smoothing.
     *
     * @param kmh     speed, or negative when there is no GPS speed
     * @param spm     steps a minute, or negative when steps are not counted (no permission)
     * @param bounce  95th percentile of |a| - g over the window in g, or negative when unknown
     * @param bpm     heart rate, or 0 or less when there is none
     * @param hrMax   for the heart-rate zones
     * @param runLine km/h where jogging becomes running
     */
    public static int classify(double kmh, int spm, double bounce, int bpm, int hrMax,
            double runLine) {
        boolean speed = kmh >= 0;
        boolean steps = spm >= 0;
        int zone = Training.zone(bpm, hrMax);

        if (speed && kmh > VEHICLE_KMH) {
            return VEHICLE;
        }
        if (speed && kmh > LAZY_VEHICLE_KMH && (!steps || spm < NO_STEPS_SPM) && zone < 2) {
            return VEHICLE;
        }
        if (!steps) {
            // Speed alone: still the pace tells walking from jogging, and the bike from both.
            if (!speed) {
                return UNKNOWN;
            }
            if (kmh < STILL_KMH) {
                return STILL;
            }
            if (kmh < JOG_KMH) {
                return WALK;
            }
            return kmh < NO_STEP_BIKE_KMH ? footPace(kmh, bpm, hrMax, runLine) : CYCLE;
        }
        if (spm < STILL_SPM && speed && kmh < STILL_KMH) {
            return STILL;
        }
        if (spm < NO_STEPS_SPM) {
            if (speed && kmh >= BIKE_MIN_KMH) {
                return CYCLE;
            }
            return UNKNOWN;     // pushing a bike, a lift, a GPS without fix: no opinion
        }
        // Steps are counted. A pocket on a bike can count the pedalling, but it does not bounce.
        if (speed && kmh >= POCKET_BIKE_KMH && bounce >= 0 && bounce < RUN_BOUNCE_G) {
            return CYCLE;
        }
        if (speed && kmh > FOOT_MAX_KMH) {
            return CYCLE;
        }
        if (spm < JOG_SPM && (!speed || kmh < JOG_KMH)) {
            return WALK;
        }
        return footPace(speed ? kmh : -1, bpm, hrMax, runLine);
    }

    /** Jogging or running: the pace says, and near the line (or with no pace) the heart does. */
    static int footPace(double kmh, int bpm, int hrMax, double runLine) {
        boolean hard = Training.zone(bpm, hrMax) >= RUN_ZONE;
        if (kmh < 0) {
            return hard ? RUN : JOG;
        }
        if (kmh >= runLine + RUN_BAND_KMH) {
            return RUN;
        }
        if (kmh < runLine - RUN_BAND_KMH) {
            return JOG;
        }
        if (bpm > 0 && hrMax > 0) {
            return hard ? RUN : JOG;
        }
        return kmh >= runLine ? RUN : JOG;
    }

    /**
     * Collects a reading a second, keeps the windows the rules look at, and holds the label
     * until a new one has agreed long enough. Not thread safe; feed it from one thread.
     */
    public static final class Tracker {

        /** Steps are counted over this; speed and bounce over {@link #SHORT_S}. */
        static final int WINDOW_S = 30;
        static final int SHORT_S = 10;
        /** Fewer seconds of step data than this in the window: no cadence yet. */
        static final int MIN_STEP_S = 10;
        /** A new label holds this long before it counts; between foot and bike, longer. */
        static final int HOLD_S = 20;
        static final int HOLD_SWITCH_S = 45;
        /**
         * Away from the label for a whole hold, the latest reading takes over once it has
         * lasted this long: speeding up into a run reads jog, run, jog, run on the way, and
         * slowing down reads jog before walk, and neither should hold the change back.
         */
        static final int CONFIRM_S = 3;

        private final int[] steps = new int[WINDOW_S];
        private final double[] speed = new double[SHORT_S];
        private final double[] bounce = new double[SHORT_S];
        private int head;
        private int filled;

        private int current = UNKNOWN;
        private int candidate = UNKNOWN;
        private int agreed;
        /** Readings in a row (unknowns aside) that were not the label, and where they began. */
        private int away;
        private int awayFrom;
        private int heldFor;
        private int lastRaw = UNKNOWN;

        /**
         * One second of readings.
         *
         * @param stepCount steps in this second, or negative when steps are not counted
         * @param kmh       GPS speed now, or negative when there is none
         * @param bounceG   95th percentile bounce this second, or negative when unknown
         * @return true when the label changed with this reading
         */
        public boolean feed(int stepCount, double kmh, double bounceG, int bpm, int hrMax,
                double runLine) {
            steps[head % WINDOW_S] = stepCount;
            speed[head % SHORT_S] = kmh;
            bounce[head % SHORT_S] = bounceG;
            head++;
            filled = Math.min(WINDOW_S, filled + 1);

            int raw = classify(medianKmh(), spm(), medianBounce(), bpm, hrMax, runLine);
            lastRaw = raw;
            if (raw == UNKNOWN) {
                return false;           // no evidence either way: the label stands
            }
            if (raw == current) {
                candidate = UNKNOWN;
                agreed = 0;
                away = 0;
                return false;
            }
            if (away == 0) {
                awayFrom = head - 1;
            }
            away++;
            if (raw != candidate) {
                candidate = raw;
                agreed = 0;
            }
            agreed++;
            int hold = hold(current, raw);
            if (current == UNKNOWN || agreed >= hold || (away >= hold && agreed >= CONFIRM_S)) {
                // Dated from when it left the old label; the first label from the start.
                heldFor = current == UNKNOWN ? head : head - awayFrom;
                current = raw;
                candidate = UNKNOWN;
                agreed = 0;
                away = 0;
                return true;
            }
            return false;
        }

        /** The smoothed label. */
        public int current() {
            return current;
        }

        /**
         * Seconds since the readings left the old label, this one included, when a new label
         * has just taken over (since the start for the first label): where it really began,
         * for marking it from there.
         */
        public int heldFor() {
            return heldFor;
        }

        /** The label the last reading alone gave: for the logger. */
        public int raw() {
            return lastRaw;
        }

        /** Steps a minute over the window, or -1 when steps are not counted (or too few yet). */
        public int spm() {
            int n = Math.min(filled, WINDOW_S);
            int known = 0;
            int sum = 0;
            for (int i = 0; i < n; i++) {
                int v = steps[(head - 1 - i + WINDOW_S * 2) % WINDOW_S];
                if (v >= 0) {
                    known++;
                    sum += v;
                }
            }
            return known < MIN_STEP_S ? -1 : Math.round(sum * 60f / known);
        }

        public double medianKmh() {
            return median(speed);
        }

        public double medianBounce() {
            return median(bounce);
        }

        /** After a pause or a restart: the windows start again, the label stays. */
        public void clearWindows() {
            head = 0;
            filled = 0;
            candidate = UNKNOWN;
            agreed = 0;
            away = 0;
        }

        private static int hold(int from, int to) {
            boolean switching = (onFoot(from) && to == CYCLE) || (from == CYCLE && onFoot(to));
            return switching ? HOLD_SWITCH_S : HOLD_S;
        }

        private double median(double[] values) {
            int n = Math.min(filled, values.length);
            double[] known = new double[n];
            int k = 0;
            for (int i = 0; i < n; i++) {
                double v = values[(head - 1 - i + values.length * 2) % values.length];
                if (v >= 0) {
                    known[k++] = v;
                }
            }
            if (k == 0 || k < n / 2) {
                return -1;              // mostly missing: no reading
            }
            java.util.Arrays.sort(known, 0, k);
            return k % 2 == 1 ? known[k / 2] : (known[k / 2 - 1] + known[k / 2]) / 2;
        }
    }

    // ------------------------------------------------------------------ sports

    /** Sport families: the sport a run of moving time belongs to. */
    static final int NONE = 0;
    static final int WALKS = 1;
    static final int RUNS = 2;
    static final int RIDES = 3;

    static int family(String sport) {
        if ("Walking".equals(sport) || "Hiking".equals(sport)) {
            return WALKS;
        }
        if ("Running".equals(sport)) {
            return RUNS;
        }
        return "Cycling".equals(sport) ? RIDES : NONE;
    }

    /** A walk, hike or run: its gaits, and a ride in it, are parts of their own. */
    static boolean footSport(String sport) {
        int f = family(sport);
        return f == WALKS || f == RUNS;
    }

    static int family(int gait) {
        switch (gait) {
            case WALK:
                return WALKS;
            case JOG:
            case RUN:
                return RUNS;
            case CYCLE:
                return RIDES;
            default:
                return NONE;
        }
    }

    static String sportFor(int family) {
        switch (family) {
            case WALKS:
                return "Walking";
            case RUNS:
                return "Running";
            case RIDES:
                return "Cycling";
            default:
                return null;
        }
    }

    /**
     * Decides once, early in a session, whether the sport they picked is the one they are
     * doing. Counts each second of moving time by family; between {@link #FROM_S} and
     * {@link #UNTIL_S} of moving time, the first family to hold {@link #SHARE} of it settles it.
     */
    public static final class SportVote {

        static final int FROM_S = 120;
        static final int UNTIL_S = 600;
        static final double SHARE = 0.75;

        private final int[] seconds = new int[4];
        private int moving;
        private boolean settled;

        /**
         * @param sport the session's sport now
         * @param gait  the smoothed label this second
         * @return the sport to switch to, or null to leave it
         */
        public String feed(String sport, int gait) {
            if (settled) {
                return null;
            }
            if (family(sport) == NONE) {
                settled = true;         // Gym, Other: never switched, either way
                return null;
            }
            if (!moving(gait)) {
                return null;
            }
            seconds[family(gait)]++;
            moving++;
            if (moving < FROM_S) {
                return null;
            }
            if (moving > UNTIL_S) {
                settled = true;         // mixed all along: leave what they picked
                return null;
            }
            for (int f = WALKS; f <= RIDES; f++) {
                if (seconds[f] >= SHARE * moving) {
                    settled = true;
                    return f == family(sport) ? null : sportFor(f);
                }
            }
            return null;
        }

        /** No more switching this session (they undid one, or the plan fixes the sport). */
        public void settle() {
            settled = true;
        }

        public boolean isSettled() {
            return settled;
        }
    }

    /**
     * What the walk-break / jog button should say for a gait in this sport: true for a
     * marked stretch, false for the main part, null when the gait has no say (cycling, still).
     * In a run the stretches are walks; in a walk or hike they are jogs.
     */
    public static Boolean marked(String sport, int gait) {
        int f = family(sport);
        if (f == RUNS) {
            return gait == WALK ? Boolean.TRUE : gait == JOG || gait == RUN ? Boolean.FALSE : null;
        }
        if (f == WALKS) {
            return gait == JOG || gait == RUN ? Boolean.TRUE : gait == WALK ? Boolean.FALSE : null;
        }
        return null;
    }

    /**
     * "Walking 40:12, 4.10 km · jogging 45:03, 6.80 km · running 15:00, 2.60 km" from parts
     * that carry their gait, or null when none do (older sessions, detection off).
     */
    public static String partsByGait(java.util.List<long[]> parts) {
        long[] ms = new long[Gait.VEHICLE + 1];
        long[] m = new long[Gait.VEHICLE + 1];
        boolean any = false;
        for (long[] p : parts) {
            int g = p.length > 7 ? (int) p[7] : Gait.UNKNOWN;
            if (Gait.moving(g)) {
                ms[g] += p[1];
                m[g] += p[4];
                any = true;
            }
        }
        if (!any) {
            return null;
        }
        StringBuilder b = new StringBuilder();
        for (int g = Gait.WALK; g <= Gait.CYCLE; g++) {
            if (ms[g] < 30000) {
                continue;
            }
            String name = T.s(g == Gait.CYCLE ? "riding" : Gait.NAMES[g]);
            b.append(b.length() == 0 ? Character.toUpperCase(name.charAt(0)) + name.substring(1)
                    : " \u00b7 " + name).append(' ').append(Training.duration(ms[g]));
            if (m[g] > 0) {
                b.append(", ").append(Training.km(m[g])).append(T.s(" km"));
            }
        }
        return b.length() == 0 ? null : b.toString();
    }

    /** "Walking 3:10 · jogging 5:00 · running 1:50" for one planned step, or null. */
    public static String stepGaits(long[] gaitMs) {
        StringBuilder b = new StringBuilder();
        for (int g = Gait.WALK; g <= Gait.CYCLE && g < gaitMs.length; g++) {
            if (gaitMs[g] < 30000) {
                continue;
            }
            String name = T.s(g == Gait.CYCLE ? "riding" : Gait.NAMES[g]);
            b.append(b.length() == 0 ? Character.toUpperCase(name.charAt(0)) + name.substring(1)
                    : " \u00b7 " + name).append(' ').append(Training.duration(gaitMs[g]));
        }
        return b.length() == 0 ? null : b.toString();
    }
}

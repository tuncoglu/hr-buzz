package com.enftc.hrbuzz;

/** Plain-JVM checks for the walk / jog / run / cycle rules. Run with ./test.sh */
public final class GaitTest {

    private static final int HRMAX = 185;
    private static final double LINE = Gait.RUN_LINE_KMH;
    private static int failures;

    public static void main(String[] args) {
        rules();
        jogOrRun();
        noSteps();
        pocketOnABike();
        smoothing();
        unknownKeepsLabel();
        sportVote();
        marks();
        letters();
        plannedWalkJogRun();
        if (failures > 0) {
            System.out.println(failures + " check(s) FAILED");
            System.exit(1);
        }
        System.out.println("all checks passed");
    }

    private static int c(double kmh, int spm) {
        return Gait.classify(kmh, spm, -1, 0, HRMAX, LINE);
    }

    private static void rules() {
        eq("standing", Gait.STILL, c(0.3, 0));
        eq("walk", Gait.WALK, c(5, 110));
        eq("brisk walk", Gait.WALK, c(7, 130));
        eq("cadence says jog", Gait.JOG, c(7, 150));
        eq("speed says jog", Gait.JOG, c(8.5, 125));
        eq("run", Gait.RUN, c(12, 170));
        eq("handlebar ride", Gait.CYCLE, c(20, 0));
        eq("slow ride", Gait.CYCLE, c(9, 5));
        eq("pushing the bike: no opinion", Gait.UNKNOWN, c(4, 10));
        eq("car", Gait.VEHICLE, c(60, 0));
        eq("calm in traffic", Gait.VEHICLE, c(35, 0));
        eq("hard ride at 35 stays a ride", Gait.CYCLE,
                Gait.classify(35, 0, -1, 150, HRMAX, LINE));
        eq("steps but too fast to run", Gait.CYCLE, c(25, 160));
        eq("no GPS (treadmill): cadence walk", Gait.WALK, c(-1, 115));
        eq("no GPS, no steps", Gait.UNKNOWN, c(-1, 0));
    }

    private static void jogOrRun() {
        eq("well under the line", Gait.JOG, c(8, 165));
        eq("well over the line", Gait.RUN, c(11, 160));
        int z4 = Training.zoneFloor(4, HRMAX);
        eq("near the line, hard heart: run", Gait.RUN,
                Gait.classify(9.8, 165, -1, z4, HRMAX, LINE));
        eq("near the line, easy heart: jog", Gait.JOG,
                Gait.classify(10.2, 165, -1, z4 - 10, HRMAX, LINE));
        eq("near the line, no strap: by the line", Gait.RUN, c(10.1, 165));
        eq("no GPS, hard heart: run", Gait.RUN,
                Gait.classify(-1, 170, -1, z4 + 5, HRMAX, LINE));
        eq("no GPS, no strap: jog", Gait.JOG, c(-1, 170));
        eq("their own line", Gait.RUN, Gait.classify(9, 165, -1, 0, HRMAX, 8));
    }

    private static void noSteps() {
        // Without the activity permission: speed only.
        eq("slow: walk", Gait.WALK, c(5, -1));
        eq("medium: jog", Gait.JOG, c(8, -1));
        eq("faster: run", Gait.RUN, c(13, -1));
        eq("bike pace", Gait.CYCLE, c(24, -1));
        eq("no speed either", Gait.UNKNOWN, c(-1, -1));
    }

    private static void pocketOnABike() {
        eq("pedalling counted, no bounce", Gait.CYCLE,
                Gait.classify(16, 80, 0.3, 0, HRMAX, LINE));
        // Measured 2026-11-29: a pocket on a bike, and a jog.
        eq("bumpy ride", Gait.CYCLE, Gait.classify(15, 50, 0.86, 0, HRMAX, LINE));
        eq("the jog bounced", Gait.JOG, Gait.classify(9.5, 160, 1.52, 0, HRMAX, LINE));
        eq("a fast jog still bounces", Gait.RUN, Gait.classify(12.5, 165, 1.52, 0, HRMAX, LINE));
        eq("real run bounces", Gait.RUN, Gait.classify(13, 170, 2.0, 0, HRMAX, LINE));
        eq("slow, low bounce: still walking", Gait.WALK,
                Gait.classify(5, 110, 0.3, 0, HRMAX, LINE));
    }

    private static void smoothing() {
        Gait.Tracker t = new Gait.Tracker();
        feed(t, 30, 2, 5.0);                    // 120 spm walking
        eq("walking", Gait.WALK, t.current());
        eq("cadence over the window", 120, t.spm());
        // Jog starts: the 30 s step window and the 20 s hold delay it.
        int changedAt = -1;
        for (int i = 1; i <= 80 && changedAt < 0; i++) {
            if (t.feed(3, 9.0, -1, 0, HRMAX, LINE)) {
                changedAt = i;
            }
        }
        eq("jog after the hold", Gait.JOG, t.current());
        check("not at once", changedAt >= Gait.Tracker.HOLD_S);
        check("within a minute", changedAt > 0 && changedAt <= 60);
        check("dated from when it showed", t.heldFor() >= Gait.Tracker.HOLD_S
                && t.heldFor() <= changedAt);
        // A short burst does not flip it.
        feed(t, 10, 2, 5.0);
        eq("10 s of walking is not a walk", Gait.JOG, t.current());
        // Speeding up into a run reads jog and run by turns (measured 2026-11-29): the change
        // still comes after one hold, dated from when the walk ended.
        Gait.Tracker up = new Gait.Tracker();
        feed(up, 40, 2, 5.0);
        int ranAt = -1;
        for (int i = 1; i <= 60 && ranAt < 0; i++) {
            double kmh = (i / 6) % 2 == 0 ? 9.0 : 13.0;
            if (up.feed(3, kmh, -1, 0, HRMAX, LINE)) {
                ranAt = i;
            }
        }
        check("flickering jog/run still changes within half a minute", ranAt > 0 && ranAt <= 30);
        check("on foot and fast", up.current() == Gait.JOG || up.current() == Gait.RUN);
        check("dated from the end of the walk", up.heldFor() >= Gait.Tracker.HOLD_S);
        // The first label covers the start too.
        Gait.Tracker first = new Gait.Tracker();
        feed(first, 5, 0, -1);                  // no GPS yet, too few seconds for a cadence
        int n = 5;
        while (first.current() == Gait.UNKNOWN && n < 60) {
            first.feed(2, 5.0, -1, 0, HRMAX, LINE);
            n++;
        }
        eq("first label", Gait.WALK, first.current());
        check("not at once: the speed median waits for fixes", n > 6);
        eq("dated from the start", n, first.heldFor());
        // Onto the bike: the longer hold.
        Gait.Tracker b = new Gait.Tracker();
        feed(b, 30, 2, 5.0);
        int switched = -1;
        for (int i = 1; i <= 120 && switched < 0; i++) {
            if (b.feed(0, 18, -1, 0, HRMAX, LINE)) {
                switched = i;
            }
        }
        eq("ride", Gait.CYCLE, b.current());
        check("foot to bike waits longer", switched >= Gait.Tracker.HOLD_SWITCH_S);
        check("the ride is dated back too", b.heldFor() >= Gait.Tracker.HOLD_SWITCH_S);
    }

    private static void unknownKeepsLabel() {
        Gait.Tracker t = new Gait.Tracker();
        feed(t, 30, 3, 9.0);
        eq("jogging", Gait.JOG, t.current());
        feed(t, 60, 0, -1);                     // tunnel: no GPS, no steps counted
        eq("a gap keeps the label", Gait.JOG, t.current());
        eq("but says it does not know", Gait.UNKNOWN, t.raw());
    }

    private static void sportVote() {
        Gait.SportVote v = new Gait.SportVote();
        String got = null;
        for (int i = 0; i < 200 && got == null; i++) {
            got = v.feed("Running", Gait.CYCLE);
        }
        eq("a ride picked as a run", "Cycling", got);
        eq("switches at two minutes", true, v.isSettled());

        Gait.SportVote w = new Gait.SportVote();
        for (int i = 0; i < 700; i++) {
            check("a run that is a run never switches", w.feed("Running", i % 5 == 0
                    ? Gait.WALK : Gait.JOG) == null);
        }
        check("settled", w.isSettled());

        Gait.SportVote h = new Gait.SportVote();
        for (int i = 0; i < 300; i++) {
            check("a hike stays a hike", h.feed("Hiking", Gait.WALK) == null);
        }

        Gait.SportVote g = new Gait.SportVote();
        for (int i = 0; i < 300; i++) {
            check("the gym never switches", g.feed("Gym", Gait.RUN) == null);
        }

        Gait.SportVote mixed = new Gait.SportVote();
        String m = null;
        for (int i = 0; i < 700 && m == null; i++) {
            m = mixed.feed("Walking", i % 2 == 0 ? Gait.WALK : Gait.JOG);   // 50/50
        }
        eq("half and half: leave it", null, m);
        check("and stop asking", mixed.isSettled());

        Gait.SportVote still = new Gait.SportVote();
        String s = null;
        for (int i = 0; i < 1000 && s == null; i++) {
            s = still.feed("Walking", Gait.STILL);
        }
        eq("standing time does not count", false, still.isSettled());

        Gait.SportVote undone = new Gait.SportVote();
        undone.settle();
        eq("settled by hand", null, undone.feed("Running", Gait.CYCLE));
    }

    private static void marks() {
        eq("walk in a run", Boolean.TRUE, Gait.marked("Running", Gait.WALK));
        eq("run in a run", Boolean.FALSE, Gait.marked("Running", Gait.RUN));
        eq("jog in a run", Boolean.FALSE, Gait.marked("Running", Gait.JOG));
        eq("jog in a walk", Boolean.TRUE, Gait.marked("Walking", Gait.JOG));
        eq("walk in a hike", Boolean.FALSE, Gait.marked("Hiking", Gait.WALK));
        eq("still: no say", null, Gait.marked("Running", Gait.STILL));
        eq("ride: no marks", null, Gait.marked("Cycling", Gait.WALK));
        eq("gym: no marks", null, Gait.marked("Gym", Gait.RUN));
    }

    private static void letters() {
        for (int g = Gait.STILL; g <= Gait.VEHICLE; g++) {
            eq("round trip " + g, g, Gait.fromLetter(String.valueOf(Gait.letter(g))));
        }
        eq("unknown writes nothing", (char) 0, Gait.letter(Gait.UNKNOWN));
        eq("empty column", Gait.UNKNOWN, Gait.fromLetter(""));
        eq("junk", Gait.UNKNOWN, Gait.fromLetter("x"));
    }

    /** Warm-up walk 10, then 100 minutes of walking, jogging and running, cool-down walk 10. */
    private static void plannedWalkJogRun() {
        java.util.List<CoachLogic.Step> steps = new java.util.ArrayList<>();
        int[] minutes = {10, 100, 10};
        for (int m : minutes) {
            CoachLogic.Step st = new CoachLogic.Step();
            st.name = "step " + m;
            st.minutes = m;
            steps.add(st);
        }
        CoachLogic.Plan plan = new CoachLogic.Plan();
        plan.sport = "Running";
        plan.steps = steps;
        java.util.List<Training.Sample> samples = new java.util.ArrayList<>();
        double dist = 0;
        int t = 0;
        // the main block: 5 walk, 10 jog, 5 run, five times; a 20 s stop at a crossing mid-jog
        int[] block = new int[100 * 60];
        for (int i = 0; i < block.length; i++) {
            int inRound = (i / 60) % 20;
            block[i] = inRound < 5 ? Gait.WALK : inRound < 15 ? Gait.JOG : Gait.RUN;
        }
        for (int i = 0; i < 20; i++) {
            block[7 * 60 + i] = Gait.STILL;
        }
        int total = 120 * 60;
        for (int i = 0; i <= total; i++) {
            int g = i < 600 || i >= 600 + block.length ? Gait.WALK : block[i - 600];
            Training.Sample x = new Training.Sample();
            x.t = 1000L * t++;
            x.bpm = g == Gait.RUN ? 160 : g == Gait.JOG ? 145 : 110;
            dist += g == Gait.RUN ? 3.3 : g == Gait.JOG ? 2.4 : g == Gait.WALK ? 1.4 : 0;
            x.dist = dist;
            x.gait = g;
            Boolean mark = Gait.marked(plan.sport, g);
            x.walk = mark != null && mark;
            samples.add(x);
        }
        Training.Stats st = new Training.Stats(new Training.Profile(HRMAX, true, 49, 77));
        st.footSport = Gait.footSport(plan.sport);
        for (Training.Sample x : samples) {
            st.add(x);
        }
        java.util.List<long[]> parts = st.parts();
        // The warm-up and the block's first walk are one part; the block ends on a run.
        int walks = 0;
        int jogs = 0;
        int runs = 0;
        for (long[] p : parts) {
            check("every part has its gait", p.length > 7 && Gait.onFoot((int) p[7]));
            walks += p[7] == Gait.WALK ? 1 : 0;
            jogs += p[7] == Gait.JOG ? 1 : 0;
            runs += p[7] == Gait.RUN ? 1 : 0;
        }
        eq("walking parts: 5 in the block (the first joins the warm-up), and the cool-down",
                6, walks);
        eq("jogging parts", 5, jogs);
        eq("running parts", 5, runs);
        eq("a stop at a crossing cuts nothing", 16, parts.size());
        eq("jog in a run is the main effort", Training.Stats.PART_MAIN, (int) parts.get(1)[0]);
        eq("its name", "jogging", CoachLogic.partType(parts.get(1), "Running"));
        eq("a run", "running", CoachLogic.partType(parts.get(2), "Running"));
        eq("old rows keep their names", "walk break",
                CoachLogic.partType(new long[]{1, 60000, 0, 0, 0, 0, 0}, "Running"));

        CoachLogic.StepTracker tracker = new CoachLogic.StepTracker(plan, HRMAX);
        Training.Stats replay = new Training.Stats(new Training.Profile(HRMAX, true, 49, 77));
        replay.footSport = true;
        CoachLogic.addStepGaits(tracker.results, steps, replay, samples);
        long[] warm = tracker.results.get(0).gaitMs;
        long[] main = tracker.results.get(1).gaitMs;
        long[] cool = tracker.results.get(2).gaitMs;
        // The first sample carries no time, so each step starts a second after its sample.
        eq("warm-up: all walking", 599000L, warm[Gait.WALK]);
        eq("main block walking", 25 * 60000L, main[Gait.WALK]);
        eq("main block jogging", 50 * 60000L - 20000, main[Gait.JOG]);
        eq("main block running", 25 * 60000L, main[Gait.RUN]);
        eq("standing", 20000L, main[Gait.STILL]);
        eq("cool-down walking", 600000L, cool[Gait.WALK]);
        java.util.Map<String, Object> mins = CoachLogic.gaitMinutes(main);
        eq("coach sees minutes", 49.7, mins.get("jogging"));
        check("not the 20 s standing", !mins.containsKey("still"));
        eq("nothing detected: no key", null, CoachLogic.gaitMinutes(new long[7]));
    }

    private static void feed(Gait.Tracker t, int seconds, int steps, double kmh) {
        for (int i = 0; i < seconds; i++) {
            t.feed(steps, kmh, -1, 0, HRMAX, LINE);
        }
    }

    private static void check(String name, boolean ok) {
        if (!ok) {
            failures++;
            System.out.println("FAIL " + name);
        }
    }

    private static void eq(String name, Object want, Object got) {
        boolean ok = want == null ? got == null : want.equals(got);
        if (!ok) {
            failures++;
            System.out.println("FAIL " + name + ": want " + want + ", got " + got);
        }
    }
}

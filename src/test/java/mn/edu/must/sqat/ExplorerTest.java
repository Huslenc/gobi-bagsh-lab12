package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Мини bounded model checker: 4 event, гүн 0..5, эхний бохь 0/1/3.
 * Гүнийг 0, 1, 2, ... гэж өсгөн (iterative deepening) БҮХ дарааллыг шалгана,
 * иймд олдсон ЭХНИЙ зөрчил нь хамгийн богино сөрөг жишээ болно.
 */
class ExplorerTest {

    enum Ev { INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL_2 }

    private static final Ev[] EVENTS = Ev.values();
    private static final int MAX_DEPTH = 5;
    private static final int[] INITIALS = {0, 1, 3};

    private static void apply(GumballMachine m, Ev e) {
        switch (e) {
            case INSERT_COIN -> m.insertCoin();
            case EJECT_COIN -> m.ejectCoin();
            case TURN_CRANK -> m.turnCrank();
            case REFILL_2 -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантуудын жагсаалт (зөрчилгүй бол хоосон). */
    private static List<String> violated(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1");
        if (!((m.getState() == State.SOLD_OUT) == (m.getGumballs() == 0))) v.add("I2");
        if (!(m.hasCoin() == (m.getState() == State.READY))) v.add("I3");
        return v;
    }

    /** idx-ийг 4-тын тооллоор задалж, depth урттай дараалал үүсгэнэ (лексикографик дараалал). */
    private static List<Ev> sequence(int depth, int idx) {
        Ev[] seq = new Ev[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = EVENTS[idx % EVENTS.length];
            idx /= EVENTS.length;
        }
        return List.of(seq);
    }

    private static String name(Ev e) {
        return switch (e) {
            case INSERT_COIN -> "insertCoin";
            case EJECT_COIN -> "ejectCoin";
            case TURN_CRANK -> "turnCrank";
            case REFILL_2 -> "refill(2)";
        };
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariantsI1toI3() {
        int total = 0;
        int nonEmpty = 0;
        int violations = 0;
        String shortest = null;
        List<String> perDepth = new ArrayList<>();

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = 1;
            for (int i = 0; i < depth; i++) count *= EVENTS.length;
            int depthChecked = 0;
            int depthViolations = 0;

            for (int initial : INITIALS) {
                for (int idx = 0; idx < count; idx++) {
                    List<Ev> seq = sequence(depth, idx);
                    GumballMachine m = new GumballMachine(initial);
                    List<String> names = new ArrayList<>();
                    for (Ev e : seq) {
                        apply(m, e);
                        names.add(name(e));
                    }
                    total++;
                    depthChecked++;
                    if (depth > 0) nonEmpty++;
                    List<String> bad = violated(m);
                    if (!bad.isEmpty()) {
                        violations++;
                        depthViolations++;
                        if (shortest == null) {
                            shortest = "initial gumballs=" + initial + ", sequence=" + names
                                    + ", violated invariant=" + String.join(",", bad)
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
            perDepth.add("depth " + depth + ": checked=" + depthChecked + ", violating=" + depthViolations);
        }

        System.out.println("=== MODEL CHECKER BEGIN ===");
        System.out.println("Events: insertCoin, ejectCoin, turnCrank, refill(2); depth 0.." + MAX_DEPTH
                + "; initial gumballs 0, 1, 3");
        for (String line : perDepth) System.out.println(line);
        System.out.println("Total sequences checked: " + total);
        System.out.println("Non-empty sequences checked: " + nonEmpty);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: " + (shortest == null ? "none" : shortest));
        System.out.println("=== MODEL CHECKER END ===");

        assertEquals(4095, total, "Not all sequences were checked");
        assertEquals(0, violations,
                "Invariant violated in " + violations + " sequences. Shortest counterexample: " + shortest);
    }
}

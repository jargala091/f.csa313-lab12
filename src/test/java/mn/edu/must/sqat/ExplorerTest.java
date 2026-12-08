package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Mini bounded model checker: every event sequence of length 0..5 from 0, 1, 3 gumballs. */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    static String violatedInvariant(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1 gumballs >= 0";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 hasCoin <=> READY";
        return null;
    }

    @Test
    @DisplayName("Bounded model check: all sequences of depth 0..5 from 0, 1, 3 gumballs keep I1-I3")
    void allSequencesUpToDepth5KeepInvariants() {
        int checked = 0;
        int violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int combos = (int) Math.pow(EVENTS.length, depth);
            int depthViolations = 0;
            for (int init : INITIAL) {
                for (int c = 0; c < combos; c++) {
                    int[] seq = new int[depth];
                    for (int i = depth - 1, x = c; i >= 0; i--, x /= EVENTS.length) {
                        seq[i] = x % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(init);
                    StringBuilder names = new StringBuilder("[");
                    for (int i = 0; i < depth; i++) {
                        apply(m, seq[i]);
                        names.append(i > 0 ? ", " : "").append(EVENTS[seq[i]]);
                    }
                    names.append("]");
                    checked++;

                    String bad = violatedInvariant(m);
                    if (bad != null) {
                        violations++;
                        depthViolations++;
                        if (shortest == null) {
                            shortest = "initial gumballs=" + init + ", sequence=" + names + " -> violates " + bad
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
            System.out.println("depth " + depth + ": checked " + (combos * INITIAL.length)
                    + " sequences, violations " + depthViolations);
        }

        System.out.println("TOTAL checked sequences: " + checked
                + " (without empty sequence: " + (checked - INITIAL.length) + ")");
        System.out.println("TOTAL violating sequences: " + violations);
        System.out.println("SHORTEST counterexample: " + (shortest == null ? "none" : shortest));

        assertEquals(0, violations, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** One test per FSM transition (target state, return value, gumballs, dispensed). */
class GumballMachineTest {

    // ---------- initial transitions ----------

    @Test
    @DisplayName("S1 new(n>0) -> IDLE")
    void s1_new_positive_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("S2 new(n==0) -> SOLD_OUT")
    void s2_new_zero_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // ---------- IDLE ----------

    @Test
    @DisplayName("T1 IDLE + insertCoin -> READY (true)")
    void t01_idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    @DisplayName("T2 IDLE + ejectCoin -> IDLE ignored (false)")
    void t02_idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    @DisplayName("T3 IDLE + turnCrank -> IDLE ignored (false)")
    void t03_idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T4 IDLE + refill(n>0) -> IDLE (true)")
    void t04_idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY ----------

    @Test
    @DisplayName("T5 READY + insertCoin -> READY ignored, extra coin returned (false)")
    void t05_ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    @DisplayName("T6 READY + ejectCoin -> IDLE (true)")
    void t06_ready_ejectCoin_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    @DisplayName("T7 READY + turnCrank [gumballs > 1] -> IDLE (true)")
    void t07_ready_turnCrank_manyLeft_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    @DisplayName("T8 READY + turnCrank [gumballs == 1] -> SOLD_OUT (true)")
    void t08_ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    @DisplayName("T9 READY + refill(n>0) -> READY (true)")
    void t09_ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- SOLD_OUT ----------

    @Test
    @DisplayName("T10 SOLD_OUT + insertCoin -> SOLD_OUT, coin returned (false)")
    void t10_soldOut_insertCoin_returned() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    @DisplayName("T11 SOLD_OUT + ejectCoin -> SOLD_OUT ignored (false)")
    void t11_soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
    }

    @Test
    @DisplayName("T12 SOLD_OUT + turnCrank -> SOLD_OUT ignored (false)")
    void t12_soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    @DisplayName("T13 SOLD_OUT + refill(n>0) -> IDLE (true)")
    void t13_soldOut_refill_toIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---------- refill(n<=0), any state ----------

    @Test
    @DisplayName("R0 any + refill(n<=0) -> unchanged (false)")
    void r0_refill_nonPositive_noChange() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- D1: regression test from the checker counterexample ----------

    @Test
    @DisplayName("REG counterexample new(1), insertCoin, turnCrank -> SOLD_OUT with hasCoin false (I3)")
    void regression_start1_insertCoin_turnCrank_hasCoinCleared() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin(), "I3 violated: hasCoin must be false when state != READY");
    }
}
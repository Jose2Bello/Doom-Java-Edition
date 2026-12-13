package doom.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunStatsTest {

    @Test
    void addScoreIgnoresNonPositiveAmounts() {
        RunStats stats = new RunStats();

        stats.addScore(100);
        stats.addScore(0);
        stats.addScore(-50);

        assertEquals(100, stats.score());
    }

    @Test
    void resetClearsCountersAndIncrementsRunId() {
        RunStats stats = new RunStats();
        stats.addScore(500);
        stats.nextWave();
        stats.addKill();
        stats.scoreSaved(true);

        stats.reset();

        assertEquals(0, stats.score());
        assertEquals(0, stats.wave());
        assertEquals(0, stats.kills());
        assertFalse(stats.scoreSaved());
        assertEquals(1, stats.runId());

        stats.reset();
        assertEquals(2, stats.runId());
    }

    @Test
    void scoreSavedFlagIsStored() {
        RunStats stats = new RunStats();

        stats.scoreSaved(true);

        assertTrue(stats.scoreSaved());
    }
}

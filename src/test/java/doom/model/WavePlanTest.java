package doom.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WavePlanTest {

    @Test
    void firstWaveIsOnlyBrutes() {
        WavePlan plan = WavePlan.forWave(1);

        assertEquals(3, plan.brutes());
        assertEquals(0, plan.shooters());
        assertEquals(3, plan.total());
    }

    @Test
    void shootersAppearFromTheSecondWave() {
        WavePlan plan = WavePlan.forWave(2);

        assertEquals(3, plan.brutes());
        assertEquals(1, plan.shooters());
        assertEquals(4, plan.total());
    }

    @Test
    void wavesGrowAndThenCap() {
        WavePlan ten = WavePlan.forWave(10);
        WavePlan twenty = WavePlan.forWave(20);

        assertEquals(12, ten.total());
        assertEquals(4, ten.shooters());
        assertEquals(18, twenty.total());
        assertEquals(6, twenty.shooters());
        assertTrue(twenty.total() >= ten.total());
    }

    @Test
    void invalidWaveIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> WavePlan.forWave(0));
    }
}

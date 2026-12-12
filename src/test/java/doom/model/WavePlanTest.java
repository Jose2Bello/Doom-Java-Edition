package doom.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WavePlanTest {

    @Test
    void firstWaveIsOnlyBrutes() {
        WavePlan plan = WavePlan.forWave(1);

        assertEquals(2, plan.brutes());
        assertEquals(0, plan.shooters());
        assertEquals(2, plan.total());
    }

    @Test
    void shootersAppearFromTheSecondWave() {
        WavePlan plan = WavePlan.forWave(2);

        assertEquals(2, plan.brutes());
        assertEquals(1, plan.shooters());
        assertEquals(3, plan.total());
    }

    @Test
    void wavesGrowAndThenCap() {
        WavePlan ten = WavePlan.forWave(10);
        WavePlan twenty = WavePlan.forWave(20);

        assertEquals(11, ten.total());
        assertEquals(4, ten.shooters());
        assertEquals(14, twenty.total());
        assertEquals(5, twenty.shooters());
        assertTrue(twenty.total() >= ten.total());
    }

    @Test
    void invalidWaveIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> WavePlan.forWave(0));
    }
}

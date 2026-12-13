package doom.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplodingCatTest {

    @Test
    void exploderHasItsOwnStatsAndScore() {
        Enemy exploder = Enemy.exploder(4f);

        assertEquals(Enemy.Type.EXPLODER, exploder.type());
        assertTrue(exploder.exploder());
        assertEquals(Enemy.EXPLODER_DAMAGE, exploder.damage());
        assertEquals(Enemy.EXPLOSION_RADIUS, exploder.explosionRadius());
        assertEquals(Enemy.EXPLODER_SCORE, exploder.scoreValue());
        assertFalse(exploder.fuseBurning());
    }

    @Test
    void fuseCountsDownAndSignalsTheExplosion() {
        Enemy exploder = Enemy.exploder(4f);

        exploder.igniteFuse();

        assertTrue(exploder.fuseBurning());
        assertEquals(Enemy.State.FUSE, exploder.state());
        assertFalse(exploder.tickFuse(0.5f));
        assertFalse(exploder.tickFuse(0.5f));
        assertTrue(exploder.tickFuse(0.2f));
    }

    @Test
    void ignitingTwiceDoesNotResetTheFuse() {
        Enemy exploder = Enemy.exploder(4f);

        exploder.igniteFuse();
        assertFalse(exploder.tickFuse(1.0f));
        exploder.igniteFuse();

        assertFalse(exploder.tickFuse(0.1f));
        assertTrue(exploder.tickFuse(0.1f));
    }

    @Test
    void killingItBeforeDetonationStillGivesScore() {
        Enemy exploder = Enemy.exploder(4f);

        assertFalse(exploder.receiveDamage(30f));
        assertTrue(exploder.receiveDamage(30f));
        assertTrue(exploder.dead());
        assertEquals(Enemy.EXPLODER_SCORE, exploder.scoreValue());
    }

    @Test
    void explodersJoinFromTheThirdWave() {
        assertEquals(0, WavePlan.explodersFor(1));
        assertEquals(0, WavePlan.explodersFor(2));
        assertEquals(1, WavePlan.explodersFor(3));
        assertEquals(1, WavePlan.explodersFor(5));
        assertEquals(2, WavePlan.explodersFor(6));
        assertEquals(4, WavePlan.explodersFor(20));
        assertThrows(IllegalArgumentException.class, () -> WavePlan.explodersFor(0));
    }
}

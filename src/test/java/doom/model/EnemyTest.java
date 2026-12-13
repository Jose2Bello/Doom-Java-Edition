package doom.model;

import mandarina.math.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyTest {

    @Test
    void bruteDiesAfterFourHits() {
        Enemy brute = Enemy.brute(5);

        assertFalse(brute.receiveDamage(25));
        assertFalse(brute.receiveDamage(25));
        assertFalse(brute.receiveDamage(25));
        assertTrue(brute.receiveDamage(25));
        assertTrue(brute.dead());
        assertEquals(Enemy.BRUTE_SCORE, brute.scoreValue());
    }

    @Test
    void shooterHasLessHealthAndMoreScore() {
        Enemy shooter = Enemy.shooter(4);

        assertTrue(shooter.receiveDamage(50));
        assertTrue(shooter.dead());
        assertEquals(Enemy.SHOOTER_SCORE, shooter.scoreValue());
    }

    @Test
    void attackRespectsCooldown() {
        Enemy brute = Enemy.brute(5);

        assertFalse(brute.attackReady(0.5f));
        assertTrue(brute.attackReady(0.6f));
        assertFalse(brute.attackReady(0.2f));
        assertTrue(brute.attackReady(0.9f));
    }

    @Test
    void deadEnemiesIgnoreFurtherDamage() {
        Enemy brute = Enemy.brute(5);
        brute.receiveDamage(100);

        assertFalse(brute.receiveDamage(100));
    }

    @Test
    void centerRaisesTheGroundPointToTheBody() {
        assertEquals(new Vec3(2, 0.8f, 3), Enemy.center(new Vec3(2, 0, 3)));
        assertEquals(new Vec3(2, 2.8f, 3), Enemy.center(new Vec3(2, 2, 3)));
    }

    @Test
    void groundOfUndoesTheBodyOffset() {
        assertEquals(new Vec3(2, 0, 3), Enemy.groundOf(new Vec3(2, 0.8f, 3)));
        assertEquals(new Vec3(2, 2, 3), Enemy.groundOf(new Vec3(2, 2.8f, 3)));
    }
}

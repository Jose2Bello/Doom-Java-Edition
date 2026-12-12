package doom.model;

import mandarina.math.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    @Test
    void startsWithFullHealth() {
        Player player = new Player(new Vec3(0, 0.9f, 0));

        assertEquals(Player.MAX_HEALTH, player.health());
        assertTrue(player.alive());
        assertEquals(new Vec3(0, 0.9f, 0), player.position());
    }

    @Test
    void damageIsBlockedDuringInvulnerability() {
        Player player = new Player(Vec3.ZERO);

        assertTrue(player.receiveDamage(20));
        assertEquals(80, player.health());
        assertFalse(player.receiveDamage(20));
        assertEquals(80, player.health());

        player.tickInvulnerability(Player.INVULNERABILITY);

        assertTrue(player.receiveDamage(20));
        assertEquals(60, player.health());
    }

    @Test
    void lethalDamageMarksThePlayerAsDead() {
        Player player = new Player(Vec3.ZERO);

        assertTrue(player.receiveDamage(Player.MAX_HEALTH + 10));

        assertEquals(0, player.health());
        assertFalse(player.alive());
    }

    @Test
    void resetRestoresHealthAndSpawn() {
        Player player = new Player(new Vec3(1, 2, 3));
        player.receiveDamage(50);
        player.position(new Vec3(9, 9, 9));
        player.yaw(1f);
        player.pitch(0.5f);

        player.reset();

        assertEquals(Player.MAX_HEALTH, player.health());
        assertTrue(player.alive());
        assertEquals(new Vec3(1, 2, 3), player.position());
        assertEquals(0, player.yaw());
        assertEquals(0, player.pitch());
    }

    @Test
    void resetWithANewSpawnUpdatesTheSpawnPoint() {
        Player player = new Player(Vec3.ZERO);

        player.reset(new Vec3(4, 0.9f, 5));
        player.reset();

        assertEquals(new Vec3(4, 0.9f, 5), player.position());
    }

    @Test
    void nonPositiveDamageIsIgnored() {
        Player player = new Player(Vec3.ZERO);

        assertFalse(player.receiveDamage(0));
        assertFalse(player.receiveDamage(-10));
        assertEquals(Player.MAX_HEALTH, player.health());
    }
}

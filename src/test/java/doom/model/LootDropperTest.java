package doom.model;

import doom.view.Textures;
import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.math.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LootDropperTest {

    @Test
    void noDropWhenRollReachesChance() {
        LootDropper dropper = dropper(0.9f);

        assertTrue(dropper.roll(player()).isEmpty());
    }

    @Test
    void woundedPlayerGetsHealth() {
        Player player = player();
        player.receiveDamage(60f);

        Pickup pickup = dropper(0.0f).roll(player).orElseThrow();

        assertEquals(Pickup.Type.HEALTH, pickup.type());
        assertEquals(25f, pickup.amount(), 0.001f);
    }

    @Test
    void healthyPlayerGetsAmmoWhenBiasFails() {
        Pickup pickup = dropper(0.0f, 0.9f).roll(player()).orElseThrow();

        assertEquals(Pickup.Type.AMMO, pickup.type());
        assertEquals(24f, pickup.amount(), 0.001f);
    }

    @Test
    void healthyPlayerGetsHealthWhenBiasWins() {
        Pickup pickup = dropper(0.0f, 0.1f).roll(player()).orElseThrow();

        assertEquals(Pickup.Type.HEALTH, pickup.type());
    }

    @Test
    void dropSpawnsPickupInWorld() {
        World world = new World();
        Player player = player();
        player.receiveDamage(60f);

        dropper(0.0f).drop(world, new Vec3(1f, 0f, 2f), player);

        List<Entity> pickups = world.query(Pickup.class);
        assertEquals(1, pickups.size());
        assertEquals(Pickup.Type.HEALTH, world.require(pickups.get(0), Pickup.class).type());
    }

    private static Player player() {
        return new Player(new Vec3(0f, 0f, 0f));
    }

    private static LootDropper dropper(float... rolls) {
        return new LootDropper(Textures.healthPack(), Textures.ammoBox(),
                new FixedRandom(rolls));
    }

    /** Devuelve los valores indicados en orden y repite el último al agotarse. */
    private static final class FixedRandom extends Random {

        private final float[] values;
        private int index;

        private FixedRandom(float... values) {
            this.values = values;
        }

        @Override
        public float nextFloat() {
            float value = values[Math.min(index, values.length - 1)];
            index++;
            return value;
        }
    }
}

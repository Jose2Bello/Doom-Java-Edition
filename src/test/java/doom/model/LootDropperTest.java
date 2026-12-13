package doom.model;

import doom.view.Textures;
import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.math.Transform;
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

        assertTrue(dropper.roll(player(), weapon()).isEmpty());
    }

    @Test
    void woundedPlayerGetsHealth() {
        Player player = player();
        player.receiveDamage(60f);

        Pickup pickup = dropper(0.0f).roll(player, weapon()).orElseThrow();

        assertEquals(Pickup.Type.HEALTH, pickup.type());
        assertEquals(25f, pickup.amount(), 0.001f);
    }

    @Test
    void healthyPlayerGetsAmmoWhenBiasFails() {
        Pickup pickup = dropper(0.0f, 0.9f).roll(player(), weapon()).orElseThrow();

        assertEquals(Pickup.Type.AMMO, pickup.type());
        assertEquals(30f, pickup.amount(), 0.001f);
    }

    @Test
    void healthyPlayerGetsHealthWhenBiasWins() {
        Pickup pickup = dropper(0.0f, 0.1f).roll(player(), weapon()).orElseThrow();

        assertEquals(Pickup.Type.HEALTH, pickup.type());
    }

    @Test
    void lowAmmoForcesAmmoEvenIfTheDropRollFails() {
        Weapon weapon = new Weapon(70f, 0.8f, 30f, 1, 1f, 0);
        weapon.fire();

        Pickup pickup = dropper(0.99f).roll(player(), weapon).orElseThrow();

        assertEquals(Pickup.Type.AMMO, pickup.type());
    }

    @Test
    void pityForcesAmmoAfterSeveralKillsWithoutAmmo() {
        LootDropper dropper = dropper(0.0f, 0.1f);
        Player player = player();
        Weapon weapon = weapon();

        for (int kill = 1; kill < LootDropper.PITY_KILLS; kill++) {
            assertEquals(Pickup.Type.HEALTH,
                    dropper.roll(player, weapon).orElseThrow().type());
        }

        assertEquals(Pickup.Type.AMMO,
                dropper.roll(player, weapon).orElseThrow().type());
    }

    @Test
    void criticalHealthWinsOverAmmoPriority() {
        LootDropper dropper = dropper(0.0f, 0.0f);
        Player player = player();
        player.receiveDamage(70f);
        Weapon weapon = weapon();

        for (int kill = 0; kill < LootDropper.PITY_KILLS; kill++) {
            assertEquals(Pickup.Type.HEALTH,
                    dropper.roll(player, weapon).orElseThrow().type());
        }
    }

    @Test
    void dropSpawnsPickupInWorld() {
        World world = new World();
        Player player = player();
        player.receiveDamage(60f);

        dropper(0.0f).drop(world, new Vec3(1f, 0f, 2f), player, weapon());

        List<Entity> pickups = world.query(Pickup.class);
        assertEquals(1, pickups.size());
        assertEquals(Pickup.Type.HEALTH, world.require(pickups.get(0), Pickup.class).type());
        assertEquals(0.45f, world.require(pickups.get(0), Transform.class).position.y(), 0.001f);
    }

    @Test
    void droppedPickupKeepsTheHeightOfItsFloor() {
        World world = new World();
        Player player = player();
        player.receiveDamage(60f);

        dropper(0.0f).drop(world, new Vec3(1f, 2f, 2f), player, weapon());

        Entity entity = world.query(Pickup.class).get(0);
        assertEquals(2.45f, world.require(entity, Transform.class).position.y(), 0.001f);
        assertEquals(2.45f, world.require(entity, Pickup.class).baseY(), 0.001f);
    }

    private static Player player() {
        return new Player(new Vec3(0f, 0f, 0f));
    }

    private static Weapon weapon() {
        return new Weapon();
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

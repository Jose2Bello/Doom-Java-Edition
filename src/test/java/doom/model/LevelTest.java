package doom.model;

import mandarina.collision.BoxCollider;
import mandarina.ecs.World;
import mandarina.math.Vec3;
import mandarina.render.MeshRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelTest {

    @Test
    void buildsTheFoundryArena() {
        Level level = new Level();
        World world = new World();

        Vec3 spawn = level.build(world);

        assertEquals(new Vec3(0f, 0.9f, 3f), spawn);
        assertEquals(Math.PI, level.spawnYaw(), 0.001);
        assertEquals(8, level.gates().size());
        assertEquals(4, level.ramps().size());
        assertEquals(8, level.bruteSpawns().size());
        assertEquals(8, level.shooterSpawns().size());
        assertFalse(world.query(MeshRenderer.class).isEmpty());
        assertTrue(world.query(BoxCollider.class).size() > 50);
    }

    @Test
    void everyGateSpawnsOnTheUpperWalkway() {
        Level level = new Level();
        level.build(new World());

        for (SpawnGate gate : level.gates()) {
            assertEquals(2f, gate.spawn().y(), 0.001f);
            assertEquals(2f, gate.portal().y() - 1.8f, 0.001f);
        }
    }

    @Test
    void everyRampGoesFromTheCourtyardToTheWalkway() {
        Level level = new Level();
        level.build(new World());

        for (RampPath ramp : level.ramps()) {
            assertEquals(0f, ramp.bottom().y(), 0.001f);
            assertEquals(2f, ramp.top().y(), 0.001f);
        }
    }

    @Test
    void rebuildingDoesNotDuplicateSpawns() {
        Level level = new Level();

        level.build(new World());
        level.build(new World());

        assertEquals(8, level.gates().size());
        assertEquals(4, level.ramps().size());
        assertEquals(8, level.bruteSpawns().size());
    }
}

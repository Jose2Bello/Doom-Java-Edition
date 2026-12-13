package doom.model;

import mandarina.collision.Aabb;
import mandarina.collision.CollisionWorld;
import mandarina.collision.MoveResult;
import mandarina.collision.MoveSettings;
import mandarina.ecs.World;
import mandarina.math.Mat4;
import mandarina.math.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelCollisionTest {

    private static final Aabb BODY = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.3f, 0.9f, 0.3f));
    private static final MoveSettings MOVE = MoveSettings.builder()
            .maxSubstep(0.2f)
            .stepHeight(0.35f)
            .layerMask(CollisionLayers.WORLD)
            .build();

    @Test
    void thePlayerCanWalkUpTheNorthRamp() {
        Level level = new Level();
        World world = new World();
        level.build(world);
        CollisionWorld collision = new CollisionWorld(world);
        collision.rebuild();

        Vec3 position = new Vec3(0f, 0.9f, 3f);
        float verticalVelocity = 0f;
        float dt = 1f / 60f;
        float maxStep = 0f;

        for (int step = 0; step < 400; step++) {
            verticalVelocity -= 22f * dt;
            Vec3 delta = new Vec3(0f, verticalVelocity * dt, -5.5f * dt);
            MoveResult result = collision.move(Mat4.translation(position), BODY, delta, MOVE);
            maxStep = Math.max(maxStep, Math.abs(result.translation().y()));
            position = position.add(result.translation());
            if (result.grounded() && verticalVelocity < 0f) {
                verticalVelocity = 0f;
            }
        }

        assertTrue(position.y() > 2.8f,
                "El jugador debería haber llegado a la pasarela, y está en y=" + position.y());
        assertTrue(position.z() < -12f,
                "El jugador debería haber avanzado por el anillo, z=" + position.z());
        assertTrue(maxStep < 0.08f,
                "La rampa debe ser continua; salto vertical de " + maxStep + " m");
    }

    @Test
    void everyGateSpawnRestsOnTheUpperWalkway() {
        Level level = new Level();
        World world = new World();
        level.build(world);
        CollisionWorld collision = new CollisionWorld(world);
        collision.rebuild();

        Aabb enemyBody = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.4f, 0.8f, 0.4f));
        for (SpawnGate gate : level.gates()) {
            Vec3 position = Enemy.center(gate.spawn());
            float verticalVelocity = 0f;
            for (int step = 0; step < 30; step++) {
                verticalVelocity -= 22f * (1f / 60f);
                MoveResult result = collision.move(Mat4.translation(position), enemyBody,
                        new Vec3(0f, verticalVelocity * (1f / 60f), 0f), MOVE);
                position = position.add(result.translation());
                if (result.grounded()) {
                    verticalVelocity = 0f;
                }
            }
            assertTrue(position.y() > 2.7f,
                    "El portón " + gate.name() + " deja al enemigo en y=" + position.y());
            assertTrue(position.y() < 2.9f,
                    "El portón " + gate.name() + " deja al enemigo en y=" + position.y());
        }
    }
}

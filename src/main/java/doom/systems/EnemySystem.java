package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Audio;
import doom.model.CollisionLayers;
import doom.model.Enemy;
import doom.model.Player;
import doom.model.Projectile;
import mandarina.collision.Aabb;
import mandarina.collision.CollisionWorld;
import mandarina.collision.MoveResult;
import mandarina.collision.MoveSettings;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.Entity;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Mat4;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.BillboardMode;
import mandarina.render.Sprite;
import mandarina.render.TextureData;

import java.util.Optional;

/**
 * Persecución y ataque de los enemigos.
 *
 * <ul>
 *   <li>El bruto persigue y golpea al tocarse.</li>
 *   <li>El tirador mantiene la distancia y dispara si tiene línea de visión.</li>
 * </ul>
 */
@EngineModule(id = "enemies", priority = 920, autoInstall = false)
public final class EnemySystem implements EntitySystem {

    private static final Aabb BODY = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.4f, 0.8f, 0.4f));
    private static final MoveSettings MOVE = MoveSettings.builder()
            .maxSubstep(0.2f)
            .layerMask(CollisionLayers.WORLD)
            .build();

    private static final float MIN_DISTANCE = 3f;
    private static final float MAX_DISTANCE = 8f;
    private static final float PROJECTILE_SPEED = 11f;
    private static final float PROJECTILE_LIFE = 3f;

    private final TextureData projectileTexture;

    private CollisionWorld collision;
    private Player player;
    private GameSession session;
    private Audio audio;

    /**
     * @param projectileTexture sprite de los proyectiles
     */
    public EnemySystem(TextureData projectileTexture) {
        this.projectileTexture = projectileTexture;
    }

    @Override
    public void onStart(EngineServices services) {
        collision = services.require(CollisionWorld.class, "enemies");
        player = services.require(Player.class, "enemies");
        session = services.require(GameSession.class, "enemies");
        audio = services.find(Audio.class).orElse(null);
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }
        float dt = (float) step.deltaSeconds();
        Vec3 target = player.position();

        for (Entity entity : world.query(Transform.class, Enemy.class)) {
            Transform transform = world.require(entity, Transform.class);
            Enemy enemy = world.require(entity, Enemy.class);

            if (enemy.dead()) {
                world.destroy(entity);
                continue;
            }

            Vec3 toward = new Vec3(
                    target.x() - transform.position.x(),
                    0f,
                    target.z() - transform.position.z());
            float distance = toward.length();
            if (distance < 0.001f) {
                continue;
            }
            Vec3 direction = toward.normalize();

            if (enemy.type() == Enemy.Type.SHOOTER) {
                updateShooter(world, transform, enemy, direction, distance, dt);
            } else {
                updateBrute(transform, enemy, direction, distance, dt);
            }
        }
    }

    private void updateBrute(Transform transform, Enemy enemy, Vec3 direction,
                             float distance, float dt) {
        if (distance < enemy.range()) {
            enemy.state(Enemy.State.ATTACK);
            if (enemy.attackReady(dt)) {
                damagePlayer(enemy.damage());
            }
            return;
        }

        enemy.state(Enemy.State.CHASE);
        move(transform, direction, enemy.speed() * dt);
    }

    private void updateShooter(World world, Transform transform, Enemy enemy,
                               Vec3 direction, float distance, float dt) {
        boolean vision = hasVision(transform.position, player.position(), distance);

        if (distance < MIN_DISTANCE) {
            enemy.state(Enemy.State.CHASE);
            move(transform, direction.negate(), enemy.speed() * dt);
            return;
        }

        if (distance > MAX_DISTANCE || !vision) {
            enemy.state(Enemy.State.CHASE);
            move(transform, direction, enemy.speed() * dt);
            return;
        }

        enemy.state(Enemy.State.ATTACK);
        if (enemy.attackReady(dt)) {
            fire(world, transform.position, direction, enemy.damage());
        }
    }

    private boolean hasVision(Vec3 from, Vec3 to, float distance) {
        Vec3 eye = new Vec3(from.x(), 1f, from.z());
        Vec3 destination = new Vec3(to.x(), 1f, to.z());
        Vec3 delta = destination.sub(eye);
        if (delta.lengthSquared() < 0.0001f) {
            return true;
        }
        Optional<?> hit = collision.raycast(
                eye, delta.normalize(), Math.max(0.1f, distance - 0.4f),
                CollisionLayers.WORLD);
        return hit.isEmpty();
    }

    private void fire(World world, Vec3 origin, Vec3 direction, float damage) {
        Entity entity = world.create();
        Vec3 start = new Vec3(
                origin.x() + direction.x() * 0.6f,
                1f,
                origin.z() + direction.z() * 0.6f);

        world.add(entity, new Transform(start));
        world.add(entity, new Sprite(projectileTexture, 0.35f, 0.35f, Vec3.ONE, 1,
                BillboardMode.FACING_CAMERA));
        world.add(entity, new Projectile(direction, PROJECTILE_SPEED, damage, PROJECTILE_LIFE));
    }

    private void move(Transform transform, Vec3 direction, float distance) {
        MoveResult result = collision.move(
                Mat4.translation(transform.position), BODY,
                direction.scale(distance), MOVE);
        transform.position = transform.position.add(result.translation());
    }

    private void damagePlayer(float amount) {
        if (player.receiveDamage(amount)) {
            session.flashDamage(0.3f);
            if (audio != null) {
                audio.play(Audio.Sound.HURT);
            }
        }
    }
}

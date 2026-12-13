package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Audio;
import doom.model.Player;
import doom.model.Projectile;
import mandarina.collision.CollisionWorld;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.Entity;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;

/**
 * Mueve los proyectiles enemigos y resuelve sus impactos.
 *
 * <p>Si el proyectil choca con una pared desaparece; si alcanza al jugador le
 * aplica daño. También expira por tiempo para no acumular entidades.</p>
 */
@EngineModule(id = "projectiles", priority = 925, autoInstall = false)
public final class ProjectileSystem implements EntitySystem {

    private static final int WORLD_LAYER = 1;
    private static final float HIT_RADIUS = 0.7f;

    private CollisionWorld collision;
    private Player player;
    private GameSession session;
    private Audio audio;

    @Override
    public void onStart(EngineServices services) {
        collision = services.require(CollisionWorld.class, "projectiles");
        player = services.require(Player.class, "projectiles");
        session = services.require(GameSession.class, "projectiles");
        audio = services.find(Audio.class).orElse(null);
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }
        float dt = (float) step.deltaSeconds();
        Vec3 target = player.position();

        for (Entity entity : world.query(Transform.class, Projectile.class)) {
            Transform transform = world.require(entity, Transform.class);
            Projectile projectile = world.require(entity, Projectile.class);

            projectile.consume(dt);
            if (projectile.expired()) {
                world.destroy(entity);
                continue;
            }

            Vec3 direction = projectile.direction();
            float advance = projectile.speed() * dt;

            if (collision.raycast(transform.position, direction, advance + 0.2f, WORLD_LAYER)
                    .isPresent()) {
                world.destroy(entity);
                continue;
            }

            Vec3 next = transform.position.add(direction.scale(advance));
            transform.position = next;

            float dx = next.x() - target.x();
            float dz = next.z() - target.z();
            float dy = next.y() - (target.y() + 0.2f);
            if (dx * dx + dy * dy + dz * dz <= HIT_RADIUS * HIT_RADIUS) {
                if (player.receiveDamage(projectile.damage())) {
                    session.flashDamage(0.3f);
                    if (audio != null) {
                        audio.play(Audio.Sound.HURT);
                    }
                }
                world.destroy(entity);
            }
        }
    }
}

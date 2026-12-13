package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.Pickup;
import doom.model.Player;
import doom.model.Weapon;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FixedStep;
import mandarina.core.StepContext;
import mandarina.ecs.Entity;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;

/**
 * Recogida de botiquines y cajas de munición.
 *
 * <p>Los recogibles flotan con un movimiento suave y desaparecen al acercarse el
 * jugador. La vida se limita al máximo y la munición pasa a la reserva del
 * arma.</p>
 */
@EngineModule(id = "pickups", priority = 928, autoInstall = false)
public final class PickupSystem implements EntitySystem {

    private static final float RADIUS = 0.95f;

    private Player player;
    private Weapon weapon;
    private GameSession session;
    private SoundPlayer sounds;
    private float elapsed;

    @Override
    public void onStart(EngineServices services) {
        player = services.require(Player.class, "pickups");
        weapon = services.require(Weapon.class, "pickups");
        session = services.require(GameSession.class, "pickups");
        sounds = services.require(SoundPlayer.class, "pickups");
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }

        float dt = (float) step.deltaSeconds();
        elapsed += dt;
        Vec3 target = player.position();

        for (Entity entity : world.query(Transform.class, Pickup.class)) {
            Transform transform = world.require(entity, Transform.class);
            Pickup pickup = world.require(entity, Pickup.class);

            transform.position = new Vec3(
                    transform.position.x(),
                    pickup.baseY() + (float) Math.sin(elapsed * 3f + transform.position.x()) * 0.07f,
                    transform.position.z());

            float dx = transform.position.x() - target.x();
            float dz = transform.position.z() - target.z();
            float dy = transform.position.y() - (target.y() - 0.45f);
            if (Math.abs(dy) > 1.2f || dx * dx + dz * dz > RADIUS * RADIUS) {
                continue;
            }

            boolean used;
            if (pickup.type() == Pickup.Type.HEALTH) {
                used = player.heal(pickup.amount());
            } else {
                used = weapon.addAmmo((int) pickup.amount());
            }

            if (used) {
                world.destroy(entity);
                sounds.play(Sound.PICKUP);
            }
        }
    }
}

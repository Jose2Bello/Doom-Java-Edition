package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Audio;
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
 * Recogida de botiquines y cajas de municion.
 *
 * <p>Los recogibles flotan con un movimiento suave y desaparecen al acercarse el
 * jugador. La vida se limita al maximo y la municion pasa a la reserva del
 * arma.</p>
 */
@EngineModule(id = "pickups", priority = 928, autoInstall = false)
public final class PickupSystem implements EntitySystem {

    private static final float RADIO = 0.95f;

    private Player player;
    private Weapon weapon;
    private GameSession session;
    private Audio audio;
    private float tiempo;

    @Override
    public void onStart(EngineServices services) {
        player = services.require(Player.class, "pickups");
        weapon = services.require(Weapon.class, "pickups");
        session = services.require(GameSession.class, "pickups");
        audio = services.find(Audio.class).orElse(null);
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }

        float dt = (float) step.deltaSeconds();
        tiempo += dt;
        Vec3 objetivo = player.position();

        for (Entity entidad : world.query(Transform.class, Pickup.class)) {
            Transform transform = world.require(entidad, Transform.class);
            Pickup pickup = world.require(entidad, Pickup.class);

            transform.position = new Vec3(
                    transform.position.x(),
                    0.45f + (float) Math.sin(tiempo * 3f + transform.position.x()) * 0.07f,
                    transform.position.z());

            float dx = transform.position.x() - objetivo.x();
            float dz = transform.position.z() - objetivo.z();
            if (dx * dx + dz * dz > RADIO * RADIO) {
                continue;
            }

            boolean usado;
            if (pickup.tipo() == Pickup.Tipo.VIDA) {
                usado = player.heal(pickup.cantidad());
            } else {
                usado = weapon.addReserve((int) pickup.cantidad());
            }

            if (usado) {
                world.destroy(entidad);
                if (audio != null) {
                    audio.play(Audio.Sound.PICKUP);
                }
            }
        }
    }
}

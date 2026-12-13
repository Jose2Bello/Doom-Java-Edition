package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.model.CollisionLayers;
import doom.model.Player;
import mandarina.collision.Aabb;
import mandarina.collision.CollisionWorld;
import mandarina.collision.MoveResult;
import mandarina.collision.MoveSettings;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FixedStep;
import mandarina.core.StepContext;
import mandarina.input.Input;
import mandarina.math.Mat4;
import mandarina.math.Vec3;

/**
 * Movimiento del jugador relativo a la mirada y con colisión.
 *
 * <p>La mirada se actualiza en {@link PlayerLookSystem} a frecuencia de frame;
 * aquí solo se resuelve el desplazamiento a paso fijo para que la física sea
 * determinista.</p>
 */
@EngineModule(id = "player", priority = 900, autoInstall = false)
public final class PlayerSystem implements FixedStep {

    private static final float SPEED = 5.5f;
    private static final float GRAVITY = -22f;
    private static final float JUMP_IMPULSE = 7f;

    private static final Aabb BODY = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.3f, 0.9f, 0.3f));
    private static final MoveSettings MOVE = MoveSettings.builder()
            .maxSubstep(0.2f)
            .stepHeight(0.35f)
            .layerMask(CollisionLayers.WORLD)
            .build();

    private Player player;
    private Input input;
    private CollisionWorld collision;
    private GameSession session;

    @Override
    public void onStart(EngineServices services) {
        player = services.require(Player.class, "player");
        input = services.require(Input.class, "player");
        collision = services.require(CollisionWorld.class, "player");
        session = services.require(GameSession.class, "player");
    }

    @Override
    public void onStop() {
        if (input != null) {
            input.setCursorCaptured(false);
        }
    }

    @Override
    public void onFixedStep(StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }
        float dt = (float) step.deltaSeconds();
        player.tickInvulnerability(dt);

        float forward = input.axis("back", "forward");
        float right = input.axis("left", "right");

        Vec3 heading = new Vec3((float) Math.sin(player.yaw()), 0f, (float) Math.cos(player.yaw()));
        // La derecha de pantalla es -X cuando se mira hacia +Z; sin este signo
        // las teclas de desplazamiento lateral quedan invertidas.
        Vec3 side = new Vec3((float) -Math.cos(player.yaw()), 0f, (float) Math.sin(player.yaw()));
        Vec3 wish = heading.scale(forward).add(side.scale(right));
        if (wish.lengthSquared() > 1f) {
            wish = wish.normalize();
        }

        if (player.grounded() && input.wasPressed("jump")) {
            player.verticalVelocity(JUMP_IMPULSE);
            player.grounded(false);
        }
        // Sin gravedad sobre una rampa quieto: al proyectar la caída contra la
        // pendiente el cuerpo se deslizaría lentamente hacia abajo.
        if (!player.grounded() || wish.lengthSquared() > 0f) {
            player.verticalVelocity(player.verticalVelocity() + GRAVITY * dt);
        }

        Vec3 delta = new Vec3(
                wish.x() * SPEED * dt,
                player.verticalVelocity() * dt,
                wish.z() * SPEED * dt);

        MoveResult result = collision.move(
                Mat4.translation(player.position()), BODY, delta, MOVE);

        Vec3 movement = result.translation();
        player.position(player.position().add(movement));

        if (result.grounded() && player.verticalVelocity() < 0f) {
            player.verticalVelocity(0f);
        }
        player.grounded(result.grounded());
    }
}

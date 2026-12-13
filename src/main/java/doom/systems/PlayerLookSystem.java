package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.model.Player;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.input.Input;
import mandarina.math.Vec3;
import mandarina.render.Camera;

/**
 * Mirada del jugador con el ratón y actualización de la cámara.
 *
 * <p>Va antes que {@link WeaponSystem} en la fase libre para que el disparo use
 * la orientación de este frame.</p>
 */
@EngineModule(id = "player-look", priority = 890, autoInstall = false)
public final class PlayerLookSystem implements FreeStep {

    private static final float SENSITIVITY = 0.0025f;
    private static final float PITCH_MAX = 1.4f;
    private static final float EYE_HEIGHT = 0.7f;

    private Player player;
    private Camera camera;
    private Input input;
    private GameSession session;

    @Override
    public void onStart(EngineServices services) {
        player = services.require(Player.class, "player-look");
        camera = services.require(Camera.class, "player-look");
        input = services.require(Input.class, "player-look");
        session = services.require(GameSession.class, "player-look");
        applyCamera();
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (session.state() == GameState.PLAYING && player.alive()) {
            // El eje X de la camara esta invertido respecto al raton: girar el
            // cursor a la derecha debe girar la vista a la derecha.
            float yaw = player.yaw() - input.mouseDeltaX() * SENSITIVITY;
            float pitch = clamp(player.pitch() - input.mouseDeltaY() * SENSITIVITY);
            player.yaw(yaw);
            player.pitch(pitch);
        }
        applyCamera();
    }

    private void applyCamera() {
        Vec3 eye = player.position().add(new Vec3(0f, EYE_HEIGHT, 0f));
        Vec3 direction = new Vec3(
                (float) (Math.sin(player.yaw()) * Math.cos(player.pitch())),
                (float) Math.sin(player.pitch()),
                (float) (Math.cos(player.yaw()) * Math.cos(player.pitch())));
        camera.lookAt(eye, eye.add(direction));
    }

    private static float clamp(float value) {
        return Math.max(-PITCH_MAX, Math.min(PITCH_MAX, value));
    }
}

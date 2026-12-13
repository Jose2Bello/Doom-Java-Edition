package doom.view;

import doom.app.GameSession;
import doom.app.GameState;
import doom.model.Weapon;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.math.Vec4;
import mandarina.render.Anchor;
import mandarina.render.TextureData;
import mandarina.render.Ui;
import mandarina.render.UiLayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Dibuja la escopeta en primera persona.
 *
 * <p>La hoja de sprites tiene diez fotogramas de 128x144 en una fila. El
 * fotograma se elige según el estado del arma: reposo, disparo o recarga. La
 * escopeta se ancla justo encima de la barra de estado y escala con el frame
 * 4:3.</p>
 */
@EngineModule(id = "shotgun-view", priority = 988, autoInstall = false)
public final class ShotgunView implements FreeStep {

    private static final int FRAME_WIDTH = 128;
    private static final int FRAME_HEIGHT = 144;
    private static final float BASE_SCALE = 2.2f;

    private static final int[] FIRE_SEQUENCE = {1, 2, 3, 4, 5, 6, 0};
    private static final int[] RELOAD_SEQUENCE = {7, 8, 9, 4, 5, 6, 0};

    private final List<TextureData> frames = new ArrayList<>();
    private final Supplier<TextureData> sheet;
    private final Vec4 tint = new Vec4(1f, 1f, 1f, 1f);

    private Ui ui;
    private Weapon weapon;
    private GameSession session;
    private ArcadeViewport viewport;

    /**
     * Carga la hoja de sprites en {@link #onStart}, después de que exista la
     * ventana. Así la inicialización de ImageIO/AWT queda separada de la
     * creación de la ventana.
     *
     * @param sheet suministrador de la hoja de sprites
     */
    public ShotgunView(Supplier<TextureData> sheet) {
        this.sheet = Objects.requireNonNull(sheet, "sheet");
    }

    @Override
    public void onStart(EngineServices services) {
        frames.addAll(split(sheet.get()));
        ui = services.require(Ui.class, "shotgun-view");
        weapon = services.require(Weapon.class, "shotgun-view");
        session = services.require(GameSession.class, "shotgun-view");
        viewport = services.require(ArcadeViewport.class, "shotgun-view");
    }

    @Override
    public void onFrame(FrameContext frame) {
        GameState state = session.state();
        if (state != GameState.PLAYING && state != GameState.PAUSED) {
            return;
        }
        if (!viewport.ready() || frames.isEmpty()) {
            return;
        }

        TextureData current;
        if (weapon.reloading()) {
            current = frames.get(index(RELOAD_SEQUENCE, weapon.reloadProgress()));
        } else if (weapon.firing()) {
            current = frames.get(index(FIRE_SEQUENCE, weapon.fireAnimProgress()));
        } else {
            current = frames.get(0);
        }

        float scale = BASE_SCALE * viewport.scale();
        float bottomOffset = -(viewport.frameY() + viewport.hudHeight());
        ui.layer(UiLayer.HUD);
        ui.image(current, Anchor.BOTTOM_CENTER, 0f, bottomOffset,
                FRAME_WIDTH * scale, FRAME_HEIGHT * scale, tint);
        ui.layer(UiLayer.DEFAULT);
    }

    private static int index(int[] sequence, float progress) {
        int position = (int) (Math.max(0f, Math.min(0.999f, progress)) * sequence.length);
        return sequence[Math.min(sequence.length - 1, position)];
    }

    private static List<TextureData> split(TextureData sheet) {
        int columns = Math.max(1, sheet.width() / FRAME_WIDTH);
        List<TextureData> result = new ArrayList<>(columns);
        byte[] origin = sheet.rgba();

        for (int column = 0; column < columns; column++) {
            byte[] target = new byte[FRAME_WIDTH * FRAME_HEIGHT * 4];
            for (int y = 0; y < FRAME_HEIGHT; y++) {
                int from = (y * sheet.width() + column * FRAME_WIDTH) * 4;
                System.arraycopy(origin, from, target, y * FRAME_WIDTH * 4,
                        FRAME_WIDTH * 4);
            }
            result.add(new TextureData(FRAME_WIDTH, FRAME_HEIGHT, target));
        }

        return result;
    }
}

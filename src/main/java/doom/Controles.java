package doom;

import mandarina.core.EngineControl;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.input.Input;

/**
 * Acciones globales del juego.
 *
 * <p>Por ahora solo cierra la ventana con la accion {@code quit}. El mapa de
 * acciones se define en {@link Main}.</p>
 */
@EngineModule(id = "controles", priority = 950, autoInstall = false)
public final class Controles implements FreeStep {

    private Input input;
    private EngineControl control;

    @Override
    public void onStart(EngineServices services) {
        input = services.require(Input.class, "controles");
        control = services.require(EngineControl.class, "controles");
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (input.wasPressed("quit")) {
            control.requestShutdown();
        }
    }
}

package doom.view;

import mandarina.core.EngineLog;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.render.Window;
import org.lwjgl.glfw.GLFW;

/**
 * Mantiene el {@link ArcadeViewport} sincronizado con la ventana.
 *
 * <p>Corre en la prioridad 930, antes de la máquina de estados y de los layouts,
 * y fija el tamaño mínimo para que el frame 4:3 siga siendo legible. La ventana
 * se puede redimensionar libremente: el contenido se recentra y las bandas
 * negras aparecen a los lados o arriba/abajo.</p>
 */
@EngineModule(id = "arcade-viewport", priority = 930, autoInstall = false)
public final class ArcadeViewportModule implements FreeStep {

    private static final int MIN_WIDTH = 800;
    private static final int MIN_HEIGHT = 600;

    private Window window;
    private ArcadeViewport viewport;

    @Override
    public void onStart(EngineServices services) {
        window = services.require(Window.class, "arcade-viewport");
        viewport = new ArcadeViewport();
        services.register(ArcadeViewport.class, viewport);
        viewport.update(window.width(), window.height());

        window.setTitle("DOOM JAVA EDITION");
        try {
            GLFW.glfwSetWindowSizeLimits(window.handle(), MIN_WIDTH, MIN_HEIGHT,
                    GLFW.GLFW_DONT_CARE, GLFW.GLFW_DONT_CARE);
        } catch (RuntimeException e) {
            EngineLog.warn("arcade-viewport", "no se pudieron fijar los límites de ventana");
        }
    }

    @Override
    public void onFrame(FrameContext frame) {
        viewport.update(window.width(), window.height());
    }
}

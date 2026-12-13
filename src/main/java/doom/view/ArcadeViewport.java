package doom.view;

import mandarina.render.UiRect;

/**
 * Área de juego 4:3 centrada dentro de la ventana.
 *
 * <p>La ventana puede tener cualquier proporción: si es más ancha que 4:3 se
 * añaden bandas verticales a los lados, y si es más alta se añaden bandas
 * horizontales. El resto de la vista (HUD, menús, arma y CRT) trabaja siempre
 * con este rectángulo, no con el tamaño bruto de la ventana.</p>
 */
public final class ArcadeViewport {

    /** Proporción clásica de Doom: ancho / alto. */
    public static final float ASPECT = 4f / 3f;

    /** Resolución de referencia usada para escalar textos y márgenes. */
    public static final float BASE_WIDTH = 1024f;

    /** Resolución de referencia usada para escalar textos y márgenes. */
    public static final float BASE_HEIGHT = 768f;

    /** Fracción del alto del frame que ocupa la barra de estado. */
    public static final float HUD_FRACTION = 0.17f;

    private float windowWidth;
    private float windowHeight;
    private UiRect frame = new UiRect(0f, 0f, 0f, 0f);
    private float scale = 1f;

    /**
     * Recalcula el frame 4:3 a partir del tamaño de la ventana.
     *
     * @param windowWidth  ancho de la ventana en píxeles
     * @param windowHeight alto de la ventana en píxeles
     */
    public void update(int windowWidth, int windowHeight) {
        if (windowWidth <= 0 || windowHeight <= 0) {
            return;
        }
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;

        float width;
        float height;
        if ((float) windowWidth / windowHeight > ASPECT) {
            height = windowHeight;
            width = height * ASPECT;
        } else {
            width = windowWidth;
            height = width / ASPECT;
        }

        float x = (windowWidth - width) * 0.5f;
        float y = (windowHeight - height) * 0.5f;
        frame = new UiRect(x, y, width, height);
        scale = height / BASE_HEIGHT;
    }

    /** @return ancho de la ventana */
    public float windowWidth() {
        return windowWidth;
    }

    /** @return alto de la ventana */
    public float windowHeight() {
        return windowHeight;
    }

    /** @return rectángulo 4:3 centrado */
    public UiRect frame() {
        return frame;
    }

    /** @return coordenada X del frame */
    public float frameX() {
        return frame.x();
    }

    /** @return coordenada Y del frame */
    public float frameY() {
        return frame.y();
    }

    /** @return ancho del frame */
    public float frameWidth() {
        return frame.width();
    }

    /** @return alto del frame */
    public float frameHeight() {
        return frame.height();
    }

    /** @return alto de la barra de estado */
    public float hudHeight() {
        return frame.height() * HUD_FRACTION;
    }

    /** @return coordenada Y donde empieza la barra de estado */
    public float hudTop() {
        return frame.y() + frame.height() - hudHeight();
    }

    /** @return factor de escala respecto a 1024x768 */
    public float scale() {
        return scale;
    }

    /**
     * @param fraction fracción del alto del frame
     * @return píxeles equivalentes dentro del frame
     */
    public float scaled(float fraction) {
        return frame.height() * fraction;
    }

    /**
     * Comprueba que el viewport ya tiene un frame válido.
     *
     * @return {@code true} si el frame tiene tamaño positivo
     */
    public boolean ready() {
        return frame.width() > 0f && frame.height() > 0f;
    }

    /**
     * Rectángulo del área de juego sin la barra de estado.
     *
     * @return vista 3D visible
     */
    public UiRect playArea() {
        return new UiRect(frame.x(), frame.y(), frame.width(),
                Math.max(0f, frame.height() - hudHeight()));
    }
}

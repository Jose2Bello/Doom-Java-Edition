package doom.view;

import mandarina.math.Vec4;
import mandarina.render.UiStyle;

/** Colores y estilos compartidos por el HUD y los menús. */
public final class GameTheme {

    /** Rojo Doom para títulos, bordes y resaltados. */
    public static final Vec4 ACCENT = new Vec4(0.88f, 0.11f, 0.07f, 1f);

    /** Dorado apagado para detalles secundarios. */
    public static final Vec4 GOLD = new Vec4(0.95f, 0.70f, 0.28f, 1f);

    /** Color principal del texto. */
    public static final Vec4 TEXT = new Vec4(0.92f, 0.89f, 0.82f, 1f);

    /** Color atenuado para información secundaria. */
    public static final Vec4 MUTED = new Vec4(0.62f, 0.59f, 0.52f, 1f);

    /** Color de aviso para vida baja o munición agotada. */
    public static final Vec4 DANGER = new Vec4(0.98f, 0.28f, 0.12f, 1f);

    /** Color del destello de daño. */
    public static final Vec4 DAMAGE = new Vec4(0.76f, 0.03f, 0.02f, 1f);

    /** Fondo de la barra de estado. */
    public static final Vec4 HUD_BG = new Vec4(0.18f, 0.16f, 0.14f, 1f);

    /** Fondo de cada celda del HUD. */
    public static final Vec4 HUD_PANEL = new Vec4(0.29f, 0.26f, 0.22f, 1f);

    /** Interior oscuro de las celdas. */
    public static final Vec4 HUD_INNER = new Vec4(0.20f, 0.18f, 0.15f, 1f);

    /** Brillo de los biseles. */
    public static final Vec4 HUD_LIGHT = new Vec4(0.56f, 0.51f, 0.43f, 1f);

    /** Sombra de los biseles. */
    public static final Vec4 HUD_DARK = new Vec4(0.04f, 0.04f, 0.03f, 1f);

    /** Números grandes del HUD. */
    public static final Vec4 HUD_VALUE = new Vec4(0.98f, 0.17f, 0.06f, 1f);

    /** Etiquetas pequeñas del HUD. */
    public static final Vec4 HUD_LABEL = new Vec4(0.80f, 0.74f, 0.62f, 1f);

    /** Texto de recarga y avisos. */
    public static final Vec4 HUD_AMBER = new Vec4(0.96f, 0.64f, 0.20f, 1f);

    /** Negro opaco para bandas y sombras. */
    public static final Vec4 BLACK = new Vec4(0f, 0f, 0f, 1f);

    private GameTheme() {
    }

    /**
     * Estilo de menús adaptado a la escala del frame.
     *
     * @param scale factor respecto a 1024x768
     * @return estilo metálico con foco rojo
     */
    public static UiStyle uiStyle(float scale) {
        float s = Math.max(0.5f, scale);
        return new UiStyle(
                new Vec4(0.14f, 0.13f, 0.12f, 0.95f),
                new Vec4(0.22f, 0.20f, 0.17f, 0.97f),
                new Vec4(0.31f, 0.27f, 0.22f, 1f),
                new Vec4(0.42f, 0.38f, 0.32f, 1f),
                ACCENT,
                TEXT,
                MUTED,
                Math.max(1f, 2f * s),
                Math.max(1.2f, 2.1f * s)
        );
    }
}

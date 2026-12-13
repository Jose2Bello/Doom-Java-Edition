package doom.view;

import mandarina.math.Vec4;

/** Colores compartidos por el HUD y los menús. */
public final class GameTheme {

    /** Color de acento para títulos, bordes y resaltados. */
    public static final Vec4 ACCENT = new Vec4(1.0f, 0.72f, 0.30f, 1f);

    /** Color principal del texto. */
    public static final Vec4 TEXT = new Vec4(0.92f, 0.95f, 0.99f, 1f);

    /** Color atenuado para información secundaria. */
    public static final Vec4 MUTED = new Vec4(0.62f, 0.68f, 0.78f, 1f);

    /** Color de aviso para vida baja o munición agotada. */
    public static final Vec4 DANGER = new Vec4(0.95f, 0.25f, 0.20f, 1f);

    /** Color del destello de daño. */
    public static final Vec4 DAMAGE = new Vec4(0.8f, 0.04f, 0.04f, 1f);

    private GameTheme() {
    }
}

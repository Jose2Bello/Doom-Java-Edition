package doom;

import mandarina.math.Vec3;
import mandarina.render.TextureData;

import java.util.ArrayList;
import java.util.List;

/**
 * Texturas procedurales de los enemigos.
 *
 * <p>Se generan por codigo para no depender de assets externos. Cuando exista
 * arte definitivo, basta con cambiar esta clase por una que cargue PNG.</p>
 */
public final class Texturas {

    private static final int ANCHO = 32;
    private static final int ALTO = 48;

    private static final Vec3 CUERPO = new Vec3(0.75f, 0.22f, 0.20f);
    private static final Vec3 SOMBRA = new Vec3(0.42f, 0.10f, 0.10f);
    private static final Vec3 OJO = new Vec3(1.00f, 0.92f, 0.60f);

    private Texturas() {
    }

    /**
     * @return dos fotogramas de un bruto caminando
     */
    public static List<TextureData> bruto() {
        List<TextureData> frames = new ArrayList<>(2);
        frames.add(fotograma(1));
        frames.add(fotograma(-1));
        return List.copyOf(frames);
    }

    private static TextureData fotograma(int paso) {
        byte[] rgba = new byte[ANCHO * ALTO * 4];

        // Cabeza
        rectangulo(rgba, 10, 2, 22, 13, CUERPO);
        rectangulo(rgba, 12, 5, 14, 8, OJO);
        rectangulo(rgba, 18, 5, 20, 8, OJO);

        // Torso
        rectangulo(rgba, 8, 13, 24, 33, CUERPO);
        rectangulo(rgba, 8, 30, 24, 33, SOMBRA);

        // Brazos
        rectangulo(rgba, 4, 14 + paso, 8, 30 + paso, CUERPO);
        rectangulo(rgba, 24, 14 - paso, 28, 30 - paso, CUERPO);

        // Piernas
        rectangulo(rgba, 9, 33, 14, 46 + paso, SOMBRA);
        rectangulo(rgba, 18, 33, 23, 46 - paso, SOMBRA);

        return new TextureData(ANCHO, ALTO, rgba);
    }

    private static void rectangulo(byte[] rgba, int x0, int y0, int x1, int y1, Vec3 color) {
        int desdeX = Math.max(0, x0);
        int hastaX = Math.min(ANCHO, x1);
        int desdeY = Math.max(0, y0);
        int hastaY = Math.min(ALTO, y1);

        for (int y = desdeY; y < hastaY; y++) {
            for (int x = desdeX; x < hastaX; x++) {
                int indice = (y * ANCHO + x) * 4;
                rgba[indice] = canal(color.x());
                rgba[indice + 1] = canal(color.y());
                rgba[indice + 2] = canal(color.z());
                rgba[indice + 3] = (byte) 255;
            }
        }
    }

    private static byte canal(float valor) {
        return (byte) Math.round(Math.max(0f, Math.min(1f, valor)) * 255f);
    }
}

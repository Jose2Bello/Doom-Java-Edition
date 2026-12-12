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
    private static final Vec3 TIRADOR = new Vec3(0.48f, 0.26f, 0.72f);
    private static final Vec3 TIRADOR_SOMBRA = new Vec3(0.26f, 0.12f, 0.42f);
    private static final Vec3 ORBE = new Vec3(1.00f, 0.62f, 0.15f);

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

    /**
     * @return dos fotogramas de un tirador caminando
     */
    public static List<TextureData> tirador() {
        List<TextureData> frames = new ArrayList<>(2);
        frames.add(fotogramaTirador(1));
        frames.add(fotogramaTirador(-1));
        return List.copyOf(frames);
    }

    /**
     * @return orbe pequeno para los proyectiles
     */
    public static TextureData proyectil() {
        int lado = 16;
        byte[] rgba = new byte[lado * lado * 4];
        float centro = (lado - 1) * 0.5f;

        for (int y = 0; y < lado; y++) {
            for (int x = 0; x < lado; x++) {
                float dx = (x - centro) / centro;
                float dy = (y - centro) / centro;
                float distancia = (float) Math.sqrt(dx * dx + dy * dy);
                float alfa = Math.max(0f, Math.min(1f, (1f - distancia) / 0.35f));
                if (alfa <= 0f) {
                    continue;
                }
                int indice = (y * lado + x) * 4;
                rgba[indice] = canal(ORBE.x());
                rgba[indice + 1] = canal(ORBE.y());
                rgba[indice + 2] = canal(ORBE.z());
                rgba[indice + 3] = canal(alfa);
            }
        }
        return new TextureData(lado, lado, rgba);
    }

    private static TextureData fotogramaTirador(int paso) {
        byte[] rgba = new byte[ANCHO * ALTO * 4];

        rectangulo(rgba, 11, 2, 21, 12, TIRADOR);
        rectangulo(rgba, 13, 5, 15, 7, OJO);
        rectangulo(rgba, 17, 5, 19, 7, OJO);

        rectangulo(rgba, 10, 12, 22, 32, TIRADOR);
        rectangulo(rgba, 10, 29, 22, 32, TIRADOR_SOMBRA);

        rectangulo(rgba, 6, 14 + paso, 10, 28 + paso, TIRADOR);
        rectangulo(rgba, 22, 14 - paso, 26, 28 - paso, TIRADOR);

        rectangulo(rgba, 11, 32, 15, 46 + paso, TIRADOR_SOMBRA);
        rectangulo(rgba, 17, 32, 21, 46 - paso, TIRADOR_SOMBRA);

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

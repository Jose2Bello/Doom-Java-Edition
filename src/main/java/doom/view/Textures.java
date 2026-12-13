package doom.view;

import mandarina.math.Vec3;
import mandarina.render.TextureData;

import java.util.ArrayList;
import java.util.List;

/**
 * Texturas procedurales del juego.
 *
 * <p>Se generan por código para no depender de assets externos. Cuando exista
 * arte definitivo, basta con cambiar esta clase por una que cargue PNG.</p>
 */
public final class Textures {

    private static final int WIDTH = 32;
    private static final int HEIGHT = 48;

    private static final Vec3 BODY = new Vec3(0.75f, 0.22f, 0.20f);
    private static final Vec3 SHADOW = new Vec3(0.42f, 0.10f, 0.10f);
    private static final Vec3 EYE = new Vec3(1.00f, 0.92f, 0.60f);
    private static final Vec3 SHOOTER = new Vec3(0.48f, 0.26f, 0.72f);
    private static final Vec3 SHOOTER_SHADOW = new Vec3(0.26f, 0.12f, 0.42f);
    private static final Vec3 ORB = new Vec3(1.00f, 0.62f, 0.15f);

    private Textures() {
    }

    /** @return dos fotogramas de un bruto caminando */
    public static List<TextureData> bruteFrames() {
        List<TextureData> frames = new ArrayList<>(2);
        frames.add(bruteFrame(1));
        frames.add(bruteFrame(-1));
        return List.copyOf(frames);
    }

    /** @return dos fotogramas de un tirador caminando */
    public static List<TextureData> shooterFrames() {
        List<TextureData> frames = new ArrayList<>(2);
        frames.add(shooterFrame(1));
        frames.add(shooterFrame(-1));
        return List.copyOf(frames);
    }

    /** @return orbe pequeño para los proyectiles */
    public static TextureData projectile() {
        int side = 16;
        byte[] rgba = new byte[side * side * 4];
        float center = (side - 1) * 0.5f;

        for (int y = 0; y < side; y++) {
            for (int x = 0; x < side; x++) {
                float dx = (x - center) / center;
                float dy = (y - center) / center;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                float alpha = Math.max(0f, Math.min(1f, (1f - distance) / 0.35f));
                if (alpha <= 0f) {
                    continue;
                }
                int index = (y * side + x) * 4;
                rgba[index] = channel(ORB.x());
                rgba[index + 1] = channel(ORB.y());
                rgba[index + 2] = channel(ORB.z());
                rgba[index + 3] = channel(alpha);
            }
        }
        return new TextureData(side, side, rgba);
    }

    /** @return viñeta negra con alfa creciente hacia los bordes */
    public static TextureData vignette() {
        int width = 128;
        int height = 96;
        byte[] rgba = new byte[width * height * 4];
        float centerX = (width - 1) * 0.5f;
        float centerY = (height - 1) * 0.5f;
        float halfWidth = width * 0.5f;
        float halfHeight = height * 0.5f;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float dx = (x - centerX) / halfWidth;
                float dy = (y - centerY) / halfHeight;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                float alpha = smoothstep(0.58f, 1.30f, distance) * 0.52f;
                int index = (y * width + x) * 4;
                rgba[index] = 0;
                rgba[index + 1] = 0;
                rgba[index + 2] = 0;
                rgba[index + 3] = channel(alpha);
            }
        }
        return new TextureData(width, height, rgba);
    }

    /** @return botiquín con una cruz verde */
    public static TextureData healthPack() {
        int side = 32;
        byte[] rgba = new byte[side * side * 4];

        rect(rgba, side, 0, 0, side, side, new Vec3(0.93f, 0.95f, 0.93f));
        rect(rgba, side, 0, 0, side, 2, new Vec3(0.10f, 0.45f, 0.15f));
        rect(rgba, side, 0, side - 2, side, side, new Vec3(0.10f, 0.45f, 0.15f));
        rect(rgba, side, 0, 0, 2, side, new Vec3(0.10f, 0.45f, 0.15f));
        rect(rgba, side, side - 2, 0, side, side, new Vec3(0.10f, 0.45f, 0.15f));

        rect(rgba, side, 13, 6, 19, 26, new Vec3(0.20f, 0.80f, 0.30f));
        rect(rgba, side, 6, 13, 26, 19, new Vec3(0.20f, 0.80f, 0.30f));

        return new TextureData(side, side, rgba);
    }

    /** @return caja de munición amarilla */
    public static TextureData ammoBox() {
        int side = 32;
        byte[] rgba = new byte[side * side * 4];

        rect(rgba, side, 0, 0, side, side, new Vec3(0.78f, 0.62f, 0.16f));
        rect(rgba, side, 0, 0, side, 4, new Vec3(0.90f, 0.76f, 0.24f));
        rect(rgba, side, 0, side - 4, side, side, new Vec3(0.52f, 0.40f, 0.08f));

        for (int x = 4; x < side - 4; x += 8) {
            rect(rgba, side, x, 6, x + 3, side - 6, new Vec3(0.42f, 0.32f, 0.06f));
        }

        return new TextureData(side, side, rgba);
    }

    private static void rect(byte[] rgba, int side, int x0, int y0, int x1, int y1, Vec3 color) {
        int fromX = Math.max(0, x0);
        int toX = Math.min(side, x1);
        int fromY = Math.max(0, y0);
        int toY = Math.min(side, y1);

        for (int y = fromY; y < toY; y++) {
            for (int x = fromX; x < toX; x++) {
                int index = (y * side + x) * 4;
                rgba[index] = channel(color.x());
                rgba[index + 1] = channel(color.y());
                rgba[index + 2] = channel(color.z());
                rgba[index + 3] = (byte) 255;
            }
        }
    }

    private static TextureData bruteFrame(int step) {
        byte[] rgba = new byte[WIDTH * HEIGHT * 4];

        rectangle(rgba, 10, 2, 22, 13, BODY);
        rectangle(rgba, 12, 5, 14, 8, EYE);
        rectangle(rgba, 18, 5, 20, 8, EYE);

        rectangle(rgba, 8, 13, 24, 33, BODY);
        rectangle(rgba, 8, 30, 24, 33, SHADOW);

        rectangle(rgba, 4, 14 + step, 8, 30 + step, BODY);
        rectangle(rgba, 24, 14 - step, 28, 30 - step, BODY);

        rectangle(rgba, 9, 33, 14, 46 + step, SHADOW);
        rectangle(rgba, 18, 33, 23, 46 - step, SHADOW);

        return new TextureData(WIDTH, HEIGHT, rgba);
    }

    private static TextureData shooterFrame(int step) {
        byte[] rgba = new byte[WIDTH * HEIGHT * 4];

        rectangle(rgba, 11, 2, 21, 12, SHOOTER);
        rectangle(rgba, 13, 5, 15, 7, EYE);
        rectangle(rgba, 17, 5, 19, 7, EYE);

        rectangle(rgba, 10, 12, 22, 32, SHOOTER);
        rectangle(rgba, 10, 29, 22, 32, SHOOTER_SHADOW);

        rectangle(rgba, 6, 14 + step, 10, 28 + step, SHOOTER);
        rectangle(rgba, 22, 14 - step, 26, 28 - step, SHOOTER);

        rectangle(rgba, 11, 32, 15, 46 + step, SHOOTER_SHADOW);
        rectangle(rgba, 17, 32, 21, 46 - step, SHOOTER_SHADOW);

        return new TextureData(WIDTH, HEIGHT, rgba);
    }

    private static void rectangle(byte[] rgba, int x0, int y0, int x1, int y1, Vec3 color) {
        int fromX = Math.max(0, x0);
        int toX = Math.min(WIDTH, x1);
        int fromY = Math.max(0, y0);
        int toY = Math.min(HEIGHT, y1);

        for (int y = fromY; y < toY; y++) {
            for (int x = fromX; x < toX; x++) {
                int index = (y * WIDTH + x) * 4;
                rgba[index] = channel(color.x());
                rgba[index + 1] = channel(color.y());
                rgba[index + 2] = channel(color.z());
                rgba[index + 3] = (byte) 255;
            }
        }
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float t = Math.max(0f, Math.min(1f, (value - edge0) / (edge1 - edge0)));
        return t * t * (3f - 2f * t);
    }

    private static byte channel(float value) {
        return (byte) Math.round(Math.max(0f, Math.min(1f, value)) * 255f);
    }
}

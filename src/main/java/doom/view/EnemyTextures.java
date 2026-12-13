package doom.view;

import mandarina.render.Assets;
import mandarina.render.TextureData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Hojas de sprites de los enemigos del juego.
 *
 * <p>Las imágenes originales (GIF y WebP) se normalizaron a hojas PNG con
 * transparencia. Cada fotograma mide {@value #FRAME_SIZE} × {@value #FRAME_SIZE}
 * píxeles y las hojas se recorren en cuadrícula, de izquierda a derecha y de
 * arriba abajo.</p>
 */
public final class EnemyTextures {

    /** Lado del lienzo cuadrado de cada fotograma. */
    public static final int FRAME_SIZE = 192;

    private static final String EVIL_LARRY_SHEET = "enemies/evil-larry/idle.png";
    private static final String CHIPI_SHEET = "enemies/chipi-chipi/chipi.png";
    private static final String EXPLODING_CAT_SHEET = "enemies/exploding-cat/cat.png";
    private static final String EXPLOSION_SHEET = "enemies/exploding-cat/explosion.png";

    private static final int EVIL_LARRY_FRAMES = 1;
    private static final int EVIL_LARRY_COLUMNS = 1;
    private static final int CHIPI_FRAMES = 14;
    private static final int CHIPI_COLUMNS = 7;
    private static final int EXPLODING_CAT_FRAMES = 34;
    private static final int EXPLODING_CAT_COLUMNS = 8;
    private static final int EXPLOSION_FRAMES = 20;
    private static final int EXPLOSION_COLUMNS = 5;

    private final Assets assets;

    /**
     * @param assets cargador de recursos compartido con el resto del juego
     */
    public EnemyTextures(Assets assets) {
        this.assets = Objects.requireNonNull(assets, "assets");
    }

    /** @return fotograma único de Evil Larry, el atacante cuerpo a cuerpo */
    public List<TextureData> evilLarryFrames() {
        return frames(EVIL_LARRY_SHEET, EVIL_LARRY_COLUMNS, EVIL_LARRY_FRAMES);
    }

    /** @return fotogramas de Chipi, el atacante a distancia */
    public List<TextureData> chipiFrames() {
        return frames(CHIPI_SHEET, CHIPI_COLUMNS, CHIPI_FRAMES);
    }

    /** @return fotogramas del gato explosivo persiguiendo */
    public List<TextureData> explodingCatFrames() {
        return frames(EXPLODING_CAT_SHEET, EXPLODING_CAT_COLUMNS, EXPLODING_CAT_FRAMES);
    }

    /** @return fotogramas de la explosión del gato */
    public List<TextureData> explosionFrames() {
        return frames(EXPLOSION_SHEET, EXPLOSION_COLUMNS, EXPLOSION_FRAMES);
    }

    private List<TextureData> frames(String path, int columns, int count) {
        TextureData sheet = assets.texture(path);
        int rows = (count + columns - 1) / columns;
        int expectedWidth = FRAME_SIZE * columns;
        int expectedHeight = FRAME_SIZE * rows;
        if (sheet.width() != expectedWidth || sheet.height() != expectedHeight) {
            throw new IllegalStateException("La hoja '" + path + "' mide "
                    + sheet.width() + "x" + sheet.height() + "; se esperaba "
                    + expectedWidth + "x" + expectedHeight);
        }

        byte[] pixels = sheet.rgba();
        int rowBytes = FRAME_SIZE * 4;
        List<TextureData> frames = new ArrayList<>(count);
        for (int frame = 0; frame < count; frame++) {
            int column = frame % columns;
            int gridRow = frame / columns;
            // TextureData guarda las filas de abajo hacia arriba, así que la
            // primera fila visual de la cuadrícula es la última en memoria.
            int cellBottom = (rows - 1 - gridRow) * FRAME_SIZE;
            int sourceX = column * FRAME_SIZE;

            byte[] rgba = new byte[rowBytes * FRAME_SIZE];
            for (int y = 0; y < FRAME_SIZE; y++) {
                int source = ((cellBottom + y) * sheet.width() + sourceX) * 4;
                System.arraycopy(pixels, source, rgba, y * rowBytes, rowBytes);
            }
            frames.add(new TextureData(FRAME_SIZE, FRAME_SIZE, rgba));
        }
        return List.copyOf(frames);
    }
}

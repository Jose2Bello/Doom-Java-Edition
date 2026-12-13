package doom.view;

import mandarina.render.Assets;
import mandarina.render.TextureData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyTexturesTest {

    @Test
    void normalizedSheetsExposeTheExpectedFrames() {
        EnemyTextures textures = new EnemyTextures(new Assets());

        assertFrames(textures.evilLarryFrames(), 1);
        assertFrames(textures.chipiFrames(), 14);
        assertFrames(textures.explodingCatFrames(), 34);
        assertFrames(textures.explosionFrames(), 20);
    }

    private static void assertFrames(List<TextureData> frames, int expected) {
        assertEquals(expected, frames.size());
        for (TextureData frame : frames) {
            assertEquals(EnemyTextures.FRAME_SIZE, frame.width());
            assertEquals(EnemyTextures.FRAME_SIZE, frame.height());
            assertTrue(hasTransparency(frame), "El fotograma debe conservar el canal alfa");
            assertTrue(hasOpaquePixels(frame), "El fotograma no puede estar vacío");
        }
    }

    private static boolean hasTransparency(TextureData texture) {
        byte[] rgba = texture.rgba();
        for (int i = 3; i < rgba.length; i += 4) {
            if ((rgba[i] & 0xFF) < 255) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasOpaquePixels(TextureData texture) {
        byte[] rgba = texture.rgba();
        for (int i = 3; i < rgba.length; i += 4) {
            if ((rgba[i] & 0xFF) > 128) {
                return true;
            }
        }
        return false;
    }
}

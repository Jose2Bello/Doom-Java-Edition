package doom.view;

import mandarina.render.TextureData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TexturesTest {

    @Test
    void vignetteIsOpaqueOnlyNearEdges() {
        TextureData texture = Textures.vignette();
        byte[] rgba = texture.rgba();

        assertEquals(128, texture.width());
        assertEquals(96, texture.height());

        int center = ((48 * texture.width()) + 64) * 4;
        int corner = 0;
        assertTrue((rgba[center + 3] & 0xFF) < 4, "el centro debe ser casi transparente");
        assertTrue((rgba[corner + 3] & 0xFF) > 60, "la esquina debe oscurecer");
    }
}

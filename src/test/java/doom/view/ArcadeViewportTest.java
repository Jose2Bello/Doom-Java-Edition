package doom.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArcadeViewportTest {

    @Test
    void exactFourThreeFrameFillsWindow() {
        ArcadeViewport viewport = new ArcadeViewport();
        viewport.update(1024, 768);

        assertTrue(viewport.ready());
        assertEquals(0f, viewport.frameX(), 0.01f);
        assertEquals(0f, viewport.frameY(), 0.01f);
        assertEquals(1024f, viewport.frameWidth(), 0.01f);
        assertEquals(768f, viewport.frameHeight(), 0.01f);
        assertEquals(1f, viewport.scale(), 0.0001f);
    }

    @Test
    void wideWindowAddsVerticalBands() {
        ArcadeViewport viewport = new ArcadeViewport();
        viewport.update(1280, 720);

        assertEquals(160f, viewport.frameX(), 0.01f);
        assertEquals(0f, viewport.frameY(), 0.01f);
        assertEquals(960f, viewport.frameWidth(), 0.01f);
        assertEquals(720f, viewport.frameHeight(), 0.01f);
    }

    @Test
    void tallWindowAddsHorizontalBands() {
        ArcadeViewport viewport = new ArcadeViewport();
        viewport.update(1024, 1000);

        assertEquals(0f, viewport.frameX(), 0.01f);
        assertEquals(116f, viewport.frameY(), 0.01f);
        assertEquals(1024f, viewport.frameWidth(), 0.01f);
        assertEquals(768f, viewport.frameHeight(), 0.01f);
    }

    @Test
    void invalidSizeKeepsPreviousFrame() {
        ArcadeViewport viewport = new ArcadeViewport();
        viewport.update(1024, 768);
        viewport.update(0, -1);

        assertEquals(1024f, viewport.frameWidth(), 0.01f);
        assertEquals(768f, viewport.frameHeight(), 0.01f);
    }
}

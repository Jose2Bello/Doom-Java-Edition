package doom.view;

import doom.app.GameSession;
import doom.app.GameState;
import mandarina.core.EngineServices;
import mandarina.core.FrameContext;
import mandarina.render.UiLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutTest {

    private static final FrameContext FRAME = new FrameContext(0, 0.016, 0, 0, true, 1);

    @Test
    void buildsEveryScreen() {
        EngineServices services = new EngineServices();
        UiLayout layout = new UiLayout();
        GameSession session = new GameSession();
        ArcadeViewport viewport = new ArcadeViewport();
        services.register(UiLayout.class, layout);
        services.register(GameSession.class, session);
        services.register(ArcadeViewport.class, viewport);

        HudLayout hudLayout = new HudLayout();
        MenuLayout menuLayout = new MenuLayout();
        hudLayout.onStart(services);
        menuLayout.onStart(services);

        session.state(GameState.MENU);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "hud.ammo");
        assertRect(layout, "hud.health");
        assertRect(layout, "hud.score");
        assertRect(layout, "hud.wave");
        assertRect(layout, "menu.title");
        assertRect(layout, "menu.start");
        assertRect(layout, "menu.exit");

        session.state(GameState.PLAYING);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "hud.ammo");
        assertThrows(IllegalArgumentException.class, () -> layout.rect("menu.start"));

        session.state(GameState.PAUSED);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "menu.continue");
        assertRect(layout, "menu.restart");

        session.state(GameState.GAME_OVER);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "menu.initials");
        assertRect(layout, "menu.save");
        assertRect(layout, "menu.retry");

        session.state(GameState.SCORES);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "menu.score0");
        assertRect(layout, "menu.score9");
        assertRect(layout, "menu.back");

        session.state(GameState.CONTROLS);
        build(viewport, hudLayout, menuLayout, layout, 1024, 768);
        assertRect(layout, "menu.line0");
        assertRect(layout, "menu.line7");
        assertRect(layout, "menu.back");
    }

    @Test
    void hudKeepsFourByThreeInsideWideWindow() {
        EngineServices services = new EngineServices();
        UiLayout layout = new UiLayout();
        GameSession session = new GameSession();
        ArcadeViewport viewport = new ArcadeViewport();
        services.register(UiLayout.class, layout);
        services.register(GameSession.class, session);
        services.register(ArcadeViewport.class, viewport);
        HudLayout hudLayout = new HudLayout();
        MenuLayout menuLayout = new MenuLayout();
        hudLayout.onStart(services);
        menuLayout.onStart(services);
        session.state(GameState.PLAYING);

        build(viewport, hudLayout, menuLayout, layout, 1280, 720);
        var hud = layout.rect("hud");
        assertEquals(160f, hud.x(), 0.01f);
        assertEquals(960f, hud.width(), 0.01f);
        assertEquals(122.4f, hud.height(), 0.1f);
        assertEquals(720f, hud.bottom(), 0.01f);
    }

    @Test
    void hudStaysAtBottomOfCenteredFrameInTallWindow() {
        EngineServices services = new EngineServices();
        UiLayout layout = new UiLayout();
        GameSession session = new GameSession();
        ArcadeViewport viewport = new ArcadeViewport();
        services.register(UiLayout.class, layout);
        services.register(GameSession.class, session);
        services.register(ArcadeViewport.class, viewport);
        HudLayout hudLayout = new HudLayout();
        MenuLayout menuLayout = new MenuLayout();
        hudLayout.onStart(services);
        menuLayout.onStart(services);
        session.state(GameState.PLAYING);

        build(viewport, hudLayout, menuLayout, layout, 1024, 1000);
        var hud = layout.rect("hud");
        assertEquals(0f, hud.x(), 0.01f);
        assertEquals(1024f, hud.width(), 0.01f);
        assertEquals(884f, hud.bottom(), 0.01f);
    }

    private static void build(ArcadeViewport viewport, HudLayout hudLayout,
                              MenuLayout menuLayout, UiLayout layout,
                              int width, int height) {
        viewport.update(width, height);
        hudLayout.onFrame(FRAME);
        menuLayout.onFrame(FRAME);
        layout.compute(width, height);
    }

    private static void assertRect(UiLayout layout, String id) {
        assertTrue(layout.rect(id).width() > 0, "ancho de " + id);
        assertTrue(layout.rect(id).height() > 0, "alto de " + id);
    }
}

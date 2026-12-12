package doom.view;

import doom.app.GameSession;
import doom.app.GameState;
import mandarina.core.EngineServices;
import mandarina.core.FrameContext;
import mandarina.render.UiLayout;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutTest {

    private static final FrameContext FRAME = new FrameContext(0, 0.016, 0, 0, true, 1);

    @Test
    void buildsEveryScreen() {
        EngineServices services = new EngineServices();
        UiLayout layout = new UiLayout();
        GameSession session = new GameSession();
        services.register(UiLayout.class, layout);
        services.register(GameSession.class, session);

        HudLayout hudLayout = new HudLayout();
        MenuLayout menuLayout = new MenuLayout();
        hudLayout.onStart(services);
        menuLayout.onStart(services);

        session.state(GameState.MENU);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "hud.title");
        assertRect(layout, "menu.title");
        assertRect(layout, "menu.start");
        assertRect(layout, "menu.exit");

        session.state(GameState.PLAYING);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "hud.title");
        assertThrows(IllegalArgumentException.class, () -> layout.rect("menu.start"));

        session.state(GameState.PAUSED);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "menu.continue");
        assertRect(layout, "menu.restart");

        session.state(GameState.GAME_OVER);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "menu.initials");
        assertRect(layout, "menu.save");
        assertRect(layout, "menu.retry");

        session.state(GameState.SCORES);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "menu.score0");
        assertRect(layout, "menu.score9");
        assertRect(layout, "menu.back");

        session.state(GameState.CONTROLS);
        build(hudLayout, menuLayout, layout);
        assertRect(layout, "menu.line0");
        assertRect(layout, "menu.line7");
        assertRect(layout, "menu.back");
    }

    private static void build(HudLayout hudLayout, MenuLayout menuLayout, UiLayout layout) {
        hudLayout.onFrame(FRAME);
        menuLayout.onFrame(FRAME);
        layout.compute(1280, 720);
    }

    private static void assertRect(UiLayout layout, String id) {
        assertTrue(layout.rect(id).width() > 0, "ancho de " + id);
        assertTrue(layout.rect(id).height() > 0, "alto de " + id);
    }
}

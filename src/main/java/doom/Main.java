package doom;

import mandarina.collision.CollisionModule;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.input.InputMap;
import mandarina.input.InputModule;
import mandarina.input.Key;
import mandarina.math.Vec3;
import mandarina.render.Camera;
import mandarina.render.Renderer3D;
import mandarina.render.SpriteAnimationSystem;
import mandarina.render.TextureData;
import mandarina.render.UiLayout;
import mandarina.render.UiLayoutModule;
import mandarina.render.UiModule;
import mandarina.render.WindowModule;

/**
 * Punto de entrada del juego.
 *
 * <p>Monta ventana, entrada, colision, nivel, jugador y enemigos. Sobre esta
 * base se agregan despues las armas y las oleadas.</p>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        EngineConfig config = EngineConfig.builder()
                .window(1280, 720)
                .vsync(true)
                .build();

        Engine engine = new Engine(config);

        engine.services().register(Camera.class,
                new Camera(new Vec3(0f, 1.6f, 0f), new Vec3(0f, 1.6f, 1f)));
        engine.services().register(UiLayout.class, new UiLayout());

        InputMap input = InputMap.builder()
                .bind("forward", Key.W, Key.UP)
                .bind("back", Key.S, Key.DOWN)
                .bind("left", Key.A, Key.LEFT)
                .bind("right", Key.D, Key.RIGHT)
                .bind("jump", Key.SPACE)
                .bind("quit", Key.ESCAPE, Key.Q)
                .build();

        engine.install(new WindowModule(
                config.windowWidth(), config.windowHeight(), config.vsync(),
                "Doom Java Edition"));
        engine.install(new InputModule(input));
        engine.install(new CollisionModule());
        engine.install(new SpriteAnimationSystem());
        engine.install(new HudLayout());
        engine.install(new UiLayoutModule());
        engine.install(new UiModule());
        engine.install(new Renderer3D());
        engine.install(new Controles());
        engine.install(new Hud());

        Nivel nivel = new Nivel();
        Vec3 aparicion = nivel.construir(engine.world());

        Jugador jugador = new Jugador(aparicion);
        engine.services().register(Jugador.class, jugador);
        engine.install(jugador);

        TextureData orbe = Texturas.proyectil();
        engine.install(new EnemigoSystem(orbe));
        engine.install(new ProyectilSystem());

        Enemigos.brutos(engine.world(), nivel.aparicionesBrutos(),
                Texturas.bruto(), 6f, 2.2f);
        Enemigos.tiradores(engine.world(), nivel.aparicionesTiradores(),
                Texturas.tirador(), 5f, 1.6f);

        engine.run();
    }
}

package doom;

import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.input.InputMap;
import mandarina.input.InputModule;
import mandarina.input.Key;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.Camera;
import mandarina.render.FirstPersonCameraController;
import mandarina.render.MeshRenderer;
import mandarina.render.Renderer3D;
import mandarina.render.WindowModule;

/**
 * Punto de entrada del juego.
 *
 * <p>Esta primera version solo monta el esqueleto: ventana, camara en primera
 * persona, entrada por acciones y una arena cerrada de cajas. Sobre esta base se
 * agregan despues el nivel, los enemigos y las oleadas.</p>
 */
public final class Main {

    private static final float ARENA = 12f;
    private static final float ALTO = 5f;

    private Main() {
    }

    public static void main(String[] args) {
        EngineConfig config = EngineConfig.builder()
                .window(1280, 720)
                .vsync(true)
                .build();

        Engine engine = new Engine(config);

        engine.services().register(Camera.class,
                new Camera(new Vec3(0f, 1.7f, 8f), new Vec3(0f, 1.7f, 0f)));

        InputMap input = InputMap.builder()
                .bind("forward", Key.W, Key.UP)
                .bind("back", Key.S, Key.DOWN)
                .bind("left", Key.A, Key.LEFT)
                .bind("right", Key.D, Key.RIGHT)
                .bind("quit", Key.ESCAPE, Key.Q)
                .build();

        engine.install(new WindowModule(
                config.windowWidth(), config.windowHeight(), config.vsync(),
                "Doom Java Edition"));
        engine.install(new InputModule(input));
        engine.install(new FirstPersonCameraController().setMoveSpeed(5f));
        engine.install(new Renderer3D());
        engine.install(new Controles());

        construirArena(engine.world());

        engine.run();
    }

    /** Arena cerrada: suelo, techo, cuatro paredes y cuatro columnas. */
    private static void construirArena(World world) {
        Vec3 gris = new Vec3(0.45f, 0.45f, 0.48f);
        Vec3 techo = new Vec3(0.25f, 0.25f, 0.30f);
        Vec3 ladrillo = new Vec3(0.60f, 0.35f, 0.30f);

        bloque(world, new Vec3(0f, -0.5f, 0f), new Vec3(ARENA, 1f, ARENA), gris);
        bloque(world, new Vec3(0f, ALTO + 0.5f, 0f), new Vec3(ARENA, 1f, ARENA), techo);

        bloque(world, new Vec3(0f, ALTO / 2f, -ARENA), new Vec3(ARENA, ALTO, 1f), ladrillo);
        bloque(world, new Vec3(0f, ALTO / 2f, ARENA), new Vec3(ARENA, ALTO, 1f), ladrillo);
        bloque(world, new Vec3(-ARENA, ALTO / 2f, 0f), new Vec3(1f, ALTO, ARENA), ladrillo);
        bloque(world, new Vec3(ARENA, ALTO / 2f, 0f), new Vec3(1f, ALTO, ARENA), ladrillo);

        for (int x = -1; x <= 1; x += 2) {
            for (int z = -1; z <= 1; z += 2) {
                bloque(world, new Vec3(x * 4f, ALTO / 2f, z * 4f),
                        new Vec3(1f, ALTO, 1f), ladrillo);
            }
        }
    }

    private static void bloque(World world, Vec3 posicion, Vec3 escala, Vec3 color) {
        Entity entidad = world.create();
        world.add(entidad, new Transform(posicion, new Vec3(0f, 0f, 0f), escala));
        world.add(entidad, new MeshRenderer(color));
    }
}

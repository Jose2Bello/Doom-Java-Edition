package doom;

import doom.app.Game;
import doom.app.GameSession;
import doom.audio.Audio;
import doom.audio.SoundPlayer;
import doom.input.GameControls;
import doom.model.Level;
import doom.model.Player;
import doom.model.Weapon;
import doom.score.BinaryScoreRepository;
import doom.score.HighScoreTable;
import doom.score.ScoreRepository;
import doom.systems.BackgroundMusicSystem;
import doom.systems.EnemyAudioSystem;
import doom.systems.EnemySystem;
import doom.systems.PickupSystem;
import doom.systems.PlayerLookSystem;
import doom.systems.PlayerSystem;
import doom.systems.ProjectileSystem;
import doom.systems.WaveSystem;
import doom.systems.WeaponSystem;
import doom.view.ArcadeViewportModule;
import doom.view.CrtOverlay;
import doom.view.EnemyTextures;
import doom.view.Hud;
import doom.view.HudLayout;
import doom.view.Menu;
import doom.view.MenuLayout;
import doom.view.ShotgunView;
import doom.view.Textures;
import mandarina.collision.CollisionModule;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.core.EngineLog;
import mandarina.ecs.InterpolationSystem;
import mandarina.input.InputMap;
import mandarina.input.InputModule;
import mandarina.math.Vec3;
import mandarina.render.Assets;
import mandarina.render.Camera;
import mandarina.render.Renderer3D;
import mandarina.render.SpriteAnimationSystem;
import mandarina.render.UiLayout;
import mandarina.render.UiLayoutModule;
import mandarina.render.UiModule;
import mandarina.render.WindowModule;

/**
 * Punto de entrada del juego.
 *
 * <p>Monta ventana, entrada, colisión, nivel, jugador, enemigos, oleadas, HUD y
 * menús. La lógica del juego vive en paquetes separados; aquí solo se hace el
 * cableado.</p>
 */
public final class Main {

    private static final long WAVE_SEED = 20261212L;

    private Main() {
    }

    /**
     * Permite forzar la plataforma de ventana con {@code -Ddoom.platform=x11},
     * {@code wayland} o {@code native}. Sin propiedad, GLFW elige la plataforma.
     */
    private static void configurePlatform() {
        String requested = System.getProperty("doom.platform", "").trim();
        if (!requested.isEmpty()) {
            System.setProperty("mandarina.platform", requested);
        }
    }

    public static void main(String[] args) {
        configurePlatform();

        EngineConfig.Builder configBuilder = EngineConfig.builder()
                .window(1024, 768)
                .metrics(false)
                .vsync(true);

        long frameLimit = Long.getLong("doom.frames", -1L);
        if (frameLimit >= 0) {
            configBuilder.frameLimit(frameLimit);
        }
        EngineConfig config = configBuilder.build();

        Engine engine = new Engine(config);

        Level level = new Level();
        Vec3 spawn = level.build(engine.world());
        Player player = new Player(spawn);
        Weapon weapon = new Weapon();
        GameSession session = new GameSession();
        BinaryScoreRepository scoreRepository = new BinaryScoreRepository();
        HighScoreTable highScores = new HighScoreTable(scoreRepository);

        engine.services().register(Camera.class, new Camera(
                new Vec3(spawn.x(), spawn.y() + 0.7f, spawn.z()),
                new Vec3(spawn.x(), spawn.y() + 0.7f, spawn.z() + 1f),
                Vec3.UP, (float) Math.toRadians(74.0), 0.1f, 300f));
        engine.services().register(UiLayout.class, new UiLayout());
        engine.services().register(Level.class, level);
        engine.services().register(Player.class, player);
        engine.services().register(Weapon.class, weapon);
        engine.services().register(GameSession.class, session);
        engine.services().register(ScoreRepository.class, scoreRepository);
        engine.services().register(HighScoreTable.class, highScores);
        engine.services().register(SoundPlayer.class, new Audio());

        InputMap input = GameControls.inputMap();
        Assets assets = new Assets();
        EnemyTextures enemyTextures = new EnemyTextures(assets);

        engine.install(new WindowModule(
                config.windowWidth(), config.windowHeight(), config.vsync(),
                "Doom Java Edition"));
        engine.install(new ArcadeViewportModule());
        engine.install(new InputModule(input));
        engine.install(new CollisionModule());
        engine.install(new InterpolationSystem());
        engine.install(new SpriteAnimationSystem());
        engine.install(new BackgroundMusicSystem());

        engine.install(new PlayerSystem());
        engine.install(new PlayerLookSystem());
        engine.install(new WeaponSystem(Textures.healthPack(), Textures.ammoBox()));
        engine.install(new ShotgunView(
                () -> assets.texture("weapons/shotgun/spritesheet.png")));
        engine.install(new EnemySystem(Textures.projectile(),
                enemyTextures::explosionFrames));
        engine.install(new EnemyAudioSystem());
        engine.install(new ProjectileSystem());
        engine.install(new PickupSystem());
        engine.install(new WaveSystem(level, enemyTextures::evilLarryFrames,
                enemyTextures::chipiFrames, enemyTextures::explodingCatFrames,
                WAVE_SEED));

        engine.install(new HudLayout());
        engine.install(new MenuLayout());
        engine.install(new UiLayoutModule());
        engine.install(new UiModule());

        engine.install(new Game());
        engine.install(new Hud());
        engine.install(new Menu());
        engine.install(new CrtOverlay());
        engine.install(new Renderer3D(false));

        EngineLog.info("doom", "puntuaciones en " + scoreRepository.file());
        engine.run();
    }
}

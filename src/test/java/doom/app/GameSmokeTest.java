package doom.app;

import doom.audio.SilentSoundPlayer;
import doom.audio.SoundPlayer;
import doom.input.GameControls;
import doom.model.Enemy;
import doom.model.EnemyFactory;
import doom.model.Level;
import doom.model.Player;
import doom.model.Weapon;
import doom.score.BinaryScoreRepository;
import doom.score.HighScoreTable;
import doom.score.ScoreRepository;
import doom.systems.EnemySystem;
import doom.systems.PlayerLookSystem;
import doom.systems.PlayerSystem;
import doom.systems.ProjectileSystem;
import doom.systems.WaveSystem;
import doom.systems.WeaponSystem;
import doom.view.Textures;
import mandarina.collision.CollisionModule;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.ecs.World;
import mandarina.input.Input;
import mandarina.input.InputMap;
import mandarina.input.InputSource;
import mandarina.input.Key;
import mandarina.input.MouseButton;
import mandarina.math.Vec3;
import mandarina.render.Camera;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSmokeTest {

    @TempDir
    Path temp;

    @Test
    void startsPlaysPausesAndRestartsWithoutWindow() {
        Engine engine = new Engine(EngineConfig.builder().metrics(false).build());
        Level level = new Level();
        Vec3 spawn = level.build(engine.world());
        Player player = new Player(spawn);
        Weapon weapon = new Weapon();
        GameSession session = new GameSession();
        BinaryScoreRepository scores = new BinaryScoreRepository(temp.resolve("scores.dat"));
        HighScoreTable table = new HighScoreTable(scores);

        engine.services().register(Camera.class, new Camera(
                new Vec3(spawn.x(), spawn.y() + 0.7f, spawn.z()),
                new Vec3(spawn.x(), spawn.y() + 0.7f, spawn.z() + 1f)));
        engine.services().register(Level.class, level);
        engine.services().register(Player.class, player);
        engine.services().register(Weapon.class, weapon);
        engine.services().register(GameSession.class, session);
        engine.services().register(ScoreRepository.class, scores);
        engine.services().register(HighScoreTable.class, table);
        engine.services().register(SoundPlayer.class, new SilentSoundPlayer());
        FakeInputSource source = new FakeInputSource();
        engine.services().register(Input.class, new Input(source, GameControls.inputMap()));

        engine.install(new CollisionModule());
        engine.install(new PlayerSystem());
        engine.install(new PlayerLookSystem());
        engine.install(new WeaponSystem(Textures.healthPack(), Textures.ammoBox()));
        engine.install(new EnemySystem(Textures.projectile()));
        engine.install(new ProjectileSystem());
        engine.install(new WaveSystem(level, Textures.bruteFrames(),
                Textures.shooterFrames(), 7L));
        engine.install(new Game());

        engine.start();
        try {
            Game game = engine.services().require(Game.class);
            game.startNewRun();
            engine.tick(0.1);

            assertEquals(GameState.PLAYING, session.state());
            assertEquals(1, session.wave());
            assertFalse(engine.world().query(Enemy.class).isEmpty());
            int enemies = engine.world().query(Enemy.class).size();

            var testEnemy = EnemyFactory.spawn(engine.world(), Enemy.brute(0f),
                    new Vec3(player.position().x(), 0f, player.position().z() + 2f),
                    Textures.bruteFrames(), 1f);
            Enemy enemyState = engine.world().require(testEnemy, Enemy.class);
            enemyState.receiveDamage(70f);
            source.pressShoot();
            engine.tick(0.02);
            source.releaseShoot();

            assertFalse(engine.world().isAlive(testEnemy));
            assertTrue(session.score() >= Enemy.BRUTE_SCORE);
            assertTrue(session.kills() >= 1);

            game.pause();
            engine.tick(0.2);
            assertEquals(GameState.PAUSED, session.state());
            assertEquals(enemies, engine.world().query(Enemy.class).size());

            game.resume();
            assertEquals(GameState.PLAYING, session.state());

            player.receiveDamage(Player.MAX_HEALTH + 1);
            engine.tick(0.02);
            assertEquals(GameState.GAME_OVER, session.state());

            session.initials("XYZ");
            assertTrue(game.saveScore());
            assertEquals(GameState.SCORES, session.state());
            assertEquals("XYZ", table.entries().get(0).initials());
            assertTrue(java.nio.file.Files.exists(temp.resolve("scores.dat")));

            game.startNewRun();
            assertEquals(GameState.PLAYING, session.state());
            assertTrue(engine.world().query(Enemy.class).isEmpty());

            engine.tick(0.1);
            assertFalse(engine.world().query(Enemy.class).isEmpty());
        } finally {
            engine.stop();
        }
    }

    private static final class FakeInputSource implements InputSource {

        private boolean captured;
        private boolean shootPressed;
        private float mouseX;
        private float mouseY;

        void pressShoot() {
            shootPressed = true;
        }

        void releaseShoot() {
            shootPressed = false;
        }

        @Override
        public boolean isKeyDown(Key key) {
            return false;
        }

        @Override
        public boolean wasKeyPressed(Key key) {
            return false;
        }

        @Override
        public boolean isMouseDown(MouseButton button) {
            return false;
        }

        @Override
        public boolean wasMousePressed(MouseButton button) {
            return shootPressed && button == MouseButton.LEFT;
        }

        @Override
        public boolean wasMouseReleased(MouseButton button) {
            return false;
        }

        @Override
        public float mouseX() {
            return mouseX;
        }

        @Override
        public float mouseY() {
            return mouseY;
        }

        @Override
        public float mouseDeltaX() {
            return 0;
        }

        @Override
        public float mouseDeltaY() {
            return 0;
        }

        @Override
        public float scrollDelta() {
            return 0;
        }

        @Override
        public void setCursorCaptured(boolean captured) {
            this.captured = captured;
        }

        @Override
        public boolean isCursorCaptured() {
            return captured;
        }
    }
}

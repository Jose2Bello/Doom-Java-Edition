package doom.app;

import doom.audio.SilentSoundPlayer;
import doom.audio.SoundPlayer;
import doom.input.GameControls;
import doom.model.Effect;
import doom.model.Enemy;
import doom.model.EnemyFactory;
import doom.model.Level;
import doom.model.Player;
import doom.model.Weapon;
import doom.systems.EnemySystem;
import doom.systems.PlayerSystem;
import doom.view.EnemyTextures;
import doom.view.Textures;
import mandarina.collision.CollisionModule;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.input.Input;
import mandarina.input.InputSource;
import mandarina.input.Key;
import mandarina.input.MouseButton;
import mandarina.math.Vec3;
import mandarina.render.Assets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplodingCatSystemTest {

    @Test
    void explodesNearThePlayerAndDealsDamage() {
        Engine engine = newEngine();
        try {
            Player player = engine.services().require(Player.class);
            EnemyFactory.spawn(engine.world(), Enemy.exploder(3f),
                    new Vec3(0f, 0f, 1f), Textures.bruteFrames(), 1f);

            for (int i = 0; i < 30; i++) {
                engine.tick(0.1);
            }

            assertTrue(player.health() < Player.MAX_HEALTH,
                    "El gato explosivo debía dañar al jugador al detonar");
            assertTrue(engine.world().query(Enemy.class).isEmpty(),
                    "El gato explosivo debía desaparecer tras detonar");
            assertTrue(engine.world().query(Effect.class).isEmpty(),
                    "La explosión debía retirarse al terminar su animación");
        } finally {
            engine.stop();
        }
    }

    @Test
    void killingItBeforeTheFusePreventsTheExplosion() {
        Engine engine = newEngine();
        try {
            Player player = engine.services().require(Player.class);
            var entity = EnemyFactory.spawn(engine.world(), Enemy.exploder(3f),
                    new Vec3(0f, 0f, 1f), Textures.bruteFrames(), 1f);

            engine.tick(0.1);
            Enemy enemy = engine.world().require(entity, Enemy.class);
            assertTrue(enemy.fuseBurning(), "La mecha debía encenderse al acercarse");
            enemy.receiveDamage(Enemy.EXPLODER_SCORE * 10f);

            for (int i = 0; i < 30; i++) {
                engine.tick(0.1);
            }

            assertEquals(Player.MAX_HEALTH, player.health(),
                    "Matar al gato antes de tiempo debía evitar la explosión");
        } finally {
            engine.stop();
        }
    }

    private Engine newEngine() {
        Engine engine = new Engine(EngineConfig.builder().metrics(false).build());
        Level level = new Level();
        Vec3 spawn = level.build(engine.world());
        Player player = new Player(spawn);
        player.yaw(level.spawnYaw());
        GameSession session = new GameSession();
        session.startRun();

        engine.services().register(Level.class, level);
        engine.services().register(Player.class, player);
        engine.services().register(Weapon.class, new Weapon());
        engine.services().register(GameSession.class, session);
        engine.services().register(SoundPlayer.class, new SilentSoundPlayer());
        engine.services().register(Input.class, new Input(new NoInput(), GameControls.inputMap()));
        engine.install(new CollisionModule());
        engine.install(new PlayerSystem());
        engine.install(new EnemySystem(Textures.projectile(),
                new EnemyTextures(new Assets()).explosionFrames()));

        engine.start();
        return engine;
    }

    private static final class NoInput implements InputSource {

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
            return false;
        }

        @Override
        public boolean wasMouseReleased(MouseButton button) {
            return false;
        }

        @Override
        public float mouseX() {
            return 0;
        }

        @Override
        public float mouseY() {
            return 0;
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
        }

        @Override
        public boolean isCursorCaptured() {
            return false;
        }
    }
}

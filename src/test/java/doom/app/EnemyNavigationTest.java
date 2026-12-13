package doom.app;

import doom.audio.SilentSoundPlayer;
import doom.audio.SoundPlayer;
import doom.input.GameControls;
import doom.model.Enemy;
import doom.model.EnemyFactory;
import doom.model.Level;
import doom.model.Player;
import doom.model.SpawnGate;
import doom.model.Weapon;
import doom.systems.EnemySystem;
import doom.systems.PlayerSystem;
import doom.systems.ProjectileSystem;
import doom.view.Textures;
import mandarina.collision.CollisionModule;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import mandarina.input.Input;
import mandarina.input.InputSource;
import mandarina.input.Key;
import mandarina.input.MouseButton;
import mandarina.math.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprueba que los enemigos salen del anillo, caen al patio, suben rampas y
 * llegan a atacar al jugador sin quedarse atascados en los bordes.
 */
class EnemyNavigationTest {

    @Test
    void brutesReachThePlayerFromEveryGate() {
        for (String gateName : List.of("N1", "N2", "E1", "E2", "S1", "S2", "W1", "W2")) {
            Engine engine = newEngine();
            try {
                Level level = engine.services().require(Level.class);
                SpawnGate gate = level.gates().stream()
                        .filter(candidate -> candidate.name().equals(gateName))
                        .findFirst()
                        .orElseThrow();
                runUntilDamage(engine, gate.spawn(), 150,
                        "El bruto del portón " + gateName + " no llegó a atacar al jugador");
            } finally {
                engine.stop();
            }
        }
    }

    @Test
    void aBruteClimbsTheRampWhenThePlayerWaitsAbove() {
        Engine engine = newEngine();
        try {
            Player player = engine.services().require(Player.class);
            player.position(new Vec3(0f, 2.9f, -15f));

            runUntilDamage(engine, new Vec3(0f, 0f, -4f), 180,
                    "El bruto no subió la rampa para atacar al jugador");
        } finally {
            engine.stop();
        }
    }

    @Test
    void brutesCrossTheArenaToReachTheOppositeTerrace() {
        List<Vec3> playerSpots = List.of(
                new Vec3(0f, 2.9f, 15f),
                new Vec3(15f, 2.9f, 0f),
                new Vec3(0f, 2.9f, -15f),
                new Vec3(-15f, 2.9f, 0f));
        List<String> gateNames = List.of("N1", "W1", "S1", "E1");

        for (int i = 0; i < playerSpots.size(); i++) {
            Engine engine = newEngine();
            try {
                Player player = engine.services().require(Player.class);
                player.position(playerSpots.get(i));
                Level level = engine.services().require(Level.class);
                String gateName = gateNames.get(i);
                SpawnGate gate = level.gates().stream()
                        .filter(candidate -> candidate.name().equals(gateName))
                        .findFirst()
                        .orElseThrow();
                runUntilDamage(engine, gate.spawn(), 300,
                        "El bruto del portón " + gateName
                                + " no cruzó la arena hasta la pasarela opuesta");
            } finally {
                engine.stop();
            }
        }
    }

    @Test
    void shootersReachThePlayerFromEveryGate() {
        for (String gateName : List.of("N1", "N2", "E1", "E2", "S1", "S2", "W1", "W2")) {
            Engine engine = newEngine();
            try {
                Player player = engine.services().require(Player.class);
                Level level = engine.services().require(Level.class);
                SpawnGate gate = level.gates().stream()
                        .filter(candidate -> candidate.name().equals(gateName))
                        .findFirst()
                        .orElseThrow();

                EnemyFactory.spawn(engine.world(), Enemy.shooter(4f),
                        gate.spawn(), Textures.shooterFrames(), 5f);

                for (int i = 0; i < 240; i++) {
                    engine.tick(0.1);
                }

                assertTrue(player.health() < Player.MAX_HEALTH,
                        "El tirador del portón " + gateName + " no alcanzó al jugador");
            } finally {
                engine.stop();
            }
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
        engine.install(new EnemySystem(Textures.projectile()));
        engine.install(new ProjectileSystem());

        engine.start();
        return engine;
    }

    private void runUntilDamage(Engine engine, Vec3 enemyGround, int ticks, String message) {
        Player player = engine.services().require(Player.class);
        EnemyFactory.spawn(engine.world(), Enemy.brute(5.5f),
                enemyGround, Textures.bruteFrames(), 6f);

        for (int i = 0; i < ticks; i++) {
            engine.tick(0.1);
        }

        assertTrue(player.health() < Player.MAX_HEALTH, message);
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

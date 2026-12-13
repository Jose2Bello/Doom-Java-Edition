package doom.app;

import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.Enemy;
import doom.systems.EnemyAudioSystem;
import mandarina.core.Engine;
import mandarina.core.EngineConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyAudioSystemTest {

    @Test
    void chipiLoopFollowsPresenceAndGameState() {
        Engine engine = new Engine(EngineConfig.builder().metrics(false).build());
        GameSession session = new GameSession();
        FakeSoundPlayer sounds = new FakeSoundPlayer();
        engine.services().register(GameSession.class, session);
        engine.services().register(SoundPlayer.class, sounds);
        engine.install(new EnemyAudioSystem());

        engine.start();
        try {
            session.startRun();
            engine.tick(0.1);
            assertFalse(sounds.looping, "Sin Chipis no debe sonar el bucle");

            var chipi = engine.world().create();
            engine.world().add(chipi, Enemy.shooter(4f));
            engine.tick(0.1);
            assertTrue(sounds.looping, "Con un Chipi vivo debe empezar el bucle");
            assertEquals(Sound.CHIPI, sounds.loopSound);

            session.state(GameState.PAUSED);
            engine.tick(0.1);
            assertFalse(sounds.looping, "En pausa debe detenerse el bucle");

            session.state(GameState.PLAYING);
            engine.tick(0.1);
            assertTrue(sounds.looping, "Al reanudar debe volver el bucle");

            Enemy enemy = engine.world().require(chipi, Enemy.class);
            enemy.receiveDamage(100f);
            engine.tick(0.1);
            assertFalse(sounds.looping, "Al morir el último Chipi debe parar el bucle");
        } finally {
            engine.stop();
        }
    }

    @Test
    void otherEnemiesDoNotStartTheChipiLoop() {
        Engine engine = new Engine(EngineConfig.builder().metrics(false).build());
        GameSession session = new GameSession();
        FakeSoundPlayer sounds = new FakeSoundPlayer();
        engine.services().register(GameSession.class, session);
        engine.services().register(SoundPlayer.class, sounds);
        engine.install(new EnemyAudioSystem());

        engine.start();
        try {
            session.startRun();
            engine.world().add(engine.world().create(), Enemy.brute(4f));
            engine.world().add(engine.world().create(), Enemy.exploder(4f));
            engine.tick(0.1);
            assertFalse(sounds.looping);
        } finally {
            engine.stop();
        }
    }

    private static final class FakeSoundPlayer implements SoundPlayer {

        private Sound loopSound;
        private boolean looping;

        @Override
        public void play(Sound sound) {
        }

        @Override
        public void playLoop(Sound sound, String key) {
            loopSound = sound;
            looping = true;
        }

        @Override
        public void stopLoop(String key) {
            looping = false;
        }
    }
}

package doom.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {

    @Test
    void startRunResetsAndIncrementsRunId() {
        GameSession session = new GameSession();
        session.addScore(500);
        session.addKill();
        session.nextWave();

        session.startRun();

        assertEquals(GameState.PLAYING, session.state());
        assertEquals(0, session.score());
        assertEquals(0, session.wave());
        assertEquals(0, session.kills());
        assertFalse(session.scoreSaved());
        assertEquals(1, session.runId());

        session.startRun();
        assertEquals(2, session.runId());
    }

    @Test
    void initialsCycleWithinTheAlphabet() {
        GameSession session = new GameSession();
        session.initials("AZZ");
        session.initialSlot(0);

        session.cycleInitial(1);
        assertEquals("BZZ", session.initials());

        session.cycleInitial(-1);
        assertEquals("AZZ", session.initials());

        session.initialSlot(1);
        session.cycleInitial(1);
        assertEquals("AAZ", session.initials());
    }

    @Test
    void initialSlotWraps() {
        GameSession session = new GameSession();
        session.initialSlot(2);

        session.moveInitialSlot(1);
        assertEquals(0, session.initialSlot());

        session.moveInitialSlot(-1);
        assertEquals(2, session.initialSlot());
    }

    @Test
    void timersDecreaseAndClampToZero() {
        GameSession session = new GameSession();
        session.hitMarker(0.2f);
        session.flashDamage(0.3f);
        session.waveBanner(0.1f);

        session.update(0.15f);

        assertEquals(0.05f, session.hitMarker(), 1e-6f);
        assertEquals(0.15f, session.damageFlash(), 1e-6f);
        assertEquals(0, session.waveBanner(), 1e-6f);

        session.update(1f);
        assertEquals(0, session.hitMarker(), 1e-6f);
        assertEquals(0, session.damageFlash(), 1e-6f);
    }

    @Test
    void scoreAndKillsAccumulate() {
        GameSession session = new GameSession();
        session.addScore(100);
        session.addScore(50);
        session.addKill();

        assertEquals(150, session.score());
        assertEquals(1, session.kills());
    }

    @Test
    void invalidInitialsAreRejected() {
        GameSession session = new GameSession();

        assertThrows(IllegalArgumentException.class, () -> session.initials("AB"));
        assertThrows(IllegalArgumentException.class, () -> session.initials("A1B"));
    }
}

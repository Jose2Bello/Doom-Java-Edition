package doom.score;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreEntryTest {

    @Test
    void normalizesInitialsToUppercase() {
        ScoreEntry entry = new ScoreEntry("abc", 1200, 3, 0);

        assertEquals("ABC", entry.initials());
    }

    @Test
    void rejectsInvalidInitials() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("AB", 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("A1B", 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("ABC ", 1, 1, 0));
    }

    @Test
    void rejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("ABC", -1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ScoreEntry("ABC", 1, -1, 0));
    }

    @Test
    void formatsTheDate() {
        long timestamp = Instant.parse("2026-12-12T12:00:00Z").toEpochMilli();

        assertTrue(new ScoreEntry("ABC", 1, 1, timestamp).formattedDate()
                .matches("\\d{4}-\\d{2}-\\d{2}"));
    }
}

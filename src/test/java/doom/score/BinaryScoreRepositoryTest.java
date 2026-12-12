package doom.score;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BinaryScoreRepositoryTest {

    @TempDir
    Path temp;

    @Test
    void missingFileReturnsEmptyTable() {
        BinaryScoreRepository repository = new BinaryScoreRepository(file("scores.dat"));

        assertTrue(repository.load().isEmpty());
    }

    @Test
    void roundTripsEntriesInOrder() {
        BinaryScoreRepository repository = new BinaryScoreRepository(file("scores.dat"), 10);
        repository.save(List.of(
                new ScoreEntry("BBB", 200, 2, 20),
                new ScoreEntry("AAA", 500, 4, 10),
                new ScoreEntry("CCC", 100, 1, 30)));

        List<ScoreEntry> loaded = repository.load();

        assertEquals(3, loaded.size());
        assertEquals("AAA", loaded.get(0).initials());
        assertEquals(500, loaded.get(0).score());
        assertEquals("BBB", loaded.get(1).initials());
        assertEquals("CCC", loaded.get(2).initials());
    }

    @Test
    void addKeepsOnlyTheBestEntries() {
        BinaryScoreRepository repository = new BinaryScoreRepository(file("scores.dat"), 3);

        repository.add(new ScoreEntry("AAA", 10, 1, 1));
        repository.add(new ScoreEntry("BBB", 30, 3, 2));
        repository.add(new ScoreEntry("CCC", 20, 2, 3));
        List<ScoreEntry> result = repository.add(new ScoreEntry("DDD", 5, 1, 4));

        assertEquals(3, result.size());
        assertEquals("BBB", result.get(0).initials());
        assertEquals("CCC", result.get(1).initials());
        assertEquals("AAA", result.get(2).initials());
    }

    @Test
    void saveCreatesParentDirectories() {
        Path nested = temp.resolve("a").resolve("b").resolve("scores.dat");
        BinaryScoreRepository repository = new BinaryScoreRepository(nested);

        repository.save(List.of(new ScoreEntry("AAA", 1, 1, 1)));

        assertTrue(Files.exists(nested));
    }

    @Test
    void corruptFileIsBackedUpAndIgnored() throws IOException {
        Path file = file("scores.dat");
        Files.writeString(file, "esto no es una tabla binaria");
        BinaryScoreRepository repository = new BinaryScoreRepository(file);

        List<ScoreEntry> loaded = repository.load();

        assertTrue(loaded.isEmpty());
        assertFalse(Files.exists(file));
        assertTrue(Files.exists(file.resolveSibling("scores.dat.bak")));
    }

    @Test
    void saveDoesNotLeaveTheTemporaryFile() {
        Path file = file("scores.dat");
        BinaryScoreRepository repository = new BinaryScoreRepository(file);

        repository.save(List.of(new ScoreEntry("AAA", 1, 1, 1)));

        assertTrue(Files.exists(file));
        assertFalse(Files.exists(file.resolveSibling("scores.dat.tmp")));
    }

    private Path file(String name) {
        return temp.resolve(name);
    }
}

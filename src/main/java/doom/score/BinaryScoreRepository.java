package doom.score;

import mandarina.core.EngineLog;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Tabla de puntuaciones en un archivo binario.
 *
 * <p>Formato: número mágico, versión, cantidad de entradas y, por cada una,
 * iniciales en UTF, puntuación, oleada y marca de tiempo. La escritura usa un
 * archivo temporal y un movimiento atómico cuando el sistema lo permite.</p>
 *
 * <p>La ruta por defecto es {@code ~/.doom-java-edition/scores.dat}; se puede
 * cambiar con la propiedad {@code doom.scores}.</p>
 */
public final class BinaryScoreRepository implements ScoreRepository {

    /** Número máximo de entradas por defecto. */
    public static final int DEFAULT_MAX_ENTRIES = 10;

    private static final int MAGIC = 0x444F4F4D; // DOOM
    private static final int VERSION = 1;
    private static final int MAX_REASONABLE_ENTRIES = 1000;

    private static final Comparator<ScoreEntry> ORDER =
            Comparator.comparingInt(ScoreEntry::score).reversed()
                    .thenComparing(ScoreEntry::initials);

    private final Path file;
    private final int maxEntries;

    /** Crea el repositorio en la ruta por defecto. */
    public BinaryScoreRepository() {
        this(defaultPath(), DEFAULT_MAX_ENTRIES);
    }

    /**
     * @param file archivo de puntuaciones
     */
    public BinaryScoreRepository(Path file) {
        this(file, DEFAULT_MAX_ENTRIES);
    }

    /**
     * @param file       archivo de puntuaciones
     * @param maxEntries máximo de entradas conservadas
     */
    public BinaryScoreRepository(Path file, int maxEntries) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath();
        if (maxEntries < 1) {
            throw new IllegalArgumentException("El máximo de entradas debe ser positivo: " + maxEntries);
        }
        this.maxEntries = maxEntries;
    }

    /** @return ruta por defecto del archivo de puntuaciones */
    public static Path defaultPath() {
        String override = System.getProperty("doom.scores");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        return Path.of(System.getProperty("user.home"), ".doom-java-edition", "scores.dat");
    }

    /** @return archivo usado por este repositorio */
    public Path file() {
        return file;
    }

    @Override
    public int maxEntries() {
        return maxEntries;
    }

    @Override
    public List<ScoreEntry> load() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            int magic = input.readInt();
            int version = input.readInt();
            int count = input.readInt();
            if (magic != MAGIC || version != VERSION
                    || count < 0 || count > MAX_REASONABLE_ENTRIES) {
                throw new IOException("Cabecera de puntuaciones inválida");
            }

            List<ScoreEntry> entries = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                String initials = input.readUTF();
                int score = input.readInt();
                int wave = input.readInt();
                long timestamp = input.readLong();
                entries.add(new ScoreEntry(initials, score, wave, timestamp));
            }
            return trim(entries);
        } catch (IOException | RuntimeException e) {
            EngineLog.error("scores", "no se pudo leer '" + file + "': " + e.getMessage());
            backupCorruptFile();
            return List.of();
        }
    }

    @Override
    public void save(List<ScoreEntry> entries) {
        Objects.requireNonNull(entries, "entries");
        List<ScoreEntry> ordered = trim(entries);
        Path parent = file.getParent();
        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temp)))) {
                output.writeInt(MAGIC);
                output.writeInt(VERSION);
                output.writeInt(ordered.size());
                for (ScoreEntry entry : ordered) {
                    output.writeUTF(entry.initials());
                    output.writeInt(entry.score());
                    output.writeInt(entry.wave());
                    output.writeLong(entry.timestamp());
                }
            }
            moveIntoPlace(temp);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar '" + file + "'", e);
        }
    }

    @Override
    public List<ScoreEntry> add(ScoreEntry entry) {
        Objects.requireNonNull(entry, "entry");
        List<ScoreEntry> updated = new ArrayList<>(load());
        updated.add(entry);
        List<ScoreEntry> trimmed = trim(updated);
        save(trimmed);
        return trimmed;
    }

    private List<ScoreEntry> trim(List<ScoreEntry> entries) {
        return entries.stream()
                .sorted(ORDER)
                .limit(maxEntries)
                .toList();
    }

    private void moveIntoPlace(Path temp) throws IOException {
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void backupCorruptFile() {
        try {
            if (Files.exists(file)) {
                Path backup = file.resolveSibling(file.getFileName() + ".bak");
                Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            EngineLog.error("scores", "no se pudo respaldar '" + file + "': " + e.getMessage());
        }
    }
}

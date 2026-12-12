package doom.score;

import java.util.List;
import java.util.Objects;

/**
 * Caché en memoria de la tabla de puntuaciones.
 *
 * <p>Evita leer el archivo en cada frame. Se registra como servicio y se
 * recarga cuando se guarda una entrada nueva.</p>
 */
public final class HighScoreTable {

    private final ScoreRepository repository;
    private List<ScoreEntry> entries;

    /**
     * @param repository persistencia de puntuaciones
     */
    public HighScoreTable(ScoreRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.entries = List.copyOf(repository.load());
    }

    /** @return entradas actuales, ordenadas de mayor a menor */
    public List<ScoreEntry> entries() {
        return entries;
    }

    /** @return mejor puntuación, o 0 si la tabla está vacía */
    public int bestScore() {
        return entries.isEmpty() ? 0 : entries.get(0).score();
    }

    /**
     * Añade una entrada y recarga la caché.
     *
     * @param entry entrada nueva
     * @return tabla resultante
     */
    public List<ScoreEntry> add(ScoreEntry entry) {
        entries = List.copyOf(repository.add(entry));
        return entries;
    }

    /** Vuelve a leer la tabla desde el repositorio. */
    public void reload() {
        entries = List.copyOf(repository.load());
    }
}

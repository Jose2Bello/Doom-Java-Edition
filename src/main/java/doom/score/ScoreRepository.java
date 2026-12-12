package doom.score;

import java.util.List;

/** Contrato de persistencia de la tabla de puntuaciones. */
public interface ScoreRepository {

    /** @return la tabla cargada, ordenada de mayor a menor */
    List<ScoreEntry> load();

    /**
     * Guarda la tabla indicada.
     *
     * @param entries entradas a guardar
     */
    void save(List<ScoreEntry> entries);

    /**
     * Añade una entrada, ordena, recorta y guarda.
     *
     * @param entry entrada nueva
     * @return la tabla resultante
     */
    List<ScoreEntry> add(ScoreEntry entry);

    /** @return número máximo de entradas que conserva la tabla */
    int maxEntries();
}

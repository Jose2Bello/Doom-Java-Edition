package doom.score;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Entrada de la tabla de puntuaciones.
 *
 * @param initials  tres letras A-Z
 * @param score     puntuación
 * @param wave      oleada alcanzada
 * @param timestamp instante en milisegundos
 */
public record ScoreEntry(String initials, int score, int wave, long timestamp) {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ScoreEntry {
        Objects.requireNonNull(initials, "initials");
        String normalized = initials.toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Las iniciales deben ser tres letras A-Z: " + initials);
        }
        if (score < 0) {
            throw new IllegalArgumentException("La puntuación no puede ser negativa: " + score);
        }
        if (wave < 0) {
            throw new IllegalArgumentException("La oleada no puede ser negativa: " + wave);
        }
        initials = normalized;
    }

    /** @return fecha corta para mostrar en la tabla */
    public String formattedDate() {
        return DATE.format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()));
    }
}

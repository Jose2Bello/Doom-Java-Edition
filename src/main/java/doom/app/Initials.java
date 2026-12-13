package doom.app;

import java.util.Locale;
import java.util.Objects;

/** Iniciales de tres letras y letra seleccionada. */
final class Initials {

    private String value = "AAA";
    private int slot;

    String value() {
        return value;
    }

    void value(String value) {
        this.value = normalize(value);
    }

    int slot() {
        return slot;
    }

    void slot(int slot) {
        this.slot = Math.max(0, Math.min(2, slot));
    }

    /**
     * Cambia la letra seleccionada.
     *
     * @param delta +1 o -1
     */
    void cycle(int delta) {
        char[] chars = value.toCharArray();
        int index = chars[slot] - 'A';
        index = Math.floorMod(index + delta, 26);
        chars[slot] = (char) ('A' + index);
        value = new String(chars);
    }

    /**
     * Mueve el selector de letra.
     *
     * @param delta +1 o -1
     */
    void moveSlot(int delta) {
        slot = Math.floorMod(slot + delta, 3);
    }

    /** Vuelve las iniciales a {@code AAA}. */
    void reset() {
        value = "AAA";
        slot = 0;
    }

    private static String normalize(String value) {
        Objects.requireNonNull(value, "initials");
        String upper = value.toUpperCase(Locale.ROOT);
        if (!upper.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Las iniciales deben ser tres letras A-Z: " + value);
        }
        return upper;
    }
}

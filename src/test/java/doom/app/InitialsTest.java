package doom.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InitialsTest {

    @Test
    void valueIsNormalizedToUpperCase() {
        Initials initials = new Initials();

        initials.value("abc");

        assertEquals("ABC", initials.value());
    }

    @Test
    void invalidValueIsRejected() {
        Initials initials = new Initials();

        assertThrows(IllegalArgumentException.class, () -> initials.value("AB"));
        assertThrows(IllegalArgumentException.class, () -> initials.value("A1B"));
    }

    @Test
    void cycleWrapsWithinTheAlphabet() {
        Initials initials = new Initials();
        initials.value("AZZ");
        initials.slot(0);

        initials.cycle(1);
        assertEquals("BZZ", initials.value());

        initials.cycle(-1);
        assertEquals("AZZ", initials.value());
    }

    @Test
    void slotIsClampedAndWraps() {
        Initials initials = new Initials();

        initials.slot(5);
        assertEquals(2, initials.slot());

        initials.slot(-1);
        assertEquals(0, initials.slot());

        initials.moveSlot(-1);
        assertEquals(2, initials.slot());
    }
}

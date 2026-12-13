package doom.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UiFeedbackTest {

    @Test
    void timersDecreaseAndClampToZero() {
        UiFeedback feedback = new UiFeedback();
        feedback.hitMarker(0.2f);
        feedback.flashDamage(0.3f);
        feedback.waveBanner(0.1f);

        feedback.update(0.15f);

        assertEquals(0.05f, feedback.hitMarker(), 1e-6f);
        assertEquals(0.15f, feedback.damageFlash(), 1e-6f);
        assertEquals(0, feedback.waveBanner(), 1e-6f);
    }

    @Test
    void negativeDurationsClampToZero() {
        UiFeedback feedback = new UiFeedback();

        feedback.hitMarker(-1f);
        feedback.flashDamage(-1f);
        feedback.waveBanner(-1f);

        assertEquals(0, feedback.hitMarker(), 1e-6f);
        assertEquals(0, feedback.damageFlash(), 1e-6f);
        assertEquals(0, feedback.waveBanner(), 1e-6f);
    }

    @Test
    void invalidDeltaIsIgnored() {
        UiFeedback feedback = new UiFeedback();
        feedback.hitMarker(1f);

        feedback.update(Float.NaN);
        feedback.update(-1f);

        assertEquals(1f, feedback.hitMarker(), 1e-6f);
    }

    @Test
    void resetClearsAllTimers() {
        UiFeedback feedback = new UiFeedback();
        feedback.hitMarker(1f);
        feedback.flashDamage(1f);
        feedback.waveBanner(1f);

        feedback.reset();

        assertEquals(0, feedback.hitMarker(), 1e-6f);
        assertEquals(0, feedback.damageFlash(), 1e-6f);
        assertEquals(0, feedback.waveBanner(), 1e-6f);
    }
}

package doom.app;

/** Temporizadores visuales del HUD: impacto, daño y aviso de oleada. */
final class UiFeedback {

    private float hitMarker;
    private float damageFlash;
    private float waveBanner;

    float hitMarker() {
        return hitMarker;
    }

    void hitMarker(float seconds) {
        hitMarker = Math.max(0, seconds);
    }

    float damageFlash() {
        return damageFlash;
    }

    void flashDamage(float seconds) {
        damageFlash = Math.max(0, seconds);
    }

    float waveBanner() {
        return waveBanner;
    }

    void waveBanner(float seconds) {
        waveBanner = Math.max(0, seconds);
    }

    /** Reinicia los temporizadores. */
    void reset() {
        hitMarker = 0;
        damageFlash = 0;
        waveBanner = 0;
    }

    /**
     * Avanza los temporizadores.
     *
     * @param deltaSeconds tiempo real del frame
     */
    void update(float deltaSeconds) {
        if (!Float.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }
        hitMarker = Math.max(0, hitMarker - deltaSeconds);
        damageFlash = Math.max(0, damageFlash - deltaSeconds);
        waveBanner = Math.max(0, waveBanner - deltaSeconds);
    }
}

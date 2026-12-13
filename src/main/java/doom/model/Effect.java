package doom.model;

/**
 * Efecto visual con una duración corta.
 *
 * <p>Se usa para explosiones: la entidad lleva un sprite animado y este
 * componente indica cuándo debe desaparecer.</p>
 */
public final class Effect {

    private float life;

    /**
     * @param life segundos que permanece visible
     */
    public Effect(float life) {
        if (!(life > 0f) || !Float.isFinite(life)) {
            throw new IllegalArgumentException("La duración debe ser finita y mayor que cero: " + life);
        }
        this.life = life;
    }

    /** @return segundos restantes */
    public float life() {
        return life;
    }

    /**
     * @param deltaSeconds tiempo del paso fijo
     */
    public void consume(float deltaSeconds) {
        if (deltaSeconds > 0f && Float.isFinite(deltaSeconds)) {
            life = Math.max(0f, life - deltaSeconds);
        }
    }

    /** @return {@code true} si ya debe eliminarse */
    public boolean expired() {
        return life <= 0f;
    }
}

package doom.model;

/**
 * Composición de una oleada.
 *
 * <p>La primera oleada es solo de brutos. A partir de la segunda se añaden
 * tiradores y el total crece con la oleada.</p>
 *
 * @param brutes   número de brutos
 * @param shooters número de tiradores
 */
public record WavePlan(int brutes, int shooters) {

    public WavePlan {
        if (brutes < 0 || shooters < 0) {
            throw new IllegalArgumentException("La oleada no puede tener cantidades negativas");
        }
    }

    /**
     * @param wave número de oleada, empezando en 1
     * @return composición de esa oleada
     */
    public static WavePlan forWave(int wave) {
        if (wave < 1) {
            throw new IllegalArgumentException("La oleada debe ser mayor o igual que 1: " + wave);
        }
        int total = Math.min(1 + wave, 14);
        int shooters = wave >= 2 ? Math.min(1 + wave / 3, 5) : 0;
        int brutes = Math.max(1, total - shooters);
        return new WavePlan(brutes, shooters);
    }

    /** @return número total de enemigos */
    public int total() {
        return brutes + shooters;
    }
}

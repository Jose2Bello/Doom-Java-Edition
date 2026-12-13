package doom.app;

/** Contadores de la partida en curso. */
final class RunStats {

    private int score;
    private int wave;
    private int kills;
    private int runId;
    private boolean scoreSaved;

    int score() {
        return score;
    }

    void addScore(int amount) {
        if (amount > 0) {
            score += amount;
        }
    }

    int wave() {
        return wave;
    }

    void nextWave() {
        wave++;
    }

    int kills() {
        return kills;
    }

    void addKill() {
        kills++;
    }

    int runId() {
        return runId;
    }

    boolean scoreSaved() {
        return scoreSaved;
    }

    void scoreSaved(boolean scoreSaved) {
        this.scoreSaved = scoreSaved;
    }

    /** Reinicia los contadores y empieza una partida nueva. */
    void reset() {
        score = 0;
        wave = 0;
        kills = 0;
        scoreSaved = false;
        runId++;
    }
}

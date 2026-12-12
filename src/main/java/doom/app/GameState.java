package doom.app;

/** Estados de la aplicación y de la partida. */
public enum GameState {

    /** Menú principal; la simulación está pausada. */
    MENU,

    /** Partida en curso. */
    PLAYING,

    /** Partida pausada por el jugador. */
    PAUSED,

    /** El jugador ha muerto; toca guardar puntuación. */
    GAME_OVER,

    /** Tabla de mejores puntuaciones. */
    SCORES,

    /** Pantalla de controles. */
    CONTROLS
}

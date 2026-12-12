package doom;

import mandarina.math.Vec3;

/**
 * Estado de un enemigo.
 *
 * <p>Dos tipos con estadisticas distintas: el bruto golpea de cerca y el
 * tirador dispara proyectiles a distancia.</p>
 */
public final class Enemigo {

    /** Dano que aplica el bruto. */
    public static final float DANO_BRUTO = 12f;
    /** Dano del proyectil del tirador. */
    public static final float DANO_TIRADOR = 8f;

    private final Tipo tipo;
    private final float velocidad;
    private final float vidaMax;
    private final float vida;
    private final float dano;
    private final float enfriamientoBase;
    private final float rango;

    private Estado estado = Estado.PERSEGUIR;
    private float enfriamiento;

    private Enemigo(Tipo tipo, float velocidad, float vida, float dano,
            float enfriamiento, float rango) {
        this.tipo = tipo;
        this.velocidad = velocidad;
        this.vidaMax = vida;
        this.vida = vida;
        this.dano = dano;
        this.enfriamientoBase = enfriamiento;
        this.enfriamiento = enfriamiento;
        this.rango = rango;
    }

    /**
     * Bruto: rapido, resistente y de corto alcance.
     *
     * @param velocidad velocidad de persecucion
     * @return enemigo configurado
     */
    public static Enemigo bruto(float velocidad) {
        return new Enemigo(Tipo.BRUTO, velocidad, 80f, DANO_BRUTO, 1f, 2f);
    }

    /**
     * Tirador: lento, fragil y de largo alcance.
     *
     * @param velocidad velocidad de reposicionamiento
     * @return enemigo configurado
     */
    public static Enemigo tirador(float velocidad) {
        return new Enemigo(Tipo.TIRADOR, velocidad, 50f, DANO_TIRADOR, 2f, 8f);
    }

    public Tipo tipo() {
        return tipo;
    }

    public float velocidad() {
        return velocidad;
    }

    public float vida() {
        return vida;
    }

    public float vidaMax() {
        return vidaMax;
    }

    public float dano() {
        return dano;
    }

    public float rango() {
        return rango;
    }

    public Estado estado() {
        return estado;
    }

    public void estado(Estado nuevo) {
        this.estado = nuevo;
    }

    /**
     * Consume tiempo de enfriamiento y avisa cuando toca atacar.
     *
     * @param dt segundos del paso fijo
     * @return {@code true} si el ataque esta listo
     */
    public boolean atacar(float dt) {
        enfriamiento -= dt;
        if (enfriamiento <= 0f) {
            enfriamiento = enfriamientoBase;
            return true;
        }
        return false;
    }

    /** Posicion del centro del cuerpo a partir de la altura del sprite. */
    public static Vec3 centro(Vec3 suelo) {
        return new Vec3(suelo.x(), 0.8f, suelo.z());
    }

    /** Tipos de enemigo. */
    public enum Tipo {
        BRUTO,
        TIRADOR
    }

    /** Estados posibles del enemigo. */
    public enum Estado {
        PERSEGUIR,
        ATACAR,
        MUERTO
    }
}

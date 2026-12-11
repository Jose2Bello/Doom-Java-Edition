package doom;

import mandarina.math.Vec3;

/**
 * Estado de un enemigo.
 *
 * <p>El estado queda explicito para poder sumar ataque, muerte y aparicion sin
 * cambiar la firma del sistema.</p>
 */
public final class Enemigo {

    /** Vida maxima del bruto. */
    public static final float VIDA_MAX = 80f;
    /** Dano que aplica cada golpe. */
    public static final float DANO = 12f;

    private static final float ENFRIAMIENTO = 1f;

    private final float velocidad;
    private final float vida;

    private Estado estado = Estado.PERSEGUIR;
    private float enfriamiento = ENFRIAMIENTO;

    public Enemigo(float velocidad) {
        this.velocidad = velocidad;
        this.vida = VIDA_MAX;
    }

    public float velocidad() {
        return velocidad;
    }

    public float vida() {
        return vida;
    }

    public Estado estado() {
        return estado;
    }

    public void estado(Estado nuevo) {
        this.estado = nuevo;
    }

    /**
     * Consume tiempo de enfriamiento y avisa cuando toca golpear.
     *
     * @param dt segundos del paso fijo
     * @return {@code true} si el golpe esta listo
     */
    public boolean atacar(float dt) {
        enfriamiento -= dt;
        if (enfriamiento <= 0f) {
            enfriamiento = ENFRIAMIENTO;
            return true;
        }
        return false;
    }

    /** Posicion del centro del cuerpo a partir de la altura del sprite. */
    public static Vec3 centro(Vec3 suelo) {
        return new Vec3(suelo.x(), 0.8f, suelo.z());
    }

    /** Estados posibles del enemigo. */
    public enum Estado {
        PERSEGUIR,
        ATACAR,
        MUERTO
    }
}

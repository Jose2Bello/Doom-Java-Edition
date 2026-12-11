package doom;

import mandarina.math.Vec3;

/**
 * Estado de un enemigo.
 *
 * <p>Por ahora solo persigue, pero el estado queda explicito para agregar
 * ataque, muerte y spawn sin cambiar la firma del sistema.</p>
 */
public final class Enemigo {

    /** Vida maxima del bruto. */
    public static final float VIDA_MAX = 80f;

    private final float velocidad;
    private final float vida;

    private Estado estado = Estado.PERSEGUIR;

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

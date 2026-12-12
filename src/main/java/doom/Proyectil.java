package doom;

import mandarina.math.Vec3;

/**
 * Proyectil disparado por un tirador.
 *
 * <p>Se mueve en linea recta, desaparece al chocar con una pared o con el
 * jugador y caduca a los pocos segundos.</p>
 */
public final class Proyectil {

    private final Vec3 direccion;
    private final float velocidad;
    private final float dano;
    private float vida;

    /**
     * @param direccion direccion normalizada de avance
     * @param velocidad metros por segundo
     * @param dano      dano al impactar en el jugador
     * @param vida      segundos antes de desaparecer
     */
    public Proyectil(Vec3 direccion, float velocidad, float dano, float vida) {
        this.direccion = direccion;
        this.velocidad = velocidad;
        this.dano = dano;
        this.vida = vida;
    }

    public Vec3 direccion() {
        return direccion;
    }

    public float velocidad() {
        return velocidad;
    }

    public float dano() {
        return dano;
    }

    public float vida() {
        return vida;
    }

    public void consumir(float dt) {
        vida -= dt;
    }

    public boolean expirado() {
        return vida <= 0f;
    }
}

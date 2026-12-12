package doom.model;

import mandarina.math.Vec3;

/**
 * Proyectil disparado por un tirador.
 *
 * <p>Avanza en línea recta, desaparece al chocar con una pared o con el jugador
 * y caduca a los pocos segundos.</p>
 */
public final class Projectile {

    private final Vec3 direction;
    private final float speed;
    private final float damage;
    private float life;

    /**
     * @param direction dirección normalizada de avance
     * @param speed     metros por segundo
     * @param damage    daño al impactar en el jugador
     * @param life      segundos antes de desaparecer
     */
    public Projectile(Vec3 direction, float speed, float damage, float life) {
        this.direction = direction;
        this.speed = speed;
        this.damage = damage;
        this.life = life;
    }

    public Vec3 direction() {
        return direction;
    }

    public float speed() {
        return speed;
    }

    public float damage() {
        return damage;
    }

    public float life() {
        return life;
    }

    /**
     * @param deltaSeconds tiempo del paso fijo
     */
    public void consume(float deltaSeconds) {
        life -= deltaSeconds;
    }

    /** @return {@code true} si ya caducó */
    public boolean expired() {
        return life <= 0;
    }
}

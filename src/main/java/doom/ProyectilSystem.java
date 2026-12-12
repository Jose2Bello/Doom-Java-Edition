package doom;

import mandarina.collision.CollisionWorld;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.Entity;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;

/**
 * Mueve los proyectiles y resuelve sus impactos.
 *
 * <p>Si el proyectil choca con una pared desaparece; si alcanza al jugador le
 * aplica dano. Tambien expira por tiempo para no acumular entidades.</p>
 */
@EngineModule(id = "proyectiles", priority = 925, autoInstall = false)
public final class ProyectilSystem implements EntitySystem {

    private static final int CAPA_MUNDO = 1;
    private static final float RADIO_IMPACTO = 0.6f;

    private CollisionWorld colision;
    private Jugador jugador;

    @Override
    public void onStart(EngineServices services) {
        colision = services.require(CollisionWorld.class, "proyectiles");
        jugador = services.require(Jugador.class, "proyectiles");
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        float dt = (float) step.deltaSeconds();
        Vec3 objetivo = jugador.posicion();

        for (Entity entidad : world.query(Transform.class, Proyectil.class)) {
            Transform transform = world.require(entidad, Transform.class);
            Proyectil proyectil = world.require(entidad, Proyectil.class);

            proyectil.consumir(dt);
            if (proyectil.expirado()) {
                world.destroy(entidad);
                continue;
            }

            Vec3 direccion = proyectil.direccion();
            float avance = proyectil.velocidad() * dt;

            if (colision.raycast(transform.position, direccion, avance + 0.2f, CAPA_MUNDO)
                    .isPresent()) {
                world.destroy(entidad);
                continue;
            }

            Vec3 nueva = transform.position.add(direccion.scale(avance));
            transform.position = nueva;

            float dx = nueva.x() - objetivo.x();
            float dz = nueva.z() - objetivo.z();
            float dy = nueva.y() - (objetivo.y() + 0.2f);
            if (dx * dx + dy * dy + dz * dz <= RADIO_IMPACTO * RADIO_IMPACTO) {
                jugador.recibirDano(proyectil.dano());
                world.destroy(entidad);
            }
        }
    }
}

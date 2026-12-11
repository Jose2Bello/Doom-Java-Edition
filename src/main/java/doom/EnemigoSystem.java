package doom;

import mandarina.collision.Aabb;
import mandarina.collision.CollisionWorld;
import mandarina.collision.MoveResult;
import mandarina.collision.MoveSettings;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.Entity;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Mat4;
import mandarina.math.Transform;
import mandarina.math.Vec3;

/**
 * Persecucion basica de los enemigos.
 *
 * <p>En cada paso fijo calcula la direccion hacia el jugador, avanza con
 * {@link CollisionWorld#move} y actualiza el {@link Transform}. El sprite
 * apunta siempre a la camara, asi que no hay que rotarlo.</p>
 */
@EngineModule(id = "enemigos", priority = 920, autoInstall = false)
public final class EnemigoSystem implements EntitySystem {

    private static final int CAPA_MUNDO = 1;
    private static final Aabb CUERPO = Aabb.fromCenter(
            Vec3.ZERO, new Vec3(0.4f, 0.8f, 0.4f));
    private static final MoveSettings AJUSTES = MoveSettings.builder()
            .maxSubstep(0.2f)
            .layerMask(CAPA_MUNDO)
            .build();

    private CollisionWorld colision;
    private Jugador jugador;

    @Override
    public void onStart(EngineServices services) {
        colision = services.require(CollisionWorld.class, "enemigos");
        jugador = services.require(Jugador.class, "enemigos");
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        float dt = (float) step.deltaSeconds();
        Vec3 objetivo = jugador.posicion();

        for (Entity entidad : world.query(Transform.class, Enemigo.class)) {
            Transform transform = world.require(entidad, Transform.class);
            Enemigo enemigo = world.require(entidad, Enemigo.class);

            if (enemigo.estado() == Enemigo.Estado.MUERTO) {
                continue;
            }

            Vec3 hacia = new Vec3(
                    objetivo.x() - transform.position.x(),
                    0f,
                    objetivo.z() - transform.position.z());

            float distancia = hacia.length();
            if (distancia < 2f) {
                enemigo.estado(Enemigo.Estado.ATACAR);
                if (enemigo.atacar(dt)) {
                    jugador.recibirDano(Enemigo.DANO);
                }
                continue;
            }
            enemigo.estado(Enemigo.Estado.PERSEGUIR);

            Vec3 delta = hacia.normalize().scale(enemigo.velocidad() * dt);
            MoveResult resultado = colision.move(
                    Mat4.translation(transform.position), CUERPO, delta, AJUSTES);

            Vec3 movimiento = resultado.translation();
            transform.position = transform.position.add(movimiento);
        }
    }
}

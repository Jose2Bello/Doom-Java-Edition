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
import mandarina.render.BillboardMode;
import mandarina.render.Sprite;
import mandarina.render.TextureData;

import java.util.Optional;

/**
 * Persecucion y ataque de los enemigos.
 *
 * <ul>
 *   <li>El bruto persigue y golpea al tocarse.</li>
 *   <li>El tirador mantiene la distancia y dispara proyectiles si tiene linea
 *       de vision.</li>
 * </ul>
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

    private static final float DISTANCIA_MINIMA = 3f;
    private static final float DISTANCIA_MAXIMA = 8f;
    private static final float VELOCIDAD_PROYECTIL = 11f;
    private static final float VIDA_PROYECTIL = 3f;

    private final TextureData texturaProyectil;

    private CollisionWorld colision;
    private Jugador jugador;

    /**
     * @param texturaProyectil sprite que usan los proyectiles
     */
    public EnemigoSystem(TextureData texturaProyectil) {
        this.texturaProyectil = texturaProyectil;
    }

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
            if (distancia < 0.001f) {
                continue;
            }
            Vec3 direccion = hacia.normalize();

            if (enemigo.tipo() == Enemigo.Tipo.TIRADOR) {
                actualizarTirador(world, transform, enemigo, direccion, distancia, dt);
            } else {
                actualizarBruto(transform, enemigo, direccion, distancia, dt);
            }
        }
    }

    private void actualizarBruto(Transform transform, Enemigo enemigo,
            Vec3 direccion, float distancia, float dt) {
        if (distancia < enemigo.rango()) {
            enemigo.estado(Enemigo.Estado.ATACAR);
            if (enemigo.atacar(dt)) {
                jugador.recibirDano(enemigo.dano());
            }
            return;
        }

        enemigo.estado(Enemigo.Estado.PERSEGUIR);
        mover(transform, direccion, enemigo.velocidad() * dt);
    }

    private void actualizarTirador(World world, Transform transform, Enemigo enemigo,
            Vec3 direccion, float distancia, float dt) {
        boolean vision = hayVision(transform.position, jugador.posicion(), distancia);

        if (distancia < DISTANCIA_MINIMA) {
            enemigo.estado(Enemigo.Estado.PERSEGUIR);
            mover(transform, direccion.negate(), enemigo.velocidad() * dt);
            return;
        }

        if (distancia > DISTANCIA_MAXIMA || !vision) {
            enemigo.estado(Enemigo.Estado.PERSEGUIR);
            mover(transform, direccion, enemigo.velocidad() * dt);
            return;
        }

        enemigo.estado(Enemigo.Estado.ATACAR);
        if (enemigo.atacar(dt)) {
            disparar(world, transform.position, direccion, enemigo.dano());
        }
    }

    private boolean hayVision(Vec3 desde, Vec3 hasta, float distancia) {
        Vec3 ojo = new Vec3(desde.x(), 1f, desde.z());
        Vec3 destino = new Vec3(hasta.x(), 1f, hasta.z());
        Vec3 delta = destino.sub(ojo);
        if (delta.lengthSquared() < 0.0001f) {
            return true;
        }
        Optional<?> impacto = colision.raycast(
                ojo, delta.normalize(), Math.max(0.1f, distancia - 0.4f), CAPA_MUNDO);
        return impacto.isEmpty();
    }

    private void disparar(World world, Vec3 origen, Vec3 direccion, float dano) {
        Entity entidad = world.create();
        Vec3 salida = new Vec3(
                origen.x() + direccion.x() * 0.6f,
                1f,
                origen.z() + direccion.z() * 0.6f);

        world.add(entidad, new Transform(salida));
        world.add(entidad, new Sprite(texturaProyectil, 0.35f, 0.35f, Vec3.ONE, 1,
                BillboardMode.FACING_CAMERA));
        world.add(entidad, new Proyectil(direccion, VELOCIDAD_PROYECTIL, dano, VIDA_PROYECTIL));
    }

    private void mover(Transform transform, Vec3 direccion, float distancia) {
        MoveResult resultado = colision.move(
                Mat4.translation(transform.position), CUERPO,
                direccion.scale(distancia), AJUSTES);
        transform.position = transform.position.add(resultado.translation());
    }
}

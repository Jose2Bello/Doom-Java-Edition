package doom;

import mandarina.collision.Aabb;
import mandarina.collision.CollisionWorld;
import mandarina.collision.MoveResult;
import mandarina.collision.MoveSettings;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FixedStep;
import mandarina.core.StepContext;
import mandarina.input.Input;
import mandarina.math.Mat4;
import mandarina.math.Vec3;
import mandarina.render.Camera;

/**
 * Jugador en primera persona con movimiento relativo a la mirada y colision.
 *
 * <p>La camara mira con el raton y se desplaza con las acciones
 * {@code forward}, {@code back}, {@code left}, {@code right} y {@code jump}.
 * El cuerpo es una caja; el desplazamiento se resuelve con
 * {@link CollisionWorld#move} para deslizar sobre paredes y subir escalones.</p>
 */
@EngineModule(id = "jugador", priority = 900, autoInstall = false)
public final class Jugador implements FixedStep {

    private static final float VELOCIDAD = 5.5f;
    private static final float GRAVEDAD = -22f;
    private static final float IMPULSO_SALTO = 7f;
    private static final float SENSIBILIDAD = 0.0025f;
    private static final float ALTURA_OJOS = 0.7f;
    private static final float PITCH_MAX = 1.4f;
    private static final int CAPA_MUNDO = 1;

    /** Vida maxima del jugador. */
    public static final float VIDA_MAX = 100f;
    private static final float INVULNERABLE = 0.6f;

    private static final Aabb CUERPO = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.3f, 0.9f, 0.3f));
    private static final MoveSettings AJUSTES = MoveSettings.builder()
            .maxSubstep(0.2f)
            .stepHeight(0.35f)
            .layerMask(CAPA_MUNDO)
            .build();

    private Vec3 posicion;
    private final Vec3 aparicion;

    private Camera camara;
    private Input input;
    private CollisionWorld colision;

    private float velocidadY;
    private boolean enSuelo;
    private float yaw;
    private float pitch;
    private float vida = VIDA_MAX;
    private float invulnerable;

    /**
     * @param inicio centro del cuerpo al aparecer
     */
    public Jugador(Vec3 inicio) {
        this.posicion = inicio;
        this.aparicion = inicio;
    }

    @Override
    public void onStart(EngineServices services) {
        camara = services.require(Camera.class, "jugador");
        input = services.require(Input.class, "jugador");
        colision = services.require(CollisionWorld.class, "jugador");
        input.setCursorCaptured(true);
        aplicarCamara();
    }

    @Override
    public void onStop() {
        if (input != null) {
            input.setCursorCaptured(false);
        }
    }

    @Override
    public void onFixedStep(StepContext step) {
        float dt = (float) step.deltaSeconds();

        if (invulnerable > 0f) {
            invulnerable = Math.max(0f, invulnerable - dt);
        }

        yaw += input.mouseDeltaX() * SENSIBILIDAD;
        pitch = limitar(pitch - input.mouseDeltaY() * SENSIBILIDAD);

        float adelante = input.axis("back", "forward");
        float derecha = input.axis("left", "right");

        Vec3 rumbo = new Vec3((float) Math.sin(yaw), 0f, (float) Math.cos(yaw));
        Vec3 lado = new Vec3((float) Math.cos(yaw), 0f, (float) -Math.sin(yaw));
        Vec3 deseo = rumbo.scale(adelante).add(lado.scale(derecha));
        if (deseo.lengthSquared() > 1f) {
            deseo = deseo.normalize();
        }

        if (enSuelo && input.wasPressed("jump")) {
            velocidadY = IMPULSO_SALTO;
            enSuelo = false;
        }
        velocidadY += GRAVEDAD * dt;

        Vec3 delta = new Vec3(
                deseo.x() * VELOCIDAD * dt,
                velocidadY * dt,
                deseo.z() * VELOCIDAD * dt);

        MoveResult resultado = colision.move(
                Mat4.translation(posicion), CUERPO, delta, AJUSTES);

        Vec3 movimiento = resultado.translation();
        Vec3 nueva = posicion.add(movimiento);
        posicion = new Vec3(nueva.x(), nueva.y(), nueva.z());

        if (resultado.grounded() && velocidadY < 0f) {
            velocidadY = 0f;
        }
        enSuelo = resultado.grounded();

        aplicarCamara();
    }

    /**
     * @return centro del cuerpo del jugador
     */
    public Vec3 posicion() {
        return posicion;
    }

    /**
     * @return vida actual del jugador
     */
    public float vida() {
        return vida;
    }

    /**
     * @return vida maxima
     */
    public float vidaMax() {
        return VIDA_MAX;
    }

    /**
     * Aplica dano al jugador si no esta en su ventana de invulnerabilidad.
     *
     * <p>Al llegar a cero, el jugador reaparece en el punto inicial con la vida
     * completa.</p>
     *
     * @param cantidad puntos de vida a restar
     */
    public void recibirDano(float cantidad) {
        if (invulnerable > 0f || cantidad <= 0f) {
            return;
        }
        vida = Math.max(0f, vida - cantidad);
        invulnerable = INVULNERABLE;

        if (vida <= 0f) {
            vida = VIDA_MAX;
            posicion = aparicion;
            velocidadY = 0f;
            aplicarCamara();
        }
    }

    private void aplicarCamara() {
        Vec3 ojo = posicion.add(new Vec3(0f, ALTURA_OJOS, 0f));
        Vec3 direccion = new Vec3(
                (float) (Math.sin(yaw) * Math.cos(pitch)),
                (float) Math.sin(pitch),
                (float) (Math.cos(yaw) * Math.cos(pitch)));
        camara.lookAt(ojo, ojo.add(direccion));
    }

    private static float limitar(float valor) {
        return Math.max(-PITCH_MAX, Math.min(PITCH_MAX, valor));
    }
}

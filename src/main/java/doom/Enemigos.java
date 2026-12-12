package doom;

import mandarina.collision.Aabb;
import mandarina.collision.BoxCollider;
import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.BillboardMode;
import mandarina.render.Sprite;
import mandarina.render.SpriteAnimation;
import mandarina.render.TextureData;

import java.util.List;

/**
 * Crea enemigos y comparte sus texturas.
 *
 * <p>Todos los enemigos de un mismo tipo comparten los fotogramas y la malla de
 * sprite: el renderer sube la textura una sola vez.</p>
 */
public final class Enemigos {

    /** Capa de colision de los enemigos. */
    public static final int CAPA_ENEMIGO = 4;

    private static final float ANCHO = 0.9f;
    private static final float ALTO = 1.6f;
    private static final Aabb CAJA = Aabb.fromCenter(
            Vec3.ZERO, new Vec3(0.4f, 0.8f, 0.4f));

    private Enemigos() {
    }

    /**
     * Crea brutos en los puntos indicados.
     *
     * @param world     mundo destino
     * @param puntos    posiciones en el suelo
     * @param frames    fotogramas compartidos
     * @param fps       velocidad de la animacion
     * @param velocidad velocidad de persecucion
     */
    public static void brutos(World world, List<Vec3> puntos,
            List<TextureData> frames, float fps, float velocidad) {
        crear(world, puntos, frames, fps, Enemigo.bruto(velocidad));
    }

    /**
     * Crea tiradores en los puntos indicados.
     *
     * @param world     mundo destino
     * @param puntos    posiciones en el suelo
     * @param frames    fotogramas compartidos
     * @param fps       velocidad de la animacion
     * @param velocidad velocidad de reposicionamiento
     */
    public static void tiradores(World world, List<Vec3> puntos,
            List<TextureData> frames, float fps, float velocidad) {
        crear(world, puntos, frames, fps, Enemigo.tirador(velocidad));
    }

    private static void crear(World world, List<Vec3> puntos, List<TextureData> frames,
            float fps, Enemigo enemigo) {
        for (int i = 0; i < puntos.size(); i++) {
            Entity entidad = world.create();
            Vec3 centro = Enemigo.centro(puntos.get(i));

            world.add(entidad, new Transform(centro));
            world.add(entidad, new Sprite(frames.get(0), ANCHO, ALTO, Vec3.ONE, 1,
                    BillboardMode.FACING_CAMERA));
            world.add(entidad, new SpriteAnimation(frames, fps + i * 0.4f, true));
            world.add(entidad, new BoxCollider(CAJA, CAPA_ENEMIGO));
            world.add(entidad, enemigo);
        }
    }
}

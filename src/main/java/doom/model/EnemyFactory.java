package doom.model;

import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.BillboardMode;
import mandarina.render.Sprite;
import mandarina.render.SpriteAnimation;
import mandarina.render.TextureData;

import java.util.List;
import java.util.Objects;

/** Crea entidades de enemigo con su sprite y su estado. */
public final class EnemyFactory {

    private EnemyFactory() {
    }

    /**
     * @param world  mundo destino
     * @param enemy  estado del enemigo
     * @param ground punto del suelo donde aparece
     * @param frames fotogramas compartidos
     * @param fps    velocidad de la animación
     * @return la entidad creada
     */
    public static Entity spawn(World world, Enemy enemy, Vec3 ground,
                               List<TextureData> frames, float fps) {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(enemy, "enemy");
        Objects.requireNonNull(ground, "ground");
        Objects.requireNonNull(frames, "frames");
        if (frames.isEmpty()) {
            throw new IllegalArgumentException("El enemigo necesita al menos un fotograma");
        }

        Entity entity = world.create();
        world.add(entity, new Transform(Enemy.center(ground)));
        world.add(entity, new Sprite(frames.get(0), enemy.visualWidth(), enemy.visualHeight(),
                Vec3.ONE, 1, BillboardMode.FACING_CAMERA));
        world.add(entity, new SpriteAnimation(frames, fps, true));
        world.add(entity, enemy);
        return entity;
    }
}

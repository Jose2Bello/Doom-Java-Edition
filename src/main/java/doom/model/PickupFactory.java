package doom.model;

import mandarina.ecs.Entity;
import mandarina.ecs.World;
import mandarina.math.Transform;
import mandarina.math.Vec3;
import mandarina.render.BillboardMode;
import mandarina.render.Sprite;
import mandarina.render.TextureData;

/**
 * Crea los recogibles del mapa.
 */
public final class PickupFactory {

    private PickupFactory() {
    }

    /**
     * Crea un recogible flotando sobre el suelo.
     *
     * @param world    mundo destino
     * @param ground   punto del suelo donde aparece
     * @param type     vida o munición
     * @param amount   puntos o balas
     * @param texture  sprite
     */
    public static void spawn(World world, Vec3 ground, Pickup.Type type,
            float amount, TextureData texture) {
        float baseY = ground.y() + 0.45f;
        Entity entity = world.create();
        world.add(entity, new Transform(new Vec3(ground.x(), baseY, ground.z())));
        world.add(entity, new Sprite(texture, 0.6f, 0.6f, Vec3.ONE, 1,
                BillboardMode.FACING_CAMERA));
        world.add(entity, new Pickup(type, amount, baseY));
    }
}

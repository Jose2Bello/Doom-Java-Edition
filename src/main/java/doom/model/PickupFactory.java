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
     * @param posicion posicion del enemigo que lo suelta
     * @param tipo     vida o municion
     * @param cantidad puntos o balas
     * @param textura  sprite
     */
    public static void spawn(World world, Vec3 posicion, Pickup.Tipo tipo,
            float cantidad, TextureData textura) {
        Entity entidad = world.create();
        world.add(entidad, new Transform(new Vec3(posicion.x(), 0.45f, posicion.z())));
        world.add(entidad, new Sprite(textura, 0.6f, 0.6f, Vec3.ONE, 1,
                BillboardMode.FACING_CAMERA));
        world.add(entidad, new Pickup(tipo, cantidad));
    }
}

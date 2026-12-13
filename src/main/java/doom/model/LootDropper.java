package doom.model;

import mandarina.ecs.World;
import mandarina.math.Vec3;
import mandarina.render.TextureData;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Decide y crea los recogibles que sueltan los enemigos al morir.
 *
 * <p>La probabilidad de soltar algo y el reparto entre vida y munición viven
 * aquí, separados del disparo y del resto del combate. El generador aleatorio
 * se inyecta para poder fijar el resultado en los tests.</p>
 */
public final class LootDropper {

    /** Probabilidad de soltar un recogible al matar. */
    public static final float DROP_CHANCE = 0.35f;

    private static final float LOW_HEALTH = 55f;
    private static final float HEALTH_BIAS = 0.4f;
    private static final float HEALTH_AMOUNT = 25f;
    private static final float AMMO_AMOUNT = 24f;

    private final TextureData healthTexture;
    private final TextureData ammoTexture;
    private final Random random;

    /**
     * @param healthTexture sprite del botiquín
     * @param ammoTexture   sprite de la caja de munición
     */
    public LootDropper(TextureData healthTexture, TextureData ammoTexture) {
        this(healthTexture, ammoTexture, new Random());
    }

    /**
     * @param healthTexture sprite del botiquín
     * @param ammoTexture   sprite de la caja de munición
     * @param random        generador aleatorio
     */
    public LootDropper(TextureData healthTexture, TextureData ammoTexture, Random random) {
        this.healthTexture = Objects.requireNonNull(healthTexture, "healthTexture");
        this.ammoTexture = Objects.requireNonNull(ammoTexture, "ammoTexture");
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Sortea el recogible que suelta un enemigo.
     *
     * @param player jugador que puede recogerlo
     * @return recogible sorteado, o vacío si no suelta nada
     */
    public Optional<Pickup> roll(Player player) {
        Objects.requireNonNull(player, "player");
        if (random.nextFloat() >= DROP_CHANCE) {
            return Optional.empty();
        }
        boolean health = player.health() < LOW_HEALTH
                || random.nextFloat() < HEALTH_BIAS;
        return Optional.of(health
                ? new Pickup(Pickup.Type.HEALTH, HEALTH_AMOUNT)
                : new Pickup(Pickup.Type.AMMO, AMMO_AMOUNT));
    }

    /**
     * Suelta el recogible sorteado en la posición indicada.
     *
     * @param world    mundo destino
     * @param position posición del enemigo que muere
     * @param player   jugador que puede recogerlo
     */
    public void drop(World world, Vec3 position, Player player) {
        roll(player).ifPresent(pickup -> PickupFactory.spawn(world, position,
                pickup.type(), pickup.amount(),
                pickup.type() == Pickup.Type.HEALTH ? healthTexture : ammoTexture));
    }
}

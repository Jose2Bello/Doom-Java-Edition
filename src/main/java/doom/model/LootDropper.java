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
 * aquí, separados del disparo y del resto del combate. Además de la tirada
 * aleatoria hay dos seguros anti-sequía: si la munición está muy baja se
 * fuerza una caja, y tras varias bajas sin munición la siguiente la garantiza.
 * El generador aleatorio se inyecta para poder fijar el resultado en los
 * tests.</p>
 */
public final class LootDropper {

    /** Probabilidad base de soltar un recogible al matar. */
    public static final float DROP_CHANCE = 0.40f;

    /** Bajas seguidas sin munición antes de forzar una caja. */
    public static final int PITY_KILLS = 4;

    private static final float LOW_HEALTH = 55f;
    private static final float CRITICAL_HEALTH = 35f;
    private static final int LOW_AMMO = 8;
    private static final float HEALTH_BIAS = 0.4f;
    private static final float HEALTH_AMOUNT = 25f;
    private static final float AMMO_AMOUNT = 30f;

    private final TextureData healthTexture;
    private final TextureData ammoTexture;
    private final Random random;

    private int killsSinceAmmo;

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
     * @param weapon arma que marca si la munición está baja
     * @return recogible sorteado, o vacío si no suelta nada
     */
    public Optional<Pickup> roll(Player player, Weapon weapon) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(weapon, "weapon");

        killsSinceAmmo++;
        boolean critical = player.health() < CRITICAL_HEALTH;
        boolean lowAmmo = weapon.ammo() + weapon.reserve() <= LOW_AMMO;
        boolean forceAmmo = !critical && (lowAmmo || killsSinceAmmo >= PITY_KILLS);

        if (!forceAmmo && random.nextFloat() >= DROP_CHANCE) {
            return Optional.empty();
        }

        boolean health;
        if (critical) {
            health = true;
        } else if (forceAmmo) {
            health = false;
        } else if (player.health() < LOW_HEALTH) {
            health = true;
        } else {
            health = random.nextFloat() < HEALTH_BIAS;
        }

        if (health) {
            return Optional.of(new Pickup(Pickup.Type.HEALTH, HEALTH_AMOUNT));
        }

        killsSinceAmmo = 0;
        return Optional.of(new Pickup(Pickup.Type.AMMO, AMMO_AMOUNT));
    }

    /**
     * Suelta el recogible sorteado en el punto de suelo indicado.
     *
     * @param world    mundo destino
     * @param ground   punto del suelo donde muere el enemigo
     * @param player   jugador que puede recogerlo
     * @param weapon   arma que marca si la munición está baja
     */
    public void drop(World world, Vec3 ground, Player player, Weapon weapon) {
        roll(player, weapon).ifPresent(pickup -> PickupFactory.spawn(world, ground,
                pickup.type(), pickup.amount(),
                pickup.type() == Pickup.Type.HEALTH ? healthTexture : ammoTexture));
    }

    /** Reinicia el contador de mala racha al empezar una partida. */
    public void reset() {
        killsSinceAmmo = 0;
    }
}

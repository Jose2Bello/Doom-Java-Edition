package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.CollisionLayers;
import doom.model.Effect;
import doom.model.Enemy;
import doom.model.Level;
import doom.model.Player;
import doom.model.Projectile;
import doom.model.RampPath;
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
import mandarina.render.SpriteAnimation;
import mandarina.render.TextureData;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Persecución y ataque de los enemigos.
 *
 * <ul>
 *   <li>El bruto persigue y golpea al tocarse.</li>
 *   <li>El tirador mantiene la distancia y dispara si tiene línea de visión.</li>
 *   <li>El explosivo persigue y enciende una mecha al acercarse.</li>
 *   <li>Todos caen con gravedad y usan las rampas para alcanzar alturas.</li>
 * </ul>
 */
@EngineModule(id = "enemies", priority = 920, autoInstall = false)
public final class EnemySystem implements EntitySystem {

    private static final Aabb BODY = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.4f, 0.8f, 0.4f));
    private static final MoveSettings MOVE = MoveSettings.builder()
            .maxSubstep(0.2f)
            .stepHeight(0.35f)
            .layerMask(CollisionLayers.WORLD)
            .build();

    private static final float GRAVITY = -22f;
    private static final float MIN_DISTANCE = 3f;
    private static final float MAX_DISTANCE = 8f;
    private static final float PROJECTILE_SPEED = 11f;
    private static final float PROJECTILE_LIFE = 3f;
    private static final float CLEAR_HEIGHT = 1.2f;
    private static final float RAMP_OVERSHOOT = 0.9f;
    private static final float RAMP_TOP_EPSILON = 0.05f;
    private static final float BLOCKED_LIMIT = 0.3f;
    // Solo se considera atasco cuando el avance se anula. Si el enemigo está
    // deslizando por una pared, conviene dejarle deslizar aunque vaya lento.
    private static final float BLOCKED_RATIO = 0.03f;
    private static final float DETOUR_TIME = 3.0f;
    private static final float DETOUR_ANGLE = (float) (Math.PI / 2.0);
    private static final float DETOUR_CLEARANCE = 3.0f;
    private static final float PROGRESS_WINDOW = 1.2f;
    private static final float PROGRESS_RATIO = 0.25f;
    private static final float EXPLOSION_VISUAL_SIZE = 5.8f;
    private static final float EXPLOSION_FPS = 22f;
    private static final float LARRY_VOICE_MIN = 8f;
    private static final float LARRY_VOICE_MAX = 18f;

    private final TextureData projectileTexture;
    private final Supplier<List<TextureData>> explosionFramesSource;
    private List<TextureData> explosionFrames = List.of();
    private final Random random = new Random();

    private CollisionWorld collision;
    private Player player;
    private GameSession session;
    private SoundPlayer sounds;
    private Level level;
    private float larryVoiceTimer = randomLarryDelay();
    private boolean larryWasPresent;

    /**
     * @param projectileTexture sprite de los proyectiles
     */
    public EnemySystem(TextureData projectileTexture) {
        this(projectileTexture, List.of());
    }

    /**
     * @param projectileTexture sprite de los proyectiles
     * @param explosionFrames   fotogramas de la explosión del gato
     */
    public EnemySystem(TextureData projectileTexture, List<TextureData> explosionFrames) {
        this(projectileTexture, constant(explosionFrames));
    }

    /**
     * Los fotogramas se resuelven en {@link #onStart}, después de crear la
     * ventana.
     *
     * @param projectileTexture    sprite de los proyectiles
     * @param explosionFramesSource fotogramas de la explosión del gato
     */
    public EnemySystem(TextureData projectileTexture,
                       Supplier<List<TextureData>> explosionFramesSource) {
        this.projectileTexture = Objects.requireNonNull(projectileTexture, "projectileTexture");
        this.explosionFramesSource = Objects.requireNonNull(explosionFramesSource,
                "explosionFramesSource");
    }

    @Override
    public void onStart(EngineServices services) {
        explosionFrames = List.copyOf(Objects.requireNonNull(explosionFramesSource.get(),
                "explosionFrames"));
        collision = services.require(CollisionWorld.class, "enemies");
        player = services.require(Player.class, "enemies");
        session = services.require(GameSession.class, "enemies");
        sounds = services.require(SoundPlayer.class, "enemies");
        level = services.require(Level.class, "enemies");
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING || !player.alive()) {
            return;
        }
        float dt = (float) step.deltaSeconds();
        updateEffects(world, dt);
        Vec3 target = player.position();
        float playerGround = target.y() - 0.9f;
        boolean larryPresent = false;

        for (Entity entity : world.query(Transform.class, Enemy.class)) {
            Transform transform = world.require(entity, Transform.class);
            Enemy enemy = world.require(entity, Enemy.class);

            if (enemy.dead()) {
                world.destroy(entity);
                continue;
            }

            if (enemy.type() == Enemy.Type.BRUTE) {
                larryPresent = true;
            }

            Vec3 toward = new Vec3(
                    target.x() - transform.position.x(),
                    0f,
                    target.z() - transform.position.z());
            float distance = toward.length();
            Vec3 direction = distance < 0.001f
                    ? new Vec3(0f, 0f, 1f)
                    : toward.normalize();
            float enemyGround = transform.position.y() - 0.8f;

            Vec3 wish;
            if (enemy.exploder()) {
                wish = updateExploder(world, transform, enemy, direction, distance,
                        enemyGround, playerGround, dt);
            } else if (enemy.type() == Enemy.Type.SHOOTER) {
                wish = updateShooter(world, transform, enemy, direction, distance, dt);
            } else {
                wish = updateBrute(enemy, direction, distance,
                        enemyGround, playerGround, dt);
            }

            if (enemy.dead()) {
                world.destroy(entity);
                continue;
            }

            if (enemy.fuseBurning()) {
                flashFuse(world, entity, enemy);
            }

            if (enemy.state() == Enemy.State.CHASE) {
                Vec3 rampWish = rampWish(enemy, transform.position, target,
                        enemyGround, playerGround);
                if (rampWish != null) {
                    wish = rampWish;
                }
            }

            Vec3 baseWish = wish;
            if (onAnyRampSurface(transform.position, enemyGround)) {
                enemy.detourTime(0f);
                enemy.detourDirection(null);
            }
            if (enemy.detourTime() > 0f) {
                if (enemy.detourDirection() != null) {
                    wish = enemy.detourDirection();
                } else if (baseWish.lengthSquared() > 0f) {
                    wish = rotateY(baseWish, enemy.detourSign() * DETOUR_ANGLE);
                }
            }

            move(transform, enemy, wish, baseWish, enemy.speed() * dt, dt);
        }

        updateLarryVoice(larryPresent, dt);
    }

    private void updateLarryVoice(boolean present, float dt) {
        if (!present) {
            larryWasPresent = false;
            larryVoiceTimer = randomLarryDelay();
            return;
        }
        if (!larryWasPresent) {
            larryWasPresent = true;
            larryVoiceTimer = randomLarryDelay();
            return;
        }

        larryVoiceTimer -= dt;
        if (larryVoiceTimer <= 0f) {
            sounds.play(Sound.LARRY);
            larryVoiceTimer = randomLarryDelay();
        }
    }

    private float randomLarryDelay() {
        return LARRY_VOICE_MIN + random.nextFloat() * (LARRY_VOICE_MAX - LARRY_VOICE_MIN);
    }

    private Vec3 updateBrute(Enemy enemy, Vec3 direction,
                             float distance, float enemyGround, float playerGround,
                             float dt) {
        boolean sameHeight = Math.abs(playerGround - enemyGround) < CLEAR_HEIGHT;
        if (distance < enemy.range() && sameHeight) {
            enemy.state(Enemy.State.ATTACK);
            if (enemy.attackReady(dt)) {
                damagePlayer(enemy.damage());
            }
            return Vec3.ZERO;
        }

        enemy.state(Enemy.State.CHASE);
        return direction;
    }

    private Vec3 updateExploder(World world, Transform transform, Enemy enemy,
                                Vec3 direction, float distance,
                                float enemyGround, float playerGround, float dt) {
        if (enemy.fuseBurning()) {
            if (enemy.tickFuse(dt)) {
                explode(world, transform, enemy);
            }
            return Vec3.ZERO;
        }

        boolean sameHeight = Math.abs(playerGround - enemyGround) < CLEAR_HEIGHT;
        if (distance <= enemy.range() && sameHeight) {
            enemy.igniteFuse();
            sounds.play(Sound.HISS);
            return Vec3.ZERO;
        }

        enemy.state(Enemy.State.CHASE);
        return direction;
    }

    private void explode(World world, Transform transform, Enemy enemy) {
        Vec3 center = transform.position;
        Vec3 playerCenter = player.position();
        float dx = playerCenter.x() - center.x();
        float dy = playerCenter.y() - center.y();
        float dz = playerCenter.z() - center.z();
        float radius = enemy.explosionRadius();
        if (dx * dx + dy * dy + dz * dz <= radius * radius
                && player.receiveDamage(enemy.damage())) {
            session.flashDamage(0.55f);
            sounds.play(Sound.HURT);
        }

        sounds.play(Sound.EXPLODING_CAT);
        spawnExplosion(world, center);
        enemy.state(Enemy.State.DEAD);
    }

    private void spawnExplosion(World world, Vec3 center) {
        if (explosionFrames.isEmpty()) {
            return;
        }
        Entity entity = world.create();
        world.add(entity, new Transform(center));
        world.add(entity, new Sprite(explosionFrames.get(0),
                EXPLOSION_VISUAL_SIZE, EXPLOSION_VISUAL_SIZE, Vec3.ONE, 2,
                BillboardMode.FACING_CAMERA));
        world.add(entity, new SpriteAnimation(explosionFrames, EXPLOSION_FPS, false));
        world.add(entity, new Effect(explosionFrames.size() / EXPLOSION_FPS + 0.05f));
    }

    private void updateEffects(World world, float dt) {
        for (Entity entity : world.query(Effect.class)) {
            Effect effect = world.require(entity, Effect.class);
            effect.consume(dt);
            if (effect.expired()) {
                world.destroy(entity);
            }
        }
    }

    private void flashFuse(World world, Entity entity, Enemy enemy) {
        Sprite sprite = world.get(entity, Sprite.class);
        if (sprite == null) {
            return;
        }
        boolean bright = ((int) (enemy.fuseRemaining() * 12f) & 1) == 0;
        Vec3 tint = bright ? new Vec3(1f, 0.5f, 0.38f) : Vec3.ONE;
        world.add(entity, sprite.withTint(tint));
    }

    private Vec3 updateShooter(World world, Transform transform, Enemy enemy,
                               Vec3 direction, float distance, float dt) {
        Vec3 eye = eyeOf(transform.position);
        Vec3 aimPoint = eyeOfPlayer();
        Vec3 aim = aimPoint.sub(eye);
        if (aim.lengthSquared() > 0.0001f) {
            aim = aim.normalize();
        }
        boolean vision = hasVision(eye, aimPoint);

        if (distance < MIN_DISTANCE) {
            enemy.state(Enemy.State.CHASE);
            return direction.negate();
        }

        if (distance > MAX_DISTANCE || !vision) {
            enemy.state(Enemy.State.CHASE);
            return direction;
        }

        enemy.state(Enemy.State.ATTACK);
        if (enemy.attackReady(dt)) {
            fire(world, transform.position, aim, enemy.damage());
        }
        return Vec3.ZERO;
    }

    /**
     * Decide si el enemigo debe usar una rampa y hacia dónde caminar.
     *
     * <p>Una vez empieza a subir se compromete con esa rampa hasta pisar la
     * pasarela. Antes se soltaba la guía al acercarse al borde alto y el
     * enemigo giraba hacia el jugador, se salía de la rampa y volvía a caer al
     * patio, repitiendo el ciclo.</p>
     *
     * @return dirección horizontal hacia la rampa, o {@code null} si sigue
     *         persiguiendo al jugador en línea recta
     */
    private Vec3 rampWish(Enemy enemy, Vec3 position, Vec3 target,
                          float enemyGround, float playerGround) {
        List<RampPath> ramps = level.ramps();
        int index = enemy.rampIndex();
        RampPath ramp = index >= 0 && index < ramps.size() ? ramps.get(index) : null;

        boolean onTerrace = enemyGround >= level.terraceHeight() - RAMP_TOP_EPSILON;
        boolean playerAbove = playerGround > enemyGround + 0.6f;

        if (ramp != null) {
            if (onTerrace && !onRampSurface(ramp, position, enemyGround)) {
                enemy.rampIndex(-1);
                return null;
            }
        } else {
            if (!playerAbove || onTerrace) {
                return null;
            }
            ramp = chooseRamp(position, target);
            if (ramp == null) {
                return null;
            }
            enemy.rampIndex(ramps.indexOf(ramp));
        }

        Vec3 aim = onRampSurface(ramp, position, enemyGround)
                ? ramp.top().add(ramp.direction().scale(RAMP_OVERSHOOT))
                : ramp.bottom();
        Vec3 delta = new Vec3(
                aim.x() - position.x(),
                0f,
                aim.z() - position.z());
        if (delta.lengthSquared() < 0.01f) {
            return null;
        }
        return delta.normalize();
    }

    /**
     * ¿El enemigo está realmente apoyado en la pendiente de la rampa?
     *
     * <p>No basta con mirar la huella horizontal: un enemigo en el patio que
     * pasa por el lado de la rampa también cae dentro de ella y acabaría
     * empujando contra el lateral. Se compara su altura con la de la superficie
     * en ese punto.</p>
     */
    private static boolean onRampSurface(RampPath ramp, Vec3 position, float enemyGround) {
        if (!ramp.contains(position, 0.4f)) {
            return false;
        }
        return Math.abs(enemyGround - ramp.surfaceHeight(position)) <= 0.45f;
    }

    private boolean onAnyRampSurface(Vec3 position, float enemyGround) {
        for (RampPath ramp : level.ramps()) {
            if (onRampSurface(ramp, position, enemyGround)) {
                return true;
            }
        }
        return false;
    }

    private static Vec3 rotateY(Vec3 vector, float radians) {
        float cosine = (float) Math.cos(radians);
        float sine = (float) Math.sin(radians);
        return new Vec3(
                vector.x() * cosine + vector.z() * sine,
                0f,
                -vector.x() * sine + vector.z() * cosine);
    }

    private RampPath chooseRamp(Vec3 position, Vec3 playerPosition) {
        RampPath best = null;
        float bestCost = Float.MAX_VALUE;
        for (RampPath ramp : level.ramps()) {
            float cost = horizontalDistance(position, ramp.bottom())
                    + horizontalDistance(ramp.top(), playerPosition);
            if (cost < bestCost) {
                bestCost = cost;
                best = ramp;
            }
        }
        return best;
    }

    private static float horizontalDistance(Vec3 a, Vec3 b) {
        float dx = a.x() - b.x();
        float dz = a.z() - b.z();
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    private Vec3 eyeOf(Vec3 bodyCenter) {
        return new Vec3(bodyCenter.x(), bodyCenter.y() + 0.2f, bodyCenter.z());
    }

    private Vec3 eyeOfPlayer() {
        Vec3 position = player.position();
        return new Vec3(position.x(), position.y() + 0.3f, position.z());
    }

    private boolean hasVision(Vec3 eye, Vec3 destination) {
        Vec3 delta = destination.sub(eye);
        float length = delta.length();
        if (length < 0.001f) {
            return true;
        }
        Optional<?> hit = collision.raycast(
                eye, delta.normalize(), Math.max(0.1f, length - 0.35f),
                CollisionLayers.WORLD);
        return hit.isEmpty();
    }

    private void fire(World world, Vec3 origin, Vec3 aim, float damage) {
        Entity entity = world.create();
        Vec3 eye = eyeOf(origin);
        Vec3 start = eye.add(aim.scale(0.6f));

        world.add(entity, new Transform(start));
        world.add(entity, new Sprite(projectileTexture, 0.35f, 0.35f, Vec3.ONE, 1,
                BillboardMode.FACING_CAMERA));
        world.add(entity, new Projectile(aim, PROJECTILE_SPEED, damage, PROJECTILE_LIFE));
    }

    private void move(Transform transform, Enemy enemy, Vec3 wish, Vec3 baseWish,
                      float distance, float dt) {
        // Sobre una superficie inclinada, la gravedad proyectada empujaría al
        // enemigo cuesta abajo aunque esté quieto. Solo se aplica si está en el
        // aire o si de verdad quiere moverse.
        if (!enemy.grounded() || wish.lengthSquared() > 0f) {
            enemy.verticalVelocity(enemy.verticalVelocity() + GRAVITY * dt);
        }
        Vec3 delta = new Vec3(
                wish.x() * distance,
                enemy.verticalVelocity() * dt,
                wish.z() * distance);
        MoveResult result = collision.move(
                Mat4.translation(transform.position), BODY, delta, MOVE);
        updateDetour(transform, enemy, baseWish, delta, result, dt);
        transform.position = transform.position.add(result.translation());

        if (result.grounded() && enemy.verticalVelocity() < 0f) {
            enemy.verticalVelocity(0f);
        }
        enemy.grounded(result.grounded());
    }

    /**
     * Detecta que el enemigo empuja contra una esquina y lo desvía de lado.
     *
     * <p>El deslizamiento resuelve bien los obstáculos convexos, pero en las
     * esquinas cóncavas (entre dos cajas, o entre una rampa y la pasarela) el
     * avance se anula. Tras un instante bloqueado se elige el lado con más
     * hueco y se rodea el obstáculo durante medio segundo.</p>
     */
    private void updateDetour(Transform transform, Enemy enemy, Vec3 baseWish,
                              Vec3 delta, MoveResult result, float dt) {
        Vec3 applied = result.translation();
        if (enemy.detourTime() > 0f) {
            boolean clear = baseWish.lengthSquared() > 0f
                    && pathClear(transform.position, baseWish);
            enemy.detourTime(Math.max(0f, enemy.detourTime() - dt));
            if (clear || enemy.detourTime() <= 0f) {
                enemy.detourTime(0f);
                enemy.detourDirection(null);
            }
        }

        float desired = (float) Math.hypot(delta.x(), delta.z());
        if (desired < 1e-4f) {
            enemy.blockedTime(0f);
            rememberProgress(enemy, transform.position, dt, false);
            return;
        }
        float actual = (float) Math.hypot(applied.x(), applied.z());
        if (actual < desired * BLOCKED_RATIO) {
            enemy.blockedTime(enemy.blockedTime() + dt);
        } else {
            enemy.blockedTime(Math.max(0f, enemy.blockedTime() - dt * 2f));
        }

        if (enemy.detourTime() <= 0f) {
            if (enemy.blockedTime() >= BLOCKED_LIMIT
                    || rememberProgress(enemy, transform.position, dt, true)) {
                startDetour(enemy, transform.position, baseWish, DETOUR_TIME);
            }
        }
    }

    private boolean pathClear(Vec3 origin, Vec3 direction) {
        return collision.raycast(origin, direction.normalize(), DETOUR_CLEARANCE,
                        CollisionLayers.WORLD)
                .isEmpty();
    }

    /**
     * Mide el desplazamiento neto en una ventana de tiempo.
     *
     * @return {@code true} si en la última ventana apenas avanzó
     */
    private boolean rememberProgress(Enemy enemy, Vec3 position, float dt, boolean moving) {
        if (enemy.progressAnchor() == null) {
            enemy.progressAnchor(position);
            enemy.progressTimer(0f);
            return false;
        }
        enemy.progressTimer(enemy.progressTimer() + dt);
        if (enemy.progressTimer() < PROGRESS_WINDOW) {
            return false;
        }
        float moved = horizontalDistance(enemy.progressAnchor(), position);
        boolean stalled = moving && moved < enemy.speed() * PROGRESS_WINDOW * PROGRESS_RATIO;
        enemy.progressAnchor(position);
        enemy.progressTimer(0f);
        return stalled;
    }

    private void startDetour(Enemy enemy, Vec3 position, Vec3 wish, float duration) {
        if (wish.lengthSquared() < 1e-6f) {
            return;
        }
        Vec3 direction = wish.normalize();
        Vec3 left = rotateY(direction, DETOUR_ANGLE);
        Vec3 right = rotateY(direction, -DETOUR_ANGLE);
        float leftClearance = clearance(position, left);
        float rightClearance = clearance(position, right);
        float sign = leftClearance >= rightClearance ? 1f : -1f;
        enemy.detourSign(sign);
        enemy.detourDirection(sign > 0f ? left : right);
        enemy.detourTime(duration);
        enemy.blockedTime(0f);
    }

    private float clearance(Vec3 origin, Vec3 direction) {
        if (direction.lengthSquared() < 1e-6f) {
            return 0f;
        }
        return collision.raycast(origin, direction.normalize(), DETOUR_CLEARANCE,
                        CollisionLayers.WORLD)
                .map(hit -> hit.distance())
                .orElse(DETOUR_CLEARANCE);
    }

    private void damagePlayer(float amount) {
        if (player.receiveDamage(amount)) {
            session.flashDamage(0.3f);
            sounds.play(Sound.HURT);
        }
    }

    private static Supplier<List<TextureData>> constant(List<TextureData> frames) {
        List<TextureData> copy = List.copyOf(frames);
        return () -> copy;
    }
}

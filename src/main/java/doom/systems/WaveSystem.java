package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Audio;
import doom.model.Enemy;
import doom.model.EnemyFactory;
import doom.model.Level;
import doom.model.WavePlan;
import mandarina.core.EngineLog;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Vec3;
import mandarina.render.TextureData;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Genera oleadas crecientes de enemigos.
 *
 * <p>Espera a que no queden enemigos, da un breve respiro y lanza la siguiente
 * oleada. La composición crece con {@link WavePlan}.</p>
 */
@EngineModule(id = "waves", priority = 935, autoInstall = false)
public final class WaveSystem implements EntitySystem {

    private static final float SPAWN_INTERVAL = 0.35f;
    private static final float BETWEEN_WAVES = 2.5f;
    private static final float BANNER_TIME = 2.2f;
    private static final float WAVE_BONUS = 50f;

    private final Level level;
    private final List<TextureData> bruteFrames;
    private final List<TextureData> shooterFrames;
    private final Random random;

    private GameSession session;
    private Audio audio;
    private int lastRunId = -1;
    private boolean active;
    private int pendingBrutes;
    private int pendingShooters;
    private float spawnTimer;
    private float betweenWaves;

    /**
     * @param level        nivel con los puntos de aparición
     * @param bruteFrames  fotogramas de los brutos
     * @param shooterFrames fotogramas de los tiradores
     * @param seed         semilla para reparto de apariciones
     */
    public WaveSystem(Level level, List<TextureData> bruteFrames,
                      List<TextureData> shooterFrames, long seed) {
        this.level = Objects.requireNonNull(level, "level");
        this.bruteFrames = List.copyOf(bruteFrames);
        this.shooterFrames = List.copyOf(shooterFrames);
        if (level.bruteSpawns().isEmpty() || level.shooterSpawns().isEmpty()) {
            throw new IllegalArgumentException("El nivel necesita puntos de aparición de enemigos");
        }
        this.random = new Random(seed);
    }

    @Override
    public void onStart(EngineServices services) {
        session = services.require(GameSession.class, "waves");
        audio = services.find(Audio.class).orElse(null);
    }

    @Override
    public void onFixedStep(World world, StepContext step) {
        if (session.state() != GameState.PLAYING) {
            return;
        }
        float dt = (float) step.deltaSeconds();

        if (session.runId() != lastRunId) {
            lastRunId = session.runId();
            active = false;
            pendingBrutes = 0;
            pendingShooters = 0;
            spawnTimer = 0;
            betweenWaves = 0;
            startNextWave();
            return;
        }

        if (!active) {
            betweenWaves -= dt;
            if (betweenWaves <= 0) {
                startNextWave();
            }
            return;
        }

        spawnTimer -= dt;
        if (spawnTimer <= 0 && pendingBrutes + pendingShooters > 0) {
            spawnOne(world);
            spawnTimer = SPAWN_INTERVAL;
        }

        if (pendingBrutes == 0 && pendingShooters == 0 && world.query(Enemy.class).isEmpty()) {
            session.addScore((int) (WAVE_BONUS * session.wave()));
            active = false;
            betweenWaves = BETWEEN_WAVES;
            session.waveBanner(BANNER_TIME);
            EngineLog.info("waves", "oleada " + session.wave() + " superada");
        }
    }

    private void startNextWave() {
        session.nextWave();
        WavePlan plan = WavePlan.forWave(session.wave());
        pendingBrutes = plan.brutes();
        pendingShooters = plan.shooters();
        active = true;
        spawnTimer = 0;
        session.waveBanner(BANNER_TIME);
        if (audio != null) {
            audio.play(Audio.Sound.WAVE);
        }
        EngineLog.info("waves", "oleada " + session.wave() + ": "
                + pendingBrutes + " brutos, " + pendingShooters + " tiradores");
    }

    private void spawnOne(World world) {
        boolean spawnBrute = pendingBrutes > 0
                && (pendingShooters == 0
                || random.nextFloat() < (float) pendingBrutes / (pendingBrutes + pendingShooters));

        if (spawnBrute) {
            pendingBrutes--;
            Enemy enemy = Enemy.brute(Math.min(7.5f, 5.2f + session.wave() * 0.15f));
            Vec3 spawn = pickSpawn(level.bruteSpawns());
            EnemyFactory.spawn(world, enemy, spawn, bruteFrames, 6f + session.wave() * 0.1f);
        } else {
            pendingShooters--;
            Enemy enemy = Enemy.shooter(Math.min(6.2f, 4.0f + session.wave() * 0.12f));
            Vec3 spawn = pickSpawn(level.shooterSpawns());
            EnemyFactory.spawn(world, enemy, spawn, shooterFrames, 5f + session.wave() * 0.1f);
        }
    }

    private Vec3 pickSpawn(List<Vec3> points) {
        Vec3 point = points.get(random.nextInt(points.size()));
        float jitterX = (random.nextFloat() - 0.5f) * 0.4f;
        float jitterZ = (random.nextFloat() - 0.5f) * 0.4f;
        return new Vec3(point.x() + jitterX, point.y(), point.z() + jitterZ);
    }
}

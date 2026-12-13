package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.Enemy;
import doom.model.EnemyFactory;
import doom.model.Level;
import doom.model.Player;
import doom.model.SpawnGate;
import doom.model.WavePlan;
import mandarina.core.EngineLog;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.StepContext;
import mandarina.ecs.EntitySystem;
import mandarina.ecs.World;
import mandarina.math.Vec3;
import mandarina.render.TextureData;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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
    private static final float SAFE_GATE_DISTANCE = 7f;
    private static final float SAFE_SPAWN_DISTANCE = 5f;

    private final Level level;
    private final Supplier<List<TextureData>> bruteFramesSource;
    private final Supplier<List<TextureData>> shooterFramesSource;
    private final Supplier<List<TextureData>> exploderFramesSource;
    private List<TextureData> bruteFrames = List.of();
    private List<TextureData> shooterFrames = List.of();
    private List<TextureData> exploderFrames = List.of();
    private final Random random;

    private GameSession session;
    private SoundPlayer sounds;
    private Player player;
    private int lastRunId = -1;
    private boolean active;
    private int pendingBrutes;
    private int pendingShooters;
    private int pendingExploders;
    private float spawnTimer;
    private float betweenWaves;
    private List<SpawnGate> activeGates = List.of();

    /**
     * Constructor clásico sin explosivos. Se conserva para pruebas y para
     * montajes que solo quieran brutos y tiradores.
     *
     * @param level        nivel con los puntos de aparición
     * @param bruteFrames  fotogramas de los brutos
     * @param shooterFrames fotogramas de los tiradores
     * @param seed         semilla para reparto de apariciones
     */
    public WaveSystem(Level level, List<TextureData> bruteFrames,
                      List<TextureData> shooterFrames, long seed) {
        this(level, constant(bruteFrames), constant(shooterFrames),
                constant(List.of()), seed);
    }

    /**
     * @param level          nivel con los puntos de aparición
     * @param bruteFrames    fotogramas de los brutos
     * @param shooterFrames  fotogramas de los tiradores
     * @param exploderFrames fotogramas de los gatos explosivos; vacío para desactivarlos
     * @param seed           semilla para reparto de apariciones
     */
    public WaveSystem(Level level, List<TextureData> bruteFrames,
                      List<TextureData> shooterFrames,
                      List<TextureData> exploderFrames, long seed) {
        this(level, constant(bruteFrames), constant(shooterFrames),
                constant(exploderFrames), seed);
    }

    /**
     * Los fotogramas se resuelven en {@link #onStart}, después de crear la
     * ventana.
     *
     * @param level               nivel con los puntos de aparición
     * @param bruteFramesSource   fotogramas de los brutos
     * @param shooterFramesSource fotogramas de los tiradores
     * @param exploderFramesSource fotogramas de los gatos explosivos
     * @param seed                semilla para reparto de apariciones
     */
    public WaveSystem(Level level,
                      Supplier<List<TextureData>> bruteFramesSource,
                      Supplier<List<TextureData>> shooterFramesSource,
                      Supplier<List<TextureData>> exploderFramesSource,
                      long seed) {
        this.level = Objects.requireNonNull(level, "level");
        this.bruteFramesSource = Objects.requireNonNull(bruteFramesSource,
                "bruteFramesSource");
        this.shooterFramesSource = Objects.requireNonNull(shooterFramesSource,
                "shooterFramesSource");
        this.exploderFramesSource = Objects.requireNonNull(exploderFramesSource,
                "exploderFramesSource");
        if (level.bruteSpawns().isEmpty() || level.shooterSpawns().isEmpty()
                || level.gates().isEmpty()) {
            throw new IllegalArgumentException("El nivel necesita puntos de aparición de enemigos");
        }
        this.random = new Random(seed);
    }

    @Override
    public void onStart(EngineServices services) {
        bruteFrames = resolve(bruteFramesSource, "bruteFrames");
        shooterFrames = resolve(shooterFramesSource, "shooterFrames");
        exploderFrames = resolve(exploderFramesSource, "exploderFrames");
        session = services.require(GameSession.class, "waves");
        sounds = services.require(SoundPlayer.class, "waves");
        player = services.require(Player.class, "waves");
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
            pendingExploders = 0;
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
        if (spawnTimer <= 0
                && pendingBrutes + pendingShooters + pendingExploders > 0) {
            spawnOne(world);
            spawnTimer = SPAWN_INTERVAL;
        }

        if (pendingBrutes == 0 && pendingShooters == 0 && pendingExploders == 0
                && world.query(Enemy.class).isEmpty()) {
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
        pendingExploders = exploderFrames.isEmpty()
                ? 0
                : WavePlan.explodersFor(session.wave());
        pendingBrutes = Math.max(1, plan.brutes() - pendingExploders);
        pendingShooters = plan.shooters();
        activeGates = chooseGates(session.wave());
        active = true;
        spawnTimer = 0;
        session.waveBanner(BANNER_TIME);
        sounds.play(Sound.WAVE);
        String gates = activeGates.stream()
                .map(SpawnGate::name)
                .collect(Collectors.joining(", "));
        EngineLog.info("waves", "oleada " + session.wave() + ": "
                + pendingBrutes + " brutos, " + pendingShooters + " tiradores, "
                + pendingExploders + " explosivos; portones: " + gates);
    }

    private List<SpawnGate> chooseGates(int wave) {
        List<SpawnGate> all = level.gates();
        if (all.isEmpty()) {
            return List.of();
        }
        int count = Math.min(all.size(), Math.min(5, 2 + wave / 4));
        List<SpawnGate> pool = new ArrayList<>();
        for (SpawnGate gate : all) {
            if (horizontalDistanceSquared(gate.spawn(), player.position())
                    > SAFE_GATE_DISTANCE * SAFE_GATE_DISTANCE) {
                pool.add(gate);
            }
        }
        if (pool.size() < count) {
            pool = new ArrayList<>(all);
        }
        List<SpawnGate> chosen = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            chosen.add(pool.remove(random.nextInt(pool.size())));
        }
        return List.copyOf(chosen);
    }

    private void spawnOne(World world) {
        int total = pendingBrutes + pendingShooters + pendingExploders;
        if (total <= 0) {
            return;
        }

        int roll = random.nextInt(total);
        if (roll < pendingBrutes) {
            pendingBrutes--;
            Enemy enemy = Enemy.brute(Math.min(7.5f, 5.2f + session.wave() * 0.15f));
            Vec3 spawn = pickGateSpawn();
            EnemyFactory.spawn(world, enemy, spawn, bruteFrames,
                    6f + session.wave() * 0.1f);
        } else if (roll < pendingBrutes + pendingShooters) {
            pendingShooters--;
            Enemy enemy = Enemy.shooter(Math.min(6.2f, 4.0f + session.wave() * 0.12f));
            Vec3 spawn = pickGateSpawn();
            EnemyFactory.spawn(world, enemy, spawn, shooterFrames,
                    Math.min(20f, 16f + session.wave() * 0.1f));
        } else {
            pendingExploders--;
            Enemy enemy = Enemy.exploder(Math.min(6.8f, 4.4f + session.wave() * 0.14f));
            Vec3 spawn = pickGateSpawn();
            EnemyFactory.spawn(world, enemy, spawn, exploderFrames,
                    Math.min(26f, 20f + session.wave() * 0.15f));
        }
    }

    private Vec3 pickGateSpawn() {
        SpawnGate gate = activeGates.get(random.nextInt(activeGates.size()));
        for (int attempt = 0; attempt < activeGates.size() - 1; attempt++) {
            if (horizontalDistanceSquared(gate.spawn(), player.position())
                    > SAFE_SPAWN_DISTANCE * SAFE_SPAWN_DISTANCE) {
                break;
            }
            gate = activeGates.get(random.nextInt(activeGates.size()));
        }
        Vec3 point = gate.spawn();
        float jitterX = (random.nextFloat() - 0.5f) * 0.5f;
        float jitterZ = (random.nextFloat() - 0.5f) * 0.5f;
        return new Vec3(point.x() + jitterX, point.y(), point.z() + jitterZ);
    }

    private static float horizontalDistanceSquared(Vec3 a, Vec3 b) {
        float dx = a.x() - b.x();
        float dz = a.z() - b.z();
        return dx * dx + dz * dz;
    }

    private static List<TextureData> resolve(Supplier<List<TextureData>> source, String name) {
        return List.copyOf(Objects.requireNonNull(source.get(), name));
    }

    private static Supplier<List<TextureData>> constant(List<TextureData> frames) {
        List<TextureData> copy = List.copyOf(frames);
        return () -> copy;
    }
}

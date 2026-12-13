package doom.model;

import mandarina.collision.Aabb;
import mandarina.collision.BoxCollider;
import mandarina.ecs.Entity;
import mandarina.ecs.MatrixTransform;
import mandarina.ecs.World;
import mandarina.math.Mat4;
import mandarina.math.Vec3;
import mandarina.render.MeshRenderer;
import mandarina.render.Model;

import java.util.ArrayList;
import java.util.List;

/**
 * Arena única del juego: una fundición abandonada con un crisol central.
 *
 * <p>El patio bajo queda rodeado por una pasarela elevada a la que se sube por
 * cuatro rampas. Los enemigos salen de ocho portones repartidos por el
 * perímetro. La geometría se construye con cajas y una cuña para las rampas;
 * cada rampa dibuja una pendiente suave y colisiona con un prisma inclinado
 * paralelo a esa pendiente, sin escalones.</p>
 */
public final class Level {

    private static final float ARENA_HALF = 20f;
    private static final float INNER_HALF = 19f;
    private static final float COURTYARD_HALF = 12f;
    private static final float WALL_HEIGHT = 8f;
    private static final float TERRACE_HEIGHT = 2f;
    private static final float RAMP_WIDTH = 7f;
    private static final float RAMP_RUN = 7f;
    private static final float RAMP_LOW = 5f;
    private static final float RAMP_HIGH = 12f;
    /** Grosor del prisma inclinado que sirve de colisión bajo la rampa. */
    private static final float RAMP_THICKNESS = TERRACE_HEIGHT;
    private static final float GATE_OFFSET = 8f;
    private static final float GATE_SPAWN_INSET = 1.5f;

    private static final Vec3 LOWER_FLOOR = new Vec3(0.34f, 0.35f, 0.37f);
    private static final Vec3 UPPER_FLOOR = new Vec3(0.46f, 0.47f, 0.50f);
    private static final Vec3 WALL = new Vec3(0.46f, 0.44f, 0.47f);
    private static final Vec3 WALL_TRIM = new Vec3(0.23f, 0.23f, 0.25f);
    private static final Vec3 CEILING = new Vec3(0.20f, 0.21f, 0.25f);
    private static final Vec3 METAL = new Vec3(0.36f, 0.38f, 0.41f);
    private static final Vec3 DARK = new Vec3(0.13f, 0.13f, 0.15f);
    private static final Vec3 RUST = new Vec3(0.52f, 0.27f, 0.16f);
    private static final Vec3 CARGO = new Vec3(0.42f, 0.42f, 0.22f);
    private static final Vec3 HAZARD = new Vec3(0.88f, 0.67f, 0.12f);
    private static final Vec3 RAMP_COLOR = new Vec3(0.46f, 0.35f, 0.25f);
    private static final Vec3 GLOW_ORANGE = new Vec3(1.0f, 0.45f, 0.10f);
    private static final Vec3 GLOW_RED = new Vec3(0.90f, 0.13f, 0.10f);
    private static final Vec3 GLOW_GREEN = new Vec3(0.20f, 0.82f, 0.30f);
    private static final Vec3 GLOW_CYAN = new Vec3(0.16f, 0.72f, 0.88f);
    private static final Vec3 GRATE = new Vec3(0.18f, 0.23f, 0.20f);

    private static final Aabb CUBE = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.5f, 0.5f, 0.5f));
    private static final Model RAMP_MODEL = new Model(ArenaMesh.ramp(), null);

    private final List<Vec3> bruteSpawns = new ArrayList<>();
    private final List<Vec3> shooterSpawns = new ArrayList<>();
    private final List<SpawnGate> gates = new ArrayList<>();
    private final List<RampPath> ramps = new ArrayList<>();
    private Vec3 playerSpawn = new Vec3(0f, 0.9f, 3f);
    private float spawnYaw = (float) Math.PI;

    /**
     * Construye el nivel en el mundo.
     *
     * @param world mundo destino; se asume vacío
     * @return centro del cuerpo del jugador al aparecer
     */
    public Vec3 build(World world) {
        gates.clear();
        ramps.clear();
        bruteSpawns.clear();
        shooterSpawns.clear();

        buildFloors(world);
        buildWalls(world);
        buildCeiling(world);
        buildRamps(world);
        buildGates(world);
        buildFurnace(world);
        buildWorkshop(world);
        buildControlRoom(world);
        buildSump(world);
        buildCrucible(world);
        buildTerraceDetails(world);

        playerSpawn = new Vec3(0f, 0.9f, 3f);
        spawnYaw = (float) Math.PI;

        for (SpawnGate gate : gates) {
            bruteSpawns.add(gate.spawn());
            shooterSpawns.add(gate.spawn());
        }

        return playerSpawn;
    }

    /** @return punto de aparición del jugador */
    public Vec3 playerSpawn() {
        return playerSpawn;
    }

    /** @return orientación inicial del jugador en radianes */
    public float spawnYaw() {
        return spawnYaw;
    }

    /** @return puntos del suelo donde pueden aparecer brutos */
    public List<Vec3> bruteSpawns() {
        return List.copyOf(bruteSpawns);
    }

    /** @return puntos del suelo donde pueden aparecer tiradores */
    public List<Vec3> shooterSpawns() {
        return List.copyOf(shooterSpawns);
    }

    /** @return portones del nivel */
    public List<SpawnGate> gates() {
        return List.copyOf(gates);
    }

    /** @return rutas de las rampas */
    public List<RampPath> ramps() {
        return List.copyOf(ramps);
    }

    /** @return altura del suelo de la pasarela superior */
    public float terraceHeight() {
        return TERRACE_HEIGHT;
    }

    private void buildFloors(World world) {
        block(world, new Vec3(0f, -0.5f, 0f),
                new Vec3(COURTYARD_HALF * 2f, 1f, COURTYARD_HALF * 2f), LOWER_FLOOR);

        float ringDepth = INNER_HALF - COURTYARD_HALF;
        block(world, new Vec3(0f, TERRACE_HEIGHT / 2f, -(COURTYARD_HALF + ringDepth / 2f)),
                new Vec3(INNER_HALF * 2f, TERRACE_HEIGHT, ringDepth), UPPER_FLOOR);
        block(world, new Vec3(0f, TERRACE_HEIGHT / 2f, COURTYARD_HALF + ringDepth / 2f),
                new Vec3(INNER_HALF * 2f, TERRACE_HEIGHT, ringDepth), UPPER_FLOOR);
        block(world, new Vec3(-(COURTYARD_HALF + ringDepth / 2f), TERRACE_HEIGHT / 2f, 0f),
                new Vec3(ringDepth, TERRACE_HEIGHT, COURTYARD_HALF * 2f), UPPER_FLOOR);
        block(world, new Vec3(COURTYARD_HALF + ringDepth / 2f, TERRACE_HEIGHT / 2f, 0f),
                new Vec3(ringDepth, TERRACE_HEIGHT, COURTYARD_HALF * 2f), UPPER_FLOOR);
    }

    private void buildWalls(World world) {
        block(world, new Vec3(0f, WALL_HEIGHT / 2f, -INNER_HALF - 0.5f),
                new Vec3(ARENA_HALF * 2f, WALL_HEIGHT, 1f), WALL);
        block(world, new Vec3(0f, WALL_HEIGHT / 2f, INNER_HALF + 0.5f),
                new Vec3(ARENA_HALF * 2f, WALL_HEIGHT, 1f), WALL);
        block(world, new Vec3(-INNER_HALF - 0.5f, WALL_HEIGHT / 2f, 0f),
                new Vec3(1f, WALL_HEIGHT, ARENA_HALF * 2f), WALL);
        block(world, new Vec3(INNER_HALF + 0.5f, WALL_HEIGHT / 2f, 0f),
                new Vec3(1f, WALL_HEIGHT, ARENA_HALF * 2f), WALL);

        addWallDetails(world);
    }

    private void addWallDetails(World world) {
        float[] northSouthX = {-16f, -12f, -4f, 0f, 4f, 12f, 16f};
        for (float x : northSouthX) {
            decor(world, new Vec3(x, 5f, -INNER_HALF + 0.14f),
                    new Vec3(0.5f, 6f, 0.28f), WALL_TRIM);
            decor(world, new Vec3(x, 5f, INNER_HALF - 0.14f),
                    new Vec3(0.5f, 6f, 0.28f), WALL_TRIM);
        }

        float[] eastWestZ = {-16f, -12f, -4f, 0f, 4f, 12f, 16f};
        for (float z : eastWestZ) {
            decor(world, new Vec3(-INNER_HALF + 0.14f, 5f, z),
                    new Vec3(0.28f, 6f, 0.5f), WALL_TRIM);
            decor(world, new Vec3(INNER_HALF - 0.14f, 5f, z),
                    new Vec3(0.28f, 6f, 0.5f), WALL_TRIM);
        }

        decor(world, new Vec3(0f, 6.4f, -INNER_HALF + 0.2f),
                new Vec3(38f, 0.4f, 0.4f), RUST);
        decor(world, new Vec3(0f, 6.4f, INNER_HALF - 0.2f),
                new Vec3(38f, 0.4f, 0.4f), RUST);
        decor(world, new Vec3(-INNER_HALF + 0.2f, 6.4f, 0f),
                new Vec3(0.4f, 0.4f, 38f), RUST);
        decor(world, new Vec3(INNER_HALF - 0.2f, 6.4f, 0f),
                new Vec3(0.4f, 0.4f, 38f), RUST);
    }

    private void buildCeiling(World world) {
        float skylight = 7f;
        float edge = ARENA_HALF;
        block(world, new Vec3(0f, WALL_HEIGHT + 0.5f, -(skylight + (edge - skylight) / 2f)),
                new Vec3(ARENA_HALF * 2f, 1f, edge - skylight), CEILING);
        block(world, new Vec3(0f, WALL_HEIGHT + 0.5f, skylight + (edge - skylight) / 2f),
                new Vec3(ARENA_HALF * 2f, 1f, edge - skylight), CEILING);
        block(world, new Vec3(-(skylight + (edge - skylight) / 2f), WALL_HEIGHT + 0.5f, 0f),
                new Vec3(edge - skylight, 1f, skylight * 2f), CEILING);
        block(world, new Vec3(skylight + (edge - skylight) / 2f, WALL_HEIGHT + 0.5f, 0f),
                new Vec3(edge - skylight, 1f, skylight * 2f), CEILING);

        decor(world, new Vec3(0f, WALL_HEIGHT - 0.35f, -3f),
                new Vec3(14f, 0.35f, 0.4f), DARK);
        decor(world, new Vec3(0f, WALL_HEIGHT - 0.35f, 3f),
                new Vec3(14f, 0.35f, 0.4f), DARK);
        decor(world, new Vec3(0f, WALL_HEIGHT - 0.35f, 0f),
                new Vec3(0.4f, 0.35f, 14f), DARK);
    }

    private void buildRamps(World world) {
        addRamp(world, new Vec3(0f, 0f, -RAMP_LOW), new Vec3(0f, TERRACE_HEIGHT, -RAMP_HIGH),
                new Vec3(0f, 0f, -1f));
        addRamp(world, new Vec3(0f, 0f, RAMP_LOW), new Vec3(0f, TERRACE_HEIGHT, RAMP_HIGH),
                new Vec3(0f, 0f, 1f));
        addRamp(world, new Vec3(-RAMP_LOW, 0f, 0f), new Vec3(-RAMP_HIGH, TERRACE_HEIGHT, 0f),
                new Vec3(-1f, 0f, 0f));
        addRamp(world, new Vec3(RAMP_LOW, 0f, 0f), new Vec3(RAMP_HIGH, TERRACE_HEIGHT, 0f),
                new Vec3(1f, 0f, 0f));
    }

    private void addRamp(World world, Vec3 low, Vec3 high, Vec3 direction) {
        float yaw = (float) Math.atan2(direction.x(), direction.z());
        Mat4 matrix = Mat4.translation(low)
                .multiply(Mat4.rotationY(yaw))
                .multiply(Mat4.scale(new Vec3(RAMP_WIDTH, TERRACE_HEIGHT, RAMP_RUN)));
        Entity visual = world.create();
        world.add(visual, new MatrixTransform(matrix));
        world.add(visual, new MeshRenderer(RAMP_MODEL, RAMP_COLOR));

        addRampCollider(world, low, high, direction);

        Vec3 base = low.add(direction.scale(-0.55f));
        Vec3 baseSize = Math.abs(direction.x()) > 0.5f
                ? new Vec3(0.9f, 0.08f, RAMP_WIDTH)
                : new Vec3(RAMP_WIDTH, 0.08f, 0.9f);
        decor(world, new Vec3(base.x(), 0.04f, base.z()), baseSize, HAZARD);

        Vec3 top = high.add(direction.scale(0.55f));
        Vec3 topSize = Math.abs(direction.x()) > 0.5f
                ? new Vec3(0.9f, 0.08f, RAMP_WIDTH)
                : new Vec3(RAMP_WIDTH, 0.08f, 0.9f);
        decor(world, new Vec3(top.x(), TERRACE_HEIGHT + 0.04f, top.z()), topSize, HAZARD);

        ramps.add(new RampPath(
                new Vec3(low.x(), 0f, low.z()),
                new Vec3(high.x(), TERRACE_HEIGHT, high.z()),
                RAMP_WIDTH));
    }

    /**
     * Crea el prisma inclinado que colisiona con la rampa.
     *
     * <p>La cara superior de la caja coincide con la pendiente dibujada, así el
     * cuerpo sube de forma continua en vez de saltar entre escalones. El prisma
     * es lo bastante grueso para que nadie pueda colarse por debajo.</p>
     */
    private static void addRampCollider(World world, Vec3 low, Vec3 high, Vec3 direction) {
        Vec3 surface = high.sub(low);
        float slopeLength = surface.length();
        Vec3 upSlope = surface.scale(1f / slopeLength);
        Vec3 widthAxis = new Vec3(-direction.z(), 0f, direction.x());
        Vec3 normal = widthAxis.cross(upSlope).normalize();

        Vec3 topCenter = low.add(high).scale(0.5f);
        Vec3 center = topCenter.sub(normal.scale(RAMP_THICKNESS * 0.5f));
        Mat4 matrix = Mat4.basis(
                widthAxis.scale(RAMP_WIDTH),
                normal.scale(RAMP_THICKNESS),
                upSlope.scale(slopeLength),
                center);

        Entity entity = world.create();
        world.add(entity, new MatrixTransform(matrix));
        world.add(entity, new BoxCollider(CUBE, CollisionLayers.WORLD));
    }

    private void buildGates(World world) {
        addGate(world, "N1", new Vec3(-GATE_OFFSET, 0f, -INNER_HALF),
                new Vec3(0f, 0f, 1f), GLOW_RED);
        addGate(world, "N2", new Vec3(GATE_OFFSET, 0f, -INNER_HALF),
                new Vec3(0f, 0f, 1f), GLOW_RED);
        addGate(world, "S1", new Vec3(-GATE_OFFSET, 0f, INNER_HALF),
                new Vec3(0f, 0f, -1f), GLOW_GREEN);
        addGate(world, "S2", new Vec3(GATE_OFFSET, 0f, INNER_HALF),
                new Vec3(0f, 0f, -1f), GLOW_GREEN);
        addGate(world, "W1", new Vec3(-INNER_HALF, 0f, -GATE_OFFSET),
                new Vec3(1f, 0f, 0f), GLOW_CYAN);
        addGate(world, "W2", new Vec3(-INNER_HALF, 0f, GATE_OFFSET),
                new Vec3(1f, 0f, 0f), GLOW_CYAN);
        addGate(world, "E1", new Vec3(INNER_HALF, 0f, -GATE_OFFSET),
                new Vec3(-1f, 0f, 0f), GLOW_ORANGE);
        addGate(world, "E2", new Vec3(INNER_HALF, 0f, GATE_OFFSET),
                new Vec3(-1f, 0f, 0f), GLOW_ORANGE);
    }

    private void addGate(World world, String name, Vec3 wallPoint, Vec3 inward, Vec3 accent) {
        boolean alongX = Math.abs(inward.z()) > 0.5f;
        Vec3 tangent = new Vec3(-inward.z(), 0f, inward.x());
        Vec3 portal = wallPoint.add(inward.scale(0.06f)).add(new Vec3(0f, 3.8f, 0f));

        Vec3 recessSize = alongX
                ? new Vec3(3.8f, 3.8f, 0.12f)
                : new Vec3(0.12f, 3.8f, 3.8f);
        decor(world, portal, recessSize, DARK);

        Vec3 glowCenter = portal.add(inward.scale(0.09f));
        Vec3 glowSize = alongX
                ? new Vec3(3.1f, 3.2f, 0.06f)
                : new Vec3(0.06f, 3.2f, 3.1f);
        decor(world, glowCenter, glowSize, accent);

        Vec3 seamSize = alongX
                ? new Vec3(0.22f, 3.2f, 0.05f)
                : new Vec3(0.05f, 3.2f, 0.22f);
        decor(world, glowCenter.add(inward.scale(0.03f)), seamSize, DARK);

        Vec3 pillarBase = portal.add(inward.scale(0.25f));
        Vec3 pillarSize = alongX
                ? new Vec3(0.55f, 4.5f, 0.65f)
                : new Vec3(0.65f, 4.5f, 0.55f);
        block(world, pillarBase.add(tangent.scale(2.05f)), pillarSize, METAL);
        block(world, pillarBase.add(tangent.scale(-2.05f)), pillarSize, METAL);

        Vec3 lintelSize = alongX
                ? new Vec3(4.7f, 0.55f, 0.65f)
                : new Vec3(0.65f, 0.55f, 4.7f);
        block(world, pillarBase.add(new Vec3(0f, 2.05f, 0f)), lintelSize, METAL);

        Vec3 lightSize = alongX
                ? new Vec3(0.55f, 0.35f, 0.35f)
                : new Vec3(0.35f, 0.35f, 0.55f);
        decor(world, portal.add(new Vec3(0f, 2.55f, 0f)).add(inward.scale(0.35f)),
                lightSize, accent);

        Vec3 thresholdCenter = wallPoint.add(inward.scale(0.95f))
                .add(new Vec3(0f, TERRACE_HEIGHT + 0.04f, 0f));
        Vec3 thresholdSize = alongX
                ? new Vec3(4.3f, 0.08f, 1.3f)
                : new Vec3(1.3f, 0.08f, 4.3f);
        decor(world, thresholdCenter, thresholdSize, HAZARD);

        Vec3 spawn = wallPoint.add(inward.scale(GATE_SPAWN_INSET))
                .add(new Vec3(0f, TERRACE_HEIGHT, 0f));
        gates.add(new SpawnGate(name, spawn, portal, accent));
    }

    private void buildFurnace(World world) {
        Vec3 center = new Vec3(-7.5f, 2f, -7.5f);
        block(world, center, new Vec3(5f, 4f, 5f), RUST);
        decor(world, new Vec3(-7.5f, 2.2f, -4.96f),
                new Vec3(2.6f, 1.6f, 0.08f), GLOW_ORANGE);
        decor(world, new Vec3(-4.96f, 2.2f, -7.5f),
                new Vec3(0.08f, 1.6f, 2.6f), GLOW_ORANGE);

        decor(world, new Vec3(-7.5f, 6f, -7.5f), new Vec3(1.2f, 4f, 1.2f), METAL);
        decor(world, new Vec3(-7.5f, 4.2f, -7.5f), new Vec3(1.8f, 0.3f, 1.8f), DARK);

        decor(world, new Vec3(-7.5f, 4.4f, -14.5f),
                new Vec3(0.6f, 0.6f, 9f), RUST);
        decor(world, new Vec3(-15.5f, 4.4f, -7.5f),
                new Vec3(7f, 0.6f, 0.6f), RUST);
        decor(world, new Vec3(-7.5f, 4.4f, -18.4f),
                new Vec3(1.1f, 1.1f, 1.1f), DARK);
        decor(world, new Vec3(-18.4f, 4.4f, -7.5f),
                new Vec3(1.1f, 1.1f, 1.1f), DARK);

        block(world, new Vec3(-5.2f, 0.35f, -5.2f), new Vec3(1.4f, 0.7f, 1.2f), RUST);
        block(world, new Vec3(-9.6f, 0.25f, -4.9f), new Vec3(1.2f, 0.5f, 1.0f), METAL);
        block(world, new Vec3(-5.0f, 0.3f, -9.6f), new Vec3(1.0f, 0.6f, 1.2f), DARK);
    }

    private void buildWorkshop(World world) {
        block(world, new Vec3(7.5f, 0.9f, -8.5f), new Vec3(3f, 1.8f, 2.2f), CARGO);
        block(world, new Vec3(7.5f, 2.6f, -8.5f), new Vec3(2.4f, 1.6f, 1.8f), RUST);
        block(world, new Vec3(5.2f, 0.5f, -9f), new Vec3(1.8f, 1f, 1.2f), METAL);
        block(world, new Vec3(10.5f, 0.75f, -5.5f), new Vec3(1.5f, 1.5f, 1.5f), CARGO);
        block(world, new Vec3(10.8f, 0.6f, -9.8f), new Vec3(1.6f, 1.2f, 0.8f), DARK);

        decor(world, new Vec3(8f, 6.8f, -8f), new Vec3(0.12f, 2.4f, 0.12f), DARK);
        decor(world, new Vec3(8f, 5.5f, -8f), new Vec3(0.7f, 0.25f, 0.7f), GLOW_ORANGE);
        decor(world, new Vec3(10.8f, 1.35f, -9.35f),
                new Vec3(1.0f, 0.3f, 0.05f), GLOW_GREEN);
    }

    private void buildControlRoom(World world) {
        decor(world, new Vec3(7.5f, 0.05f, 7.5f), new Vec3(6f, 0.1f, 6f), DARK);
        block(world, new Vec3(7.5f, 1.6f, 10.2f), new Vec3(6f, 3.2f, 0.4f), METAL);
        block(world, new Vec3(10.2f, 1.6f, 7.5f), new Vec3(0.4f, 3.2f, 6f), METAL);
        // Rellena las rendijas contra la pasarela: eran callejones sin salida
        // donde los enemigos se quedaban rebotando.
        block(world, new Vec3(11.2f, 1.6f, 8.25f), new Vec3(1.6f, 3.2f, 7.5f), METAL);
        block(world, new Vec3(8.25f, 1.6f, 11.2f), new Vec3(7.5f, 3.2f, 1.6f), METAL);
        block(world, new Vec3(7.5f, 3.35f, 7.5f), new Vec3(6.4f, 0.3f, 6.4f), DARK);

        block(world, new Vec3(7.8f, 0.55f, 9.2f), new Vec3(2.4f, 1.1f, 1f), DARK);
        decor(world, new Vec3(7.8f, 1.2f, 9.72f),
                new Vec3(2f, 0.5f, 0.06f), GLOW_CYAN);
        block(world, new Vec3(9.2f, 0.55f, 7f), new Vec3(1f, 1.1f, 2f), DARK);
        decor(world, new Vec3(9.72f, 1.2f, 7f),
                new Vec3(0.06f, 0.5f, 1.6f), GLOW_CYAN);

        decor(world, new Vec3(7.5f, 6.6f, 7.5f), new Vec3(0.12f, 2.2f, 0.12f), DARK);
        decor(world, new Vec3(7.5f, 5.4f, 7.5f), new Vec3(0.6f, 0.2f, 0.6f), GLOW_CYAN);
    }

    private void buildSump(World world) {
        decor(world, new Vec3(-7.5f, 0.03f, 7.5f), new Vec3(5f, 0.06f, 5f), GRATE);
        decor(world, new Vec3(-7.5f, 0.1f, 7.5f), new Vec3(2.4f, 0.04f, 2.4f),
                new Vec3(0.55f, 0.62f, 0.65f));

        block(world, new Vec3(-10f, 0.3f, 7.5f), new Vec3(4f, 0.6f, 0.6f), RUST);
        decor(world, new Vec3(-11.5f, 1.2f, 7.5f), new Vec3(1.6f, 0.5f, 0.5f), RUST);
        decor(world, new Vec3(-15.5f, 4.4f, 7.5f), new Vec3(7f, 0.6f, 0.6f), RUST);
        decor(world, new Vec3(-18.4f, 4.4f, 7.5f), new Vec3(1.1f, 1.1f, 1.1f), DARK);

        block(world, new Vec3(-6f, 0.3f, 5.5f), new Vec3(1.2f, 0.6f, 1.2f), METAL);
        block(world, new Vec3(-9f, 0.25f, 10.5f), new Vec3(1.2f, 0.5f, 1f), RUST);
    }

    private void buildCrucible(World world) {
        decor(world, new Vec3(0f, 0.02f, 0f), new Vec3(5.2f, 0.04f, 5.2f), DARK);

        for (int i = 0; i < 8; i++) {
            float angle = (float) (Math.PI / 8.0 + i * Math.PI / 4.0);
            float x = (float) (Math.sin(angle) * 3.4f);
            float z = (float) (Math.cos(angle) * 3.4f);
            rotatedDecor(world, new Vec3(x, 0.04f, z), angle,
                    new Vec3(2.7f, 0.06f, 0.45f), METAL);

            float innerX = (float) (Math.sin(angle) * 2.6f);
            float innerZ = (float) (Math.cos(angle) * 2.6f);
            rotatedDecor(world, new Vec3(innerX, 0.05f, innerZ), angle,
                    new Vec3(2.1f, 0.04f, 0.22f), GLOW_ORANGE);
        }

        decor(world, new Vec3(0f, 0.03f, 0f), new Vec3(2.4f, 0.03f, 2.4f), RUST);
        decor(world, new Vec3(0f, 0.04f, 4.6f), new Vec3(0.5f, 0.03f, 2f), HAZARD);
        decor(world, new Vec3(0f, 0.04f, -4.6f), new Vec3(0.5f, 0.03f, 2f), HAZARD);
        decor(world, new Vec3(4.6f, 0.04f, 0f), new Vec3(2f, 0.03f, 0.5f), HAZARD);
        decor(world, new Vec3(-4.6f, 0.04f, 0f), new Vec3(2f, 0.03f, 0.5f), HAZARD);
    }

    private void buildTerraceDetails(World world) {
        float edge = COURTYARD_HALF + 0.3f;
        decor(world, new Vec3(-7.75f, TERRACE_HEIGHT + 0.03f, -edge),
                new Vec3(8.5f, 0.06f, 0.45f), METAL);
        decor(world, new Vec3(7.75f, TERRACE_HEIGHT + 0.03f, -edge),
                new Vec3(8.5f, 0.06f, 0.45f), METAL);
        decor(world, new Vec3(-7.75f, TERRACE_HEIGHT + 0.03f, edge),
                new Vec3(8.5f, 0.06f, 0.45f), METAL);
        decor(world, new Vec3(7.75f, TERRACE_HEIGHT + 0.03f, edge),
                new Vec3(8.5f, 0.06f, 0.45f), METAL);
        decor(world, new Vec3(-edge, TERRACE_HEIGHT + 0.03f, -7.75f),
                new Vec3(0.45f, 0.06f, 8.5f), METAL);
        decor(world, new Vec3(-edge, TERRACE_HEIGHT + 0.03f, 7.75f),
                new Vec3(0.45f, 0.06f, 8.5f), METAL);
        decor(world, new Vec3(edge, TERRACE_HEIGHT + 0.03f, -7.75f),
                new Vec3(0.45f, 0.06f, 8.5f), METAL);
        decor(world, new Vec3(edge, TERRACE_HEIGHT + 0.03f, 7.75f),
                new Vec3(0.45f, 0.06f, 8.5f), METAL);

        block(world, new Vec3(-16.5f, 2.6f, -16.5f), new Vec3(1.6f, 1.2f, 1.6f), CARGO);
        block(world, new Vec3(16.5f, 2.5f, -16.5f), new Vec3(1.2f, 1f, 1.2f), METAL);
        block(world, new Vec3(-16.5f, 2.5f, 16.5f), new Vec3(1.4f, 1f, 1.4f), RUST);
        block(world, new Vec3(16.5f, 2.6f, 16.5f), new Vec3(1.4f, 1.2f, 1.4f), CARGO);
    }

    private static void block(World world, Vec3 center, Vec3 size, Vec3 color) {
        addBox(world, center, size, color, true, true);
    }

    private static void decor(World world, Vec3 center, Vec3 size, Vec3 color) {
        addBox(world, center, size, color, false, true);
    }

    private static void rotatedDecor(World world, Vec3 center, float yaw, Vec3 size, Vec3 color) {
        Entity entity = world.create();
        world.add(entity, new MatrixTransform(Mat4.translation(center)
                .multiply(Mat4.rotationY(yaw))
                .multiply(Mat4.scale(size))));
        world.add(entity, new MeshRenderer(color));
    }

    private static void addBox(World world, Vec3 center, Vec3 size, Vec3 color,
                               boolean collider, boolean render) {
        Entity entity = world.create();
        world.add(entity, new MatrixTransform(
                Mat4.translation(center).multiply(Mat4.scale(size))));
        if (render) {
            world.add(entity, new MeshRenderer(color));
        }
        if (collider) {
            world.add(entity, new BoxCollider(CUBE, CollisionLayers.WORLD));
        }
    }
}

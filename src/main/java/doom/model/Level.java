package doom.model;

import mandarina.collision.Aabb;
import mandarina.collision.BoxCollider;
import mandarina.ecs.Entity;
import mandarina.ecs.MatrixTransform;
import mandarina.ecs.World;
import mandarina.math.Mat4;
import mandarina.math.Vec3;
import mandarina.render.MeshRenderer;

import java.util.ArrayList;
import java.util.List;

/**
 * Nivel único del juego, definido como un grid de texto.
 *
 * <ul>
 *   <li>{@code #} pared</li>
 *   <li>{@code .} suelo libre</li>
 *   <li>{@code P} aparición del jugador</li>
 * </ul>
 *
 * <p>Cada pared es un cubo escalado con su caja de colisión. El suelo y el
 * techo también son sólidos para que el jugador no caiga ni salga del mapa.</p>
 */
public final class Level {

    private static final String[] MAP = {
            "################",
            "#..............#",
            "#..##......##..#",
            "#..##......##..#",
            "#..............#",
            "#....##..##....#",
            "#..............#",
            "#..P...........#",
            "#..............#",
            "#....##..##....#",
            "#..............#",
            "#..##......##..#",
            "#..##......##..#",
            "#..............#",
            "#..............#",
            "################"
    };

    private static final float WALL_HEIGHT = 3f;
    private static final int WORLD_LAYER = 1;
    private static final Vec3 WALL_COLOR = new Vec3(0.55f, 0.34f, 0.30f);
    private static final Vec3 FLOOR_COLOR = new Vec3(0.42f, 0.42f, 0.45f);
    private static final Vec3 CEILING_COLOR = new Vec3(0.22f, 0.22f, 0.26f);
    private static final Aabb CUBE = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.5f, 0.5f, 0.5f));

    private static final int[][] BRUTE_CELLS = {
            {3, 9}, {8, 4}, {11, 5}, {5, 12}, {12, 3}
    };

    private static final int[][] SHOOTER_CELLS = {
            {12, 10}, {2, 13}, {9, 13}, {14, 6}
    };

    private final List<Vec3> bruteSpawns = new ArrayList<>();
    private final List<Vec3> shooterSpawns = new ArrayList<>();
    private Vec3 playerSpawn = new Vec3(0f, 0.9f, 0f);

    /**
     * Construye el nivel en el mundo.
     *
     * @param world mundo destino; se asume vacío
     * @return centro del cuerpo del jugador al aparecer
     */
    public Vec3 build(World world) {
        int columns = MAP[0].length();
        int rows = MAP.length;
        float centerX = columns / 2f;
        float centerZ = rows / 2f;

        block(world, new Vec3(0f, -0.5f, 0f),
                new Vec3(columns, 1f, rows), FLOOR_COLOR);
        block(world, new Vec3(0f, WALL_HEIGHT + 0.5f, 0f),
                new Vec3(columns, 1f, rows), CEILING_COLOR);

        playerSpawn = new Vec3(0f, 0.9f, 0f);

        for (int row = 0; row < rows; row++) {
            String line = MAP[row];
            for (int column = 0; column < columns; column++) {
                char cell = line.charAt(column);
                float x = column + 0.5f - centerX;
                float z = row + 0.5f - centerZ;

                if (cell == '#') {
                    block(world, new Vec3(x, WALL_HEIGHT / 2f, z),
                            new Vec3(1f, WALL_HEIGHT, 1f), WALL_COLOR);
                } else if (cell == 'P') {
                    playerSpawn = new Vec3(x, 0.9f, z);
                }
            }
        }

        bruteSpawns.clear();
        for (int[] cell : BRUTE_CELLS) {
            bruteSpawns.add(cell(cell, centerX, centerZ));
        }

        shooterSpawns.clear();
        for (int[] cell : SHOOTER_CELLS) {
            shooterSpawns.add(cell(cell, centerX, centerZ));
        }

        return playerSpawn;
    }

    /** @return punto de aparición del jugador */
    public Vec3 playerSpawn() {
        return playerSpawn;
    }

    /** @return puntos del suelo donde pueden aparecer brutos */
    public List<Vec3> bruteSpawns() {
        return List.copyOf(bruteSpawns);
    }

    /** @return puntos del suelo donde pueden aparecer tiradores */
    public List<Vec3> shooterSpawns() {
        return List.copyOf(shooterSpawns);
    }

    private static Vec3 cell(int[] position, float centerX, float centerZ) {
        return new Vec3(position[0] + 0.5f - centerX, 0f, position[1] + 0.5f - centerZ);
    }

    private static void block(World world, Vec3 position, Vec3 scale, Vec3 color) {
        Entity entity = world.create();
        world.add(entity, new MatrixTransform(
                Mat4.translation(position).multiply(Mat4.scale(scale))));
        world.add(entity, new MeshRenderer(color));
        world.add(entity, new BoxCollider(CUBE, WORLD_LAYER));
    }
}

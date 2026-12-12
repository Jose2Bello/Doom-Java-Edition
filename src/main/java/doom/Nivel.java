package doom;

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
 * Nivel unico del juego, definido como un grid de texto.
 *
 * <ul>
 *   <li>{@code #} pared</li>
 *   <li>{@code .} suelo libre</li>
 *   <li>{@code P} aparicion del jugador</li>
 * </ul>
 *
 * <p>Cada pared es un cubo escalado con su caja de colision. El suelo y el
 * techo tambien son solidos, para que el jugador no caiga ni salga del mapa.</p>
 */
public final class Nivel {

    private static final String[] MAPA = {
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

    private static final float ALTO_PARED = 3f;
    private static final int CAPA_MUNDO = 1;
    private static final Vec3 COLOR_PARED = new Vec3(0.55f, 0.34f, 0.30f);
    private static final Vec3 COLOR_SUELO = new Vec3(0.42f, 0.42f, 0.45f);
    private static final Vec3 COLOR_TECHO = new Vec3(0.22f, 0.22f, 0.26f);
    private static final Aabb CUBO = Aabb.fromCenter(Vec3.ZERO, new Vec3(0.5f, 0.5f, 0.5f));

    /** Celdas donde aparecen los brutos (columna, fila). */
    private static final int[][] CELDAS_BRUTOS = {
            {3, 9}, {8, 4}, {11, 5}
    };

    /** Celdas donde aparecen los tiradores (columna, fila). */
    private static final int[][] CELDAS_TIRADORES = {
            {12, 10}, {2, 13}
    };

    private final List<Vec3> aparicionesBrutos = new ArrayList<>();
    private final List<Vec3> aparicionesTiradores = new ArrayList<>();

    /**
     * Construye el nivel en el mundo y devuelve la posicion de aparicion.
     *
     * @param world mundo donde se crean las entidades
     * @return centro del cuerpo del jugador al aparecer
     */
    public Vec3 construir(World world) {
        int columnas = MAPA[0].length();
        int filas = MAPA.length;
        float mediaX = columnas / 2f;
        float mediaZ = filas / 2f;

        bloque(world, new Vec3(0f, -0.5f, 0f), new Vec3(columnas, 1f, filas), COLOR_SUELO);
        bloque(world, new Vec3(0f, ALTO_PARED + 0.5f, 0f),
                new Vec3(columnas, 1f, filas), COLOR_TECHO);

        Vec3 aparicion = new Vec3(0f, 0.9f, 0f);

        for (int fila = 0; fila < filas; fila++) {
            String linea = MAPA[fila];
            for (int columna = 0; columna < columnas; columna++) {
                char celda = linea.charAt(columna);
                float x = columna + 0.5f - mediaX;
                float z = fila + 0.5f - mediaZ;

                if (celda == '#') {
                    bloque(world, new Vec3(x, ALTO_PARED / 2f, z),
                            new Vec3(1f, ALTO_PARED, 1f), COLOR_PARED);
                } else if (celda == 'P') {
                    aparicion = new Vec3(x, 0.9f, z);
                }
            }
        }

        aparicionesBrutos.clear();
        for (int i = 0; i < CELDAS_BRUTOS.length; i++) {
            aparicionesBrutos.add(celda(CELDAS_BRUTOS[i], mediaX, mediaZ));
        }

        aparicionesTiradores.clear();
        for (int i = 0; i < CELDAS_TIRADORES.length; i++) {
            aparicionesTiradores.add(celda(CELDAS_TIRADORES[i], mediaX, mediaZ));
        }

        return aparicion;
    }

    private static Vec3 celda(int[] posicion, float mediaX, float mediaZ) {
        return new Vec3(posicion[0] + 0.5f - mediaX, 0f, posicion[1] + 0.5f - mediaZ);
    }

    /**
     * @return posiciones en el suelo donde aparecen los brutos
     */
    public List<Vec3> aparicionesBrutos() {
        return List.copyOf(aparicionesBrutos);
    }

    /**
     * @return posiciones en el suelo donde aparecen los tiradores
     */
    public List<Vec3> aparicionesTiradores() {
        return List.copyOf(aparicionesTiradores);
    }

    private static void bloque(World world, Vec3 posicion, Vec3 escala, Vec3 color) {
        Entity entidad = world.create();
        world.add(entidad, new MatrixTransform(
                Mat4.translation(posicion).multiply(Mat4.scale(escala))));
        world.add(entidad, new MeshRenderer(color));
        world.add(entidad, new BoxCollider(CUBO, CAPA_MUNDO));
    }
}

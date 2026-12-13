package doom.model;

import mandarina.math.Vec3;
import mandarina.render.MeshData;

import java.util.ArrayList;
import java.util.List;

/**
 * Mallas propias de la arena.
 *
 * <p>La rampa se dibuja como una cuña suave; la colisión usa un prisma
 * inclinado paralelo a su cara superior, así que el jugador y los enemigos
 * suben de forma continua, sin escalones ni saltos.</p>
 */
final class ArenaMesh {

    private static final float DIAGONAL = (float) (1.0 / Math.sqrt(2.0));

    private ArenaMesh() {
    }

    /**
     * Cuña unitaria: base en {@code y = 0}, subida hacia {@code +Z}, ancho 1.
     *
     * @return malla de la rampa
     */
    static MeshData ramp() {
        List<Float> vertices = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        Vec3 a = new Vec3(-0.5f, 0f, 0f);
        Vec3 b = new Vec3(0.5f, 0f, 0f);
        Vec3 c = new Vec3(0.5f, 1f, 1f);
        Vec3 d = new Vec3(-0.5f, 1f, 1f);
        Vec3 e = new Vec3(0.5f, 0f, 1f);
        Vec3 f = new Vec3(-0.5f, 0f, 1f);

        quad(vertices, indices, a, b, c, d, new Vec3(0f, DIAGONAL, -DIAGONAL));
        quad(vertices, indices, a, f, e, b, new Vec3(0f, -1f, 0f));
        quad(vertices, indices, f, e, c, d, new Vec3(0f, 0f, 1f));
        triangle(vertices, indices, a, d, f, new Vec3(-1f, 0f, 0f));
        triangle(vertices, indices, b, e, c, new Vec3(1f, 0f, 0f));

        float[] data = new float[vertices.size()];
        for (int i = 0; i < data.length; i++) {
            data[i] = vertices.get(i);
        }
        int[] triangles = new int[indices.size()];
        for (int i = 0; i < triangles.length; i++) {
            triangles[i] = indices.get(i);
        }
        return new MeshData(data, triangles, true);
    }

    private static void quad(List<Float> vertices, List<Integer> indices,
                             Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal) {
        int base = vertices.size() / MeshData.VERTEX_FLOATS;
        vertex(vertices, a, normal, 0f, 0f);
        vertex(vertices, b, normal, 1f, 0f);
        vertex(vertices, c, normal, 1f, 1f);
        vertex(vertices, d, normal, 0f, 1f);
        indices.add(base);
        indices.add(base + 1);
        indices.add(base + 2);
        indices.add(base);
        indices.add(base + 2);
        indices.add(base + 3);
    }

    private static void triangle(List<Float> vertices, List<Integer> indices,
                                 Vec3 a, Vec3 b, Vec3 c, Vec3 normal) {
        int base = vertices.size() / MeshData.VERTEX_FLOATS;
        vertex(vertices, a, normal, 0f, 0f);
        vertex(vertices, b, normal, 1f, 0f);
        vertex(vertices, c, normal, 0f, 1f);
        indices.add(base);
        indices.add(base + 1);
        indices.add(base + 2);
    }

    private static void vertex(List<Float> out, Vec3 position, Vec3 normal, float u, float v) {
        out.add(position.x());
        out.add(position.y());
        out.add(position.z());
        out.add(normal.x());
        out.add(normal.y());
        out.add(normal.z());
        out.add(u);
        out.add(v);
    }
}

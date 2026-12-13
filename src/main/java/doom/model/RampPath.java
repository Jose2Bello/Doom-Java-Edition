package doom.model;

import mandarina.math.Vec3;

import java.util.Objects;

/**
 * Ruta de una rampa entre el patio bajo y la pasarela alta.
 *
 * @param bottom punto del suelo en el extremo bajo
 * @param top    punto del suelo en el extremo alto
 * @param width  anchura útil de la rampa
 */
public record RampPath(Vec3 bottom, Vec3 top, float width) {

    public RampPath {
        Objects.requireNonNull(bottom, "bottom");
        Objects.requireNonNull(top, "top");
        float dx = top.x() - bottom.x();
        float dz = top.z() - bottom.z();
        if (top.y() <= bottom.y() || dx * dx + dz * dz < 1e-6f) {
            throw new IllegalArgumentException("La rampa debe subir en horizontal");
        }
        if (!(width > 0f) || !Float.isFinite(width)) {
            throw new IllegalArgumentException("La anchura de la rampa debe ser positiva");
        }
    }

    /** @return dirección horizontal normalizada que sube por la rampa */
    public Vec3 direction() {
        float dx = top.x() - bottom.x();
        float dz = top.z() - bottom.z();
        float length = (float) Math.sqrt(dx * dx + dz * dz);
        if (length < 1e-4f) {
            return new Vec3(0f, 0f, 1f);
        }
        return new Vec3(dx / length, 0f, dz / length);
    }

    /** @return longitud horizontal de la rampa */
    public float runLength() {
        float dx = top.x() - bottom.x();
        float dz = top.z() - bottom.z();
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    /**
     * Distancia recorrida por la rampa desde el extremo bajo.
     *
     * @param point punto del mundo
     * @return metros en horizontal; puede ser negativo antes de la rampa
     */
    public float along(Vec3 point) {
        Vec3 direction = direction();
        float dx = point.x() - bottom.x();
        float dz = point.z() - bottom.z();
        return dx * direction.x() + dz * direction.z();
    }

    /**
     * Altura de la superficie inclinada en la vertical de un punto.
     *
     * @param point punto del mundo
     * @return altura del suelo de la rampa, recortada a sus extremos
     */
    public float surfaceHeight(Vec3 point) {
        float along = Math.max(0f, Math.min(runLength(), along(point)));
        return bottom.y() + (top.y() - bottom.y()) * (along / runLength());
    }

    /**
     * ¿La proyección horizontal de un punto cae dentro de la rampa?
     *
     * <p>El margen permite considerar al cuerpo «sobre» la rampa aunque su
     * centro quede un poco fuera del borde.</p>
     *
     * @param point  punto del mundo
     * @param margin tolerancia en metros
     * @return {@code true} si está sobre la huella de la rampa
     */
    public boolean contains(Vec3 point, float margin) {
        Vec3 direction = direction();
        Vec3 side = new Vec3(-direction.z(), 0f, direction.x());
        float dx = point.x() - bottom.x();
        float dz = point.z() - bottom.z();
        float along = dx * direction.x() + dz * direction.z();
        float lateral = Math.abs(dx * side.x() + dz * side.z());
        return along >= -margin
                && along <= runLength() + margin
                && lateral <= width * 0.5f + margin;
    }
}

package doom.model;

import mandarina.math.Vec3;

import java.util.Objects;

/**
 * Portón del nivel y punto donde aparecen los enemigos.
 *
 * @param name   identificador legible para los registros
 * @param spawn  punto del suelo delante del portón
 * @param portal centro visual del portal
 * @param color  color de la luz de aviso
 */
public record SpawnGate(String name, Vec3 spawn, Vec3 portal, Vec3 color) {

    public SpawnGate {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(spawn, "spawn");
        Objects.requireNonNull(portal, "portal");
        Objects.requireNonNull(color, "color");
        if (name.isBlank()) {
            throw new IllegalArgumentException("El portón necesita un nombre");
        }
    }
}

# Doom Java Edition

Juego arcade en primera persona para Java 21. El objetivo es sobrevivir a
oleadas de enemigos, conseguir la mayor puntuación posible y dejar tus
iniciales en la tabla de récords.

El juego está construido sobre **Mandarina**, un motor 3D propio con bucle de
módulos, ECS, colisión y UI. El repositorio es autocontenido: incluye los
artefactos del motor en `maven/`, así que se puede compilar sin tener el motor
en una carpeta aparte.

## Requisitos

- **JDK 21**.
- No hace falta instalar Gradle: se incluye el wrapper.
- Linux o Windows con OpenGL 3.3.

## Compilar y ejecutar

En Linux/macOS:

```bash
./gradlew build
./gradlew run
```

En Windows:

```bat
gradlew.bat build
gradlew.bat run
```

También se puede generar una distribución:

```bash
./gradlew distZip
```

El ZIP queda en `build/distributions/` y arranca con el script `bin/doom-java-edition`.

## Cómo jugar

| Acción | Tecla |
|---|---|
| Mover | `WASD` o flechas |
| Mirar | Ratón |
| Disparar | Clic izquierdo o `Ctrl` |
| Recargar | `R` |
| Saltar | `Espacio` |
| Pausa | `Esc` |
| Navegar menús | Ratón o `Tab` |
| Confirmar | `Enter` |
| Cambiar iniciales | Flechas en la pantalla de game over |
| Salir desde el menú | `Q` o el botón `SALIR` |

El cursor se captura durante la partida y se libera en los menús.

## Reglas y puntuación

- El jugador empieza con **100 de vida**.
- Cada enemigo eliminado suma puntos:
  - bruto: **100 puntos**;
  - tirador: **150 puntos**.
- Al superar una oleada se suma un bonus de **50 × número de oleada**.
- Las oleadas son crecientes:
  - la primera es solo de brutos;
  - desde la segunda aparecen tiradores;
  - el número de enemigos aumenta hasta un máximo de 14 por oleada.
- Si la vida llega a cero, termina la partida.
- En game over se eligen tres iniciales y se guarda la puntuación.

## Menús

- **Menú principal:** jugar, puntuaciones, controles y salir.
- **Pausa:** continuar, reiniciar o volver al menú.
- **Game over:** puntuación final, iniciales y opciones de guardar, reintentar o
  volver al menú.
- **Puntuaciones:** top 10 con iniciales, puntos, oleada y fecha.

## Tabla de puntuaciones

La tabla se guarda en un archivo **binario**:

```text
~/.doom-java-edition/scores.dat
```

Formato:

```text
magic   "DOOM" (int)
version int
count   int
por entrada:
  iniciales  UTF (3 letras)
  puntuación int
  oleada     int
  timestamp  long
```

Detalles:

- Se conservan las **10 mejores** puntuaciones.
- La escritura usa un archivo temporal y un movimiento atómico cuando el sistema
  lo permite.
- Si el archivo está corrupto, se renombra a `scores.dat.bak` y se empieza con
  una tabla vacía.
- La ruta se puede cambiar con la propiedad `doom.scores`.

## Estructura del proyecto

```text
src/main/java/doom/
  Main.java              cableado de la aplicación
  app/                   estado, sesión y máquina de estados
  model/                 jugador, enemigos, nivel, armas y proyectiles
  systems/               movimiento, combate, IA y oleadas
  view/                  HUD, menús, layout y texturas procedurales
  score/                 tabla de puntuaciones binaria
  input/                 acciones del juego
```

La organización sigue una separación por capas tipo MVC:

- **model**: datos y reglas de estado.
- **systems**: lógica de simulación y combate.
- **view**: HUD, menús y presentación.
- **score**: persistencia.
- **app**: estados y coordinación.

## Motor

Mandarina aporta:

- bucle con módulos, prioridades y pausa;
- ECS con componentes y sistemas;
- render 3D, sprites y UI inmediata con layout;
- colisión AABB/OBB, raycast y movimiento;
- entrada por acciones.

El juego no depende de assets externos: las texturas de enemigos y proyectiles
se generan por código.

## Tests

```bash
./gradlew test
```

La suite cubre:

- tabla de puntuaciones binaria, orden, límite y archivos corruptos;
- estado de partida, iniciales y temporizadores;
- daño, invulnerabilidad y muerte del jugador;
- vida, muerte y cooldown de enemigos;
- composición de oleadas;
- construcción de todas las pantallas de layout;
- prueba de humo del motor: iniciar, pausar, morir y reiniciar sin ventana.

## Depuración

Se puede arrancar una partida automática y limitar los frames para probar el
render sin interactuar con el menú:

```bash
JAVA_TOOL_OPTIONS='-Ddoom.autostart=true -Ddoom.frames=300' ./gradlew run
```

## Limitaciones conocidas

- Sin audio.
- Sin pickups, combo ni segunda arma.
- IA sencilla de persecución y disparo.
- Gráficos procedurales, sin modelos ni animaciones externas.
- Una sola arena.

## Créditos

Proyecto desarrollado para la asignatura de Programación Orientada a Objetos.
Motor: **Mandarina**.

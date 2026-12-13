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

## Presentación arcade

- La ventana arranca en **1024x768** y se puede redimensionar. El área de juego
  se mantiene siempre en **4:3** y se centra: si la ventana es más ancha
  aparecen bandas negras a los lados, y si es más alta también arriba y abajo.
- El **HUD** imita la barra de estado del Doom clásico: munición, vida, puntos y
  oleada, con biseles metálicos y números rojos grandes. No incluye la cara del
  marine.
- La escopeta, los menús y el HUD escalan con el tamaño del área 4:3.
- El acabado incluye **scanlines**, **viñeta** y un **bisel arcade** dibujados
  como capas de UI. No es un shader CRT real: no hay curvatura de pantalla ni
  aberración cromática.

## Reglas y puntuación

- El jugador empieza con **100 de vida**.
- La escopeta tiene un cargador de **6 cartuchos**, una reserva inicial de
  **30 balas** y tarda **1,6 s** en recargar con `R`.
- Al vaciar el cargador se recarga automáticamente si queda reserva. La reserva
  también se puede aumentar recogiendo cajas de munición.
- Al morir, algunos enemigos sueltan un **botiquín** (recupera vida) o una
  **caja de munición** (añade balas a la reserva).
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
  audio/                 efectos de sonido sintetizados
  model/                 jugador, enemigos, nivel, armas, recogibles y proyectiles
  systems/               movimiento, combate, IA, recogida y oleadas
  view/                  HUD, menús, layout, texturas y vista del arma
  score/                 tabla de puntuaciones binaria
  input/                 acciones del juego
```

## Arquitectura

El juego se organiza en capas con responsabilidades separadas:

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Modelo | `model/` | Datos y reglas de estado: jugador, enemigos, arma, nivel, oleadas y recogibles. |
| Simulación | `systems/` | Sistemas ECS que actualizan el mundo: movimiento, combate, IA, proyectiles, recogida y oleadas. |
| Vista | `view/` | HUD, menús, layout, texturas y presentación del arma. |
| Control | `app/` e `input/` | Máquina de estados de la partida y acciones del jugador. |
| Persistencia | `score/` | Tabla de puntuaciones en archivo binario. |
| Audio | `audio/` | Efectos de sonido sintetizados. |

La separación de responsabilidades equivale a la de MVC: el modelo concentra
estado y reglas, la vista presenta y el control coordina la partida. La
simulación se organiza en sistemas ECS: cada mecánica vive en su propio sistema
y las entidades se componen con componentes.

Flujo de un frame:

```text
Input → Game (estado) → Systems (simulación) → World (ECS) → View (HUD/render)
                                             └→ Score (persistencia)
```

### Patrones de diseño

| Patrón | Dónde | Función |
|---|---|---|
| Repository | `ScoreRepository` / `BinaryScoreRepository` | Contrato de persistencia y su implementación binaria. |
| Cache | `HighScoreTable` | Mantiene la tabla en memoria y la recarga al guardar. |
| Factory | `EnemyFactory`, `PickupFactory`, `Enemy.brute/shooter`, `WavePlan.forWave` | Construyen entidades y valores configurados. |
| Value Object | `ScoreEntry`, `WavePlan`, `Pickup` | Datos inmutables con validación. |
| State | `GameState` + `Game` | Estados de menú, partida, pausa y game over. |
| Facade | `Game` / `GameSession` | Coordinan la partida y exponen el estado compartido. |
| Strategy | `SoundPlayer` / `Audio` / `SilentSoundPlayer` | Reproducción de audio intercambiable. |
| Composition Root | `Main` | Cablea servicios y módulos. |
| Inyección de dependencias | `EngineServices` | Registro y resolución de servicios del motor. |

## Motor

Mandarina aporta:

- bucle con módulos, prioridades y pausa;
- ECS con componentes y sistemas;
- render 3D, sprites y UI inmediata con layout;
- colisión AABB/OBB, raycast y movimiento;
- entrada por acciones.

El juego usa una compilación parcheada de **render 0.1.2** que permite
desactivar el overlay de métricas del motor en tiempo de ejecución. Es el único
cambio respecto a Mandarina 0.1.1 y está versionado en `maven/`. Si el
`settings.gradle` detecta el repositorio `../mandarina`, ese checkout debe
incluir también el cambio de render 0.1.2.

El juego incluye todos sus assets: las texturas de enemigos, proyectiles,
recogibles y la viñeta CRT se generan por código, y la escopeta usa una hoja de
sprites incluida en `src/main/resources/weapons/shotgun/`.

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
- arma: cargador, recarga, reserva, reinicio y animación de disparo;
- construcción de todas las pantallas de layout y centrado del HUD en ventanas
  16:9 con bandas laterales;
- viewport 4:3 y textura procedural de viñeta;
- prueba de humo del motor: iniciar, pausar, morir y reiniciar sin ventana.

## Depuración

Se puede arrancar una partida automática y limitar los frames para probar el
render sin interactuar con el menú:

```bash
JAVA_TOOL_OPTIONS='-Ddoom.autostart=true -Ddoom.frames=300' ./gradlew run
```

## Limitaciones conocidas

- Sin combo de puntuación.
- Sin segunda arma: solo hay escopeta.
- IA sencilla de persecución y disparo.
- Una sola arena.
- Sin modelos 3D: enemigos y escenario usan texturas procedurales y el arma,
  una hoja de sprites.
- El efecto CRT es una capa de UI (scanlines y viñeta), sin curvatura ni
  aberración cromática.

## Créditos

Proyecto desarrollado para la asignatura de Programación Orientada a Objetos.
Motor: **Mandarina**.

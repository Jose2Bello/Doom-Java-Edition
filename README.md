# Doom Java Edition

Juego arcade en primera persona para Java 17. El objetivo es sobrevivir a
oleadas de enemigos, conseguir la mayor puntuación posible y dejar tus
iniciales en la tabla de récords.

El juego está construido sobre **Mandarina**, un motor 3D propio con bucle de
módulos, ECS, colisión y UI. Los artefactos del motor están incluidos en
`maven/`.

## Requisitos

- **JDK 17**.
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

## Empaquetar con Java incluido (jpackage)

Se puede generar una aplicación autocontenida: el jugador no necesita instalar
Java. Usa `jpackage`, incluido en el JDK 17.

```bash
./gradlew jpackageImage   # carpeta build/jpackage/Doom Java Edition
./gradlew jpackageZip     # ZIP listo para repartir en build/distributions/
```

La carpeta contiene un lanzador nativo (`Doom Java Edition.exe` en Windows o
`Doom Java Edition` en Linux/macOS) y su propio runtime de Java. En Windows basta
con descomprimir el ZIP y ejecutar el `.exe`.

> **Importante:** `jpackage` solo genera ejecutables para el sistema donde se
> ejecuta. Para obtener un `.exe` de Windows hay que lanzar la tarea en Windows
> (o usar el workflow de GitHub Actions incluido). Desde Linux se puede generar
> el paquete de Linux, pero no un `.exe`.

En Windows, la imagen `app-image` no necesita herramientas extra. Si se quiere
un instalador `--type exe` o `msi`, hace falta instalar
[WiX Toolset](https://wixtoolset.org/) y añadir la opción correspondiente.

### Generar el `.exe` sin tener Windows

El repositorio incluye `.github/workflows/windows-portable.yml`. Desde GitHub:

1. Sube los cambios a `main`.
2. Ve a **Actions → Windows portable build → Run workflow**.
3. Descarga el artefacto `DoomJavaEdition-windows` y repártelo.

También se ejecuta automáticamente al publicar un tag `v*`.

### Alternativa rápida sin empaquetar

La distribución normal (`distZip`) ya incluye los nativos de Linux y Windows.
Quien la pruebe solo necesita un **JDK 17** instalado y ejecutar
`bin\doom-java-edition.bat` en Windows.

## Cómo jugar

| Acción | Tecla |
|---|---|
| Mover | `WASD` o flechas |
| Mirar | Ratón |
| Disparar | Clic izquierdo o `Ctrl` |
| Culatazo (sin balas) | Clic izquierdo o `Ctrl` |
| Recargar | `R` |
| Saltar | `Espacio` |
| Pausa | `Esc` |
| Navegar menús | Ratón o `Tab` |
| Confirmar | `Enter` |
| Cambiar iniciales | Flechas en la pantalla de game over |
| Salir desde el menú | `Q` o el botón `SALIR` |

El cursor se captura durante la partida y se libera en los menús.

## La Fundición

La arena es una fundición industrial abandonada de **40 × 40**. El jugador
aparece en un **crisol central hundido** de 24 × 24, rodeado por una pasarela de
mantenimiento elevada a la que se sube por cuatro rampas. Los enemigos salen de
**ocho portones** repartidos por el perímetro y cada zona tiene su propia
silueta y cobertura:

- **La Caldera** (noroeste): horno, chimenea y tuberías.
- **El Taller** (noreste): contenedores, bancos de trabajo y suministros.
- **La Sala de Control** (sureste): garita con consolas y pantallas.
- **El Sumidero** (suroeste): rejilla, tuberías rotas y chatarra.
- **La Pasarela** (anillo superior): tuberías, cajas de conexiones y portones.

Los portones tienen luces de colores para orientarse y las oleadas activan solo
unos cuantos a la vez, de modo que los enemigos no aparecen todos por el mismo
sitio.

## Presentación arcade

- La ventana arranca en **1024x768** y se puede redimensionar. El área de juego
  se mantiene siempre en **4:3** y se centra: si la ventana es más ancha
  aparecen bandas negras a los lados, y si es más alta también arriba y abajo.
- El **HUD** imita la barra de estado del Doom clásico: munición, vida, puntos y
  oleada, con biseles metálicos y números rojos grandes.
- La escopeta, los menús y el HUD escalan con el tamaño del área 4:3.
- El acabado incluye **scanlines**, **viñeta** y un **bisel arcade** dibujados
  como capas de UI.

## Reglas y puntuación

- El jugador empieza con **100 de vida**.
- La escopeta tiene un cargador de **8 cartuchos**, una reserva inicial de
  **40 balas** y tarda **1,4 s** en recargar con `R`.
- La reserva máxima es de **64 balas**. Al vaciar el cargador se recarga
  automáticamente si queda reserva.
- Las cajas de munición añaden **30 balas** y rellenan primero el cargador.
- Al morir, algunos enemigos sueltan un **botiquín** (recupera 25 de vida) o una
  **caja de munición**. La probabilidad base es del **40%**.
- Si la munición total baja a **8 balas o menos**, el siguiente recogible
  prioriza munición. Si la vida baja de **35**, prioriza vida.
- Tras **4 bajas seguidas sin munición**, la siguiente caja está garantizada.
- Cuando no queda ninguna bala, el clic ejecuta un **culatazo**: 30 de daño,
  2,4 m de alcance y 0,9 s de recuperación. El HUD avisa con `CLIC: CULATAZO`.
- Cada enemigo eliminado suma puntos:
  - bruto (Evil Larry): **100 puntos**;
  - tirador (Chipi): **150 puntos**;
  - explosivo (gato explosivo): **200 puntos** si se mata antes de que detone.
- Al superar una oleada se suma un bonus de **50 × número de oleada**.
- Las oleadas son crecientes:
  - la primera es solo de brutos;
  - desde la segunda aparecen tiradores;
  - desde la tercera aparecen explosivos que persiguen y detonan al acercarse;
  - el número de enemigos aumenta hasta un máximo de **18** por oleada.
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
  audio/                 efectos, música y clips WAV
  model/                 jugador, enemigos, nivel, armas, recogibles y proyectiles
  systems/               movimiento, combate, IA, recogida y oleadas
  view/                  HUD, menús, layout, texturas y vista del arma
  score/                 tabla de puntuaciones binaria
  input/                 acciones del juego
```

Los GIF/WebP de origen de los enemigos están en `docs/assets/original/`.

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
| Factory | `EnemyFactory`, `PickupFactory`, `Enemy.brute/shooter/exploder`, `WavePlan.forWave` | Construyen entidades y valores configurados. |
| Value Object | `ScoreEntry`, `WavePlan`, `Pickup`, `SpawnGate`, `RampPath` | Datos inmutables con validación. |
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

El juego usa **render 0.1.2** de Mandarina, incluido en `maven/`. Los
artefactos de `maven/` están recompilados con `--release 17` para que el juego
se pueda compilar y ejecutar con JDK 17. El juego desactiva el overlay de
métricas del motor y dibuja su propio HUD.

El build compuesto con el código fuente de Mandarina (`../mandarina`) está
desactivado por defecto para no arrastrar su bytecode de Java 21. Se puede
activar con `-PmandarinaComposite` (requiere JDK 21):

```bash
./gradlew -PmandarinaComposite run
```

Los enemigos y el arma usan hojas de sprites incluidas en
`src/main/resources/enemies/` y `src/main/resources/weapons/shotgun/`. Los
proyectiles, recogibles y la viñeta CRT se generan por código.

Las hojas de enemigos son PNG RGBA normalizados a fotogramas de **192 × 192**,
con transparencia y fondo recortado. `enemies/metadata.json` documenta la
cuadrícula, los FPS y el tamaño visual de cada enemigo.

Los sonidos de los enemigos y la música están en `src/main/resources/audio/`
como WAV PCM mono a 22050 Hz. La música de fondo suena en bucle durante toda la
aplicación. Chipi reproduce su tema en bucle mientras sigue vivo; Evil Larry
maúlla periódicamente mientras está presente; el gato explosivo sisea al
encender la mecha y usa su clip al detonar. La procedencia de cada audio está
documentada en `src/main/resources/audio/README.md`.

## Tests

```bash
./gradlew test
```

La suite cubre:

- tabla de puntuaciones binaria, orden, límite y archivos corruptos;
- estado de partida, iniciales y temporizadores;
- daño, invulnerabilidad y muerte del jugador;
- vida, muerte, cooldown y gravedad de enemigos;
- explosión del gato, daño en área y mecha;
- carga de WAV, música de fondo y bucle ambiental de Chipi;
- composición de oleadas;
- arma: cargador, recarga, reserva máxima, relleno de cargador y culatazo;
- reparto de recogibles, pity anti-sequía y altura de las cajas en el anillo;
- geometría de La Fundición: portones, rampas y cotas de aparición;
- colisión de las rampas: el jugador sube a la pasarela y los enemigos quedan
  apoyados en los portones;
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

En Linux, la plataforma de ventana se puede fijar con `-Ddoom.platform=x11`,
`-Ddoom.platform=wayland` o `-Ddoom.platform=native`; sin esa propiedad se usa
la plataforma disponible.

## Alcance actual

- Una arena, **La Fundición**, con dos alturas, cuatro rampas y ocho portones.
- Una escopeta y un culatazo de emergencia.
- Enemigos con IA de persecución, caída, uso de rampas y disparo en 3D.
- Puntuación por bajas y bonus de oleada.
- Enemigos con hojas de sprites y escenario construido por geometría y colores;
  el arma usa una hoja de sprites.

## Créditos

Proyecto desarrollado para la asignatura de Programación Orientada a Objetos.

**Integrantes:** José Bello y Cebrián Iriarte.

Motor: **Mandarina**.

Efectos de sonido de los enemigos: clips de YouTube enlazados en
`src/main/resources/audio/README.md`.

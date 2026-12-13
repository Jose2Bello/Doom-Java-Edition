# Sonidos de enemigos

Todos los WAV están normalizados a **PCM 16 bits, mono, 22050 Hz** para que Java
Sound los pueda abrir con `Clip` sin conversiones en tiempo de ejecución.

| Archivo | Origen | Uso en el juego |
|---|---|---|
| `chipi.wav` | [Vídeo](https://www.youtube.com/watch?v=a-utnfedCDE), segundos 0:44–0:59 | Bucle mientras hay algún Chipi vivo |
| `larry.wav` | [Short](https://www.youtube.com/shorts/fsngnp4iBw8), primer maullido (0,5–3,8 s) | Ataque cuerpo a cuerpo de Evil Larry |
| `exploding-cat.wav` | [Short](https://www.youtube.com/shorts/i9te4d23iik), recortado a 2,45 s | Detonación del gato explosivo |
| `music.wav` | [Vídeo](https://www.youtube.com/watch?v=M1TUs652xDo), pista completa | Música de fondo en bucle |

El siseo de la mecha (`Sound.HISS`) se sintetiza en `doom.audio.Audio`.

package doom.audio;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.ByteArrayInputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sonidos del juego sintetizados en memoria.
 *
 * <p>No hay archivos WAV ni dependencias: cada efecto se genera como PCM de
 * 16 bits mono y se reproduce con {@link Clip}. Si la maquina no tiene salida de
 * audio, el sistema se desactiva en silencio.</p>
 */
public final class Audio {

    /** Efectos disponibles. */
    public enum Sound {
        SHOOT,
        BLAST,
        HIT,
        DEATH,
        HURT,
        RELOAD,
        WAVE,
        PICKUP
    }

    private static final int RATE = 22050;
    private static final int MAX_CLIPS = 8;

    private final Map<Sound, byte[]> cache = new EnumMap<>(Sound.class);
    private final AtomicInteger activos = new AtomicInteger();

    private volatile boolean enabled = true;

    /**
     * Reproduce un efecto sin bloquear.
     *
     * @param sound efecto a reproducir
     */
    public void play(Sound sound) {
        if (!enabled || sound == null) {
            return;
        }
        if (activos.get() >= MAX_CLIPS) {
            return;
        }
        try {
            byte[] wav = cache.computeIfAbsent(sound, this::synthesize);
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(new ByteArrayInputStream(wav)));
            activos.incrementAndGet();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    activos.decrementAndGet();
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            enabled = false;
        }
    }

    /** @return {@code true} si hay salida de audio disponible */
    public boolean enabled() {
        return enabled;
    }

    private byte[] synthesize(Sound sound) {
        float desde;
        float hasta;
        float duracion;
        float ruido;

        switch (sound) {
            case SHOOT -> {
                desde = 900f;
                hasta = 180f;
                duracion = 0.09f;
                ruido = 0.25f;
            }
            case BLAST -> {
                desde = 220f;
                hasta = 55f;
                duracion = 0.28f;
                ruido = 0.75f;
            }
            case HIT -> {
                desde = 240f;
                hasta = 120f;
                duracion = 0.08f;
                ruido = 0.6f;
            }
            case DEATH -> {
                desde = 180f;
                hasta = 60f;
                duracion = 0.35f;
                ruido = 0.7f;
            }
            case HURT -> {
                desde = 320f;
                hasta = 140f;
                duracion = 0.18f;
                ruido = 0.2f;
            }
            case RELOAD -> {
                desde = 700f;
                hasta = 480f;
                duracion = 0.07f;
                ruido = 0.1f;
            }
            case WAVE -> {
                desde = 440f;
                hasta = 760f;
                duracion = 0.3f;
                ruido = 0f;
            }
            case PICKUP -> {
                desde = 660f;
                hasta = 1100f;
                duracion = 0.14f;
                ruido = 0f;
            }
            default -> {
                desde = 440f;
                hasta = 440f;
                duracion = 0.1f;
                ruido = 0f;
            }
        }

        int muestras = Math.max(1, (int) (RATE * duracion));
        byte[] pcm = new byte[muestras * 2];
        java.util.Random azar = new java.util.Random(1234);

        for (int i = 0; i < muestras; i++) {
            float t = i / (float) RATE;
            float progreso = i / (float) muestras;
            float frecuencia = desde + (hasta - desde) * progreso;
            float tono = (float) Math.sin(2 * Math.PI * frecuencia * t);
            float senal = tono * (1f - progreso);
            senal += (azar.nextFloat() * 2f - 1f) * ruido * (1f - progreso) * 0.5f;
            senal = Math.max(-1f, Math.min(1f, senal)) * 0.6f;

            short valor = (short) (senal * Short.MAX_VALUE);
            pcm[i * 2] = (byte) (valor & 0xFF);
            pcm[i * 2 + 1] = (byte) ((valor >> 8) & 0xFF);
        }

        return wav(pcm);
    }

    private static byte[] wav(byte[] pcm) {
        int tamanoDatos = pcm.length;
        byte[] wav = new byte[44 + tamanoDatos];

        escribirTexto(wav, 0, "RIFF");
        escribirEntero(wav, 4, 36 + tamanoDatos);
        escribirTexto(wav, 8, "WAVE");
        escribirTexto(wav, 12, "fmt ");
        escribirEntero(wav, 16, 16);
        escribirCorto(wav, 20, 1);
        escribirCorto(wav, 22, 1);
        escribirEntero(wav, 24, RATE);
        escribirEntero(wav, 28, RATE * 2);
        escribirCorto(wav, 32, 2);
        escribirCorto(wav, 34, 16);
        escribirTexto(wav, 36, "data");
        escribirEntero(wav, 40, tamanoDatos);
        System.arraycopy(pcm, 0, wav, 44, tamanoDatos);

        return wav;
    }

    private static void escribirTexto(byte[] destino, int posicion, String texto) {
        for (int i = 0; i < texto.length(); i++) {
            destino[posicion + i] = (byte) texto.charAt(i);
        }
    }

    private static void escribirEntero(byte[] destino, int posicion, int valor) {
        destino[posicion] = (byte) (valor & 0xFF);
        destino[posicion + 1] = (byte) ((valor >> 8) & 0xFF);
        destino[posicion + 2] = (byte) ((valor >> 16) & 0xFF);
        destino[posicion + 3] = (byte) ((valor >> 24) & 0xFF);
    }

    private static void escribirCorto(byte[] destino, int posicion, int valor) {
        destino[posicion] = (byte) (valor & 0xFF);
        destino[posicion + 1] = (byte) ((valor >> 8) & 0xFF);
    }
}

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
 * 16 bits mono y se reproduce con {@link Clip}. Si la máquina no tiene salida de
 * audio, el sistema se desactiva en silencio.</p>
 */
public final class Audio implements SoundPlayer {

    private static final int RATE = 22050;
    private static final int MAX_CLIPS = 8;

    private final Map<Sound, byte[]> cache = new EnumMap<>(Sound.class);
    private final AtomicInteger activeClips = new AtomicInteger();

    private volatile boolean enabled = true;

    /**
     * Reproduce un efecto sin bloquear.
     *
     * @param sound efecto a reproducir
     */
    @Override
    public void play(Sound sound) {
        if (!enabled || sound == null) {
            return;
        }
        if (activeClips.get() >= MAX_CLIPS) {
            return;
        }
        try {
            byte[] wav = cache.computeIfAbsent(sound, this::synthesize);
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(new ByteArrayInputStream(wav)));
            activeClips.incrementAndGet();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    activeClips.decrementAndGet();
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
        float from;
        float to;
        float duration;
        float noise;

        switch (sound) {
            case SHOOT -> {
                from = 900f;
                to = 180f;
                duration = 0.09f;
                noise = 0.25f;
            }
            case BLAST -> {
                from = 220f;
                to = 55f;
                duration = 0.28f;
                noise = 0.75f;
            }
            case HIT -> {
                from = 240f;
                to = 120f;
                duration = 0.08f;
                noise = 0.6f;
            }
            case DEATH -> {
                from = 180f;
                to = 60f;
                duration = 0.35f;
                noise = 0.7f;
            }
            case HURT -> {
                from = 320f;
                to = 140f;
                duration = 0.18f;
                noise = 0.2f;
            }
            case RELOAD -> {
                from = 700f;
                to = 480f;
                duration = 0.07f;
                noise = 0.1f;
            }
            case WAVE -> {
                from = 440f;
                to = 760f;
                duration = 0.3f;
                noise = 0f;
            }
            case PICKUP -> {
                from = 660f;
                to = 1100f;
                duration = 0.14f;
                noise = 0f;
            }
            default -> {
                from = 440f;
                to = 440f;
                duration = 0.1f;
                noise = 0f;
            }
        }

        int samples = Math.max(1, (int) (RATE * duration));
        byte[] pcm = new byte[samples * 2];
        java.util.Random random = new java.util.Random(1234);

        for (int i = 0; i < samples; i++) {
            float t = i / (float) RATE;
            float progress = i / (float) samples;
            float frequency = from + (to - from) * progress;
            float tone = (float) Math.sin(2 * Math.PI * frequency * t);
            float signal = tone * (1f - progress);
            signal += (random.nextFloat() * 2f - 1f) * noise * (1f - progress) * 0.5f;
            signal = Math.max(-1f, Math.min(1f, signal)) * 0.6f;

            short value = (short) (signal * Short.MAX_VALUE);
            pcm[i * 2] = (byte) (value & 0xFF);
            pcm[i * 2 + 1] = (byte) ((value >> 8) & 0xFF);
        }

        return wav(pcm);
    }

    private static byte[] wav(byte[] pcm) {
        int dataSize = pcm.length;
        byte[] wav = new byte[44 + dataSize];

        writeText(wav, 0, "RIFF");
        writeInt(wav, 4, 36 + dataSize);
        writeText(wav, 8, "WAVE");
        writeText(wav, 12, "fmt ");
        writeInt(wav, 16, 16);
        writeShort(wav, 20, 1);
        writeShort(wav, 22, 1);
        writeInt(wav, 24, RATE);
        writeInt(wav, 28, RATE * 2);
        writeShort(wav, 32, 2);
        writeShort(wav, 34, 16);
        writeText(wav, 36, "data");
        writeInt(wav, 40, dataSize);
        System.arraycopy(pcm, 0, wav, 44, dataSize);

        return wav;
    }

    private static void writeText(byte[] target, int position, String text) {
        for (int i = 0; i < text.length(); i++) {
            target[position + i] = (byte) text.charAt(i);
        }
    }

    private static void writeInt(byte[] target, int position, int value) {
        target[position] = (byte) (value & 0xFF);
        target[position + 1] = (byte) ((value >> 8) & 0xFF);
        target[position + 2] = (byte) ((value >> 16) & 0xFF);
        target[position + 3] = (byte) ((value >> 24) & 0xFF);
    }

    private static void writeShort(byte[] target, int position, int value) {
        target[position] = (byte) (value & 0xFF);
        target[position + 1] = (byte) ((value >> 8) & 0xFF);
    }
}

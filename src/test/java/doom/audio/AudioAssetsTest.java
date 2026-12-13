package doom.audio;

import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class AudioAssetsTest {

    @Test
    void enemySoundsAreMonoWavAtTheEngineRate() throws Exception {
        assertWav(Sound.LARRY, 3.3);
        assertWav(Sound.CHIPI, 15.0);
        assertWav(Sound.EXPLODING_CAT, 2.45);
        assertWav(Sound.MUSIC, 51.73);
        assertNull(Sound.HISS.resourcePath(), "El siseo se sintetiza en memoria");
    }

    private static void assertWav(Sound sound, double expectedSeconds) throws Exception {
        String path = sound.resourcePath();
        assertNotNull(path, sound + " debe tener un WAV asociado");
        try (InputStream input = AudioAssetsTest.class.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(input, "Falta el recurso " + path);
            byte[] bytes = input.readAllBytes();
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                    new ByteArrayInputStream(bytes))) {
                assertEquals(1, stream.getFormat().getChannels());
                assertEquals(22050f, stream.getFormat().getSampleRate());
                assertEquals(16, stream.getFormat().getSampleSizeInBits());
                double seconds = stream.getFrameLength() / stream.getFormat().getFrameRate();
                assertEquals(expectedSeconds, seconds, 0.05);
            }
        }
    }
}

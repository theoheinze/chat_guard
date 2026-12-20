package chat_guard.gui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundPlayer {

    private boolean muted;

    public SoundPlayer() {
        this.muted = false;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void playSound(String resourceName) {
        if (muted || resourceName == null || resourceName.isBlank()) {
            return;
        }
        try (InputStream rawStream = SoundPlayer.class.getResourceAsStream("/sounds/" + resourceName)) {
            if (rawStream == null) {
                return;
            }
            try (BufferedInputStream buffered = new BufferedInputStream(rawStream);
                 AudioInputStream audioStream = AudioSystem.getAudioInputStream(buffered)) {
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.start();
            }
        } catch (Exception ignored) {
            // Fehlende Audio-Dateien oder fehlende Sound-Hardware werden still abgefangen.
        }
    }
}

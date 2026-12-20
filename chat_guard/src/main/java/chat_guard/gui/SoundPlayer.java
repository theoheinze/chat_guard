package chat_guard.gui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.InputStream;

/**
 * Verwaltet die Soundeffekte von Chat-Guard (Erfolg, Warnung, Sheriff-Fanfare, Game Over).
 * Fehlende Audio-Dateien oder fehlende Sound-Hardware werden sicher abgefangen (NFA5),
 * sodass das Spiel niemals abstuerzt.
 */
public class SoundPlayer {

    private boolean muted;

    /**
     * Erstellt einen neuen SoundPlayer mit aktivierter Audioausgabe.
     */
    public SoundPlayer() {
        this.muted = false;
    }

    /**
     * Schaltet die Tonausgabe stumm oder wieder ein.
     *
     * @param muted {@code true} fuer Stummschaltung
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /**
     * @return {@code true}, wenn der Ton aktuell stummgeschaltet ist
     */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Spielt eine WAV-Datei aus dem Klassenpfad ({@code /sounds/...}) ab.
     * Falls die Datei nicht existiert oder nicht abgespielt werden kann,
     * wird der Fehler abgefangen und das Spiel laeuft stumm weiter.
     *
     * @param resourceName Dateiname der WAV-Ressource (z. B. {@code "success.wav"})
     */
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
            // NFA5: Fehlende Audio-Ressourcen oder Treiberprobleme duerfen keinen Absturz ausloesen.
        }
    }
}

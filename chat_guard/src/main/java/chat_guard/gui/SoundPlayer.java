package chat_guard.gui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Erzeugt kurze Sound-Effekte direkt im Speicher (PCM-Synthese) und spielt sie
 * nicht-blockierend im Hintergrund ab.
 */
public class SoundPlayer {

    public enum SoundEffect {
        MESSAGE_INCOMING,
        CORRECT_REPLY,
        ERROR,
        SHERIFF_FANFARE,
        LEVEL_VICTORY,
        LEVEL_FAILED
    }

    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private final Map<SoundEffect, byte[]> soundBuffers = new EnumMap<>(SoundEffect.class);
    private final ExecutorService audioExecutor;
    private volatile boolean muted;

    public SoundPlayer() {
        this.muted = false;
        this.audioExecutor = Executors.newFixedThreadPool(2, runnable -> {
            Thread t = new Thread(runnable, "chat-guard-audio");
            t.setDaemon(true);
            return t;
        });
        precomputeBuffers();
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void play(SoundEffect effect) {
        if (muted || effect == null) {
            return;
        }
        byte[] pcm = soundBuffers.get(effect);
        if (pcm == null || pcm.length == 0) {
            return;
        }
        audioExecutor.execute(() -> playPcm(pcm));
    }

    private void playPcm(byte[] pcm) {
        if (muted) {
            return;
        }
        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, Math.min(pcm.length, 8192));
            line.start();
            line.write(pcm, 0, pcm.length);
            line.drain();
        } catch (Exception | Error ignored) {
            // Fehlendes Audiogerät (z. B. im Headless-Betrieb) stumm abfangen
        }
    }

    private void precomputeBuffers() {
        soundBuffers.put(SoundEffect.MESSAGE_INCOMING, buildIncomingChime());
        soundBuffers.put(SoundEffect.CORRECT_REPLY, buildSendPop());
        soundBuffers.put(SoundEffect.ERROR, buildErrorTone());
        soundBuffers.put(SoundEffect.SHERIFF_FANFARE, buildSheriffFanfare());
        soundBuffers.put(SoundEffect.LEVEL_VICTORY, buildVictoryJingle());
        soundBuffers.put(SoundEffect.LEVEL_FAILED, buildFailureCadence());
    }

    // Dezenter Doppel-Pling für eingehende Chat-Nachrichten
    private byte[] buildIncomingChime() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTone(out, 659.25, 65, 0.22, false);
        appendSilence(out, 25);
        appendTone(out, 880.00, 110, 0.24, false);
        return out.toByteArray();
    }

    // Kurzer, weicher Sende-"Plopp" (schneller Tonhöhen-Anstieg mit weicher Hüllkurve)
    private byte[] buildSendPop() {
        int durationMs = 78;
        int samples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] data = new byte[samples * 2];
        double phase = 0.0;
        double startFreq = 360.0;
        double endFreq = 940.0;

        for (int i = 0; i < samples; i++) {
            double progress = (double) i / samples;
            double freq = startFreq + (endFreq - startFreq) * Math.pow(progress, 0.65);
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;

            // Weiche Glocken-Hüllkurve ohne Knacken
            double envelope = Math.sin(Math.PI * progress) * Math.exp(-1.6 * progress);
            double wave = Math.sin(phase) + 0.18 * Math.sin(2.0 * phase);
            short sample = clampToShort(wave * envelope * 0.34);
            writeLittleEndian(data, i * 2, sample);
        }
        return data;
    }

    // Kurzer, dezenter Fehler-Ton
    private byte[] buildErrorTone() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTone(out, 295.0, 90, 0.24, false);
        appendSilence(out, 20);
        appendTone(out, 205.0, 145, 0.24, false);
        return out.toByteArray();
    }

    // Markanter kurzer Western-/Trompeten-Dreiklang für den Internet-Sheriff
    private byte[] buildSheriffFanfare() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTone(out, 523.25, 85, 0.28, true);
        appendSilence(out, 18);
        appendTone(out, 659.25, 85, 0.28, true);
        appendSilence(out, 18);
        appendTone(out, 783.99, 95, 0.30, true);
        appendSilence(out, 22);
        appendTone(out, 1046.50, 260, 0.32, true);
        return out.toByteArray();
    }

    private byte[] buildVictoryJingle() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTone(out, 523.25, 95, 0.24, false);
        appendSilence(out, 20);
        appendTone(out, 659.25, 95, 0.24, false);
        appendSilence(out, 20);
        appendTone(out, 783.99, 100, 0.25, false);
        appendSilence(out, 20);
        appendTone(out, 1046.50, 220, 0.28, false);
        return out.toByteArray();
    }

    private byte[] buildFailureCadence() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        appendTone(out, 329.63, 120, 0.24, false);
        appendSilence(out, 25);
        appendTone(out, 293.66, 120, 0.24, false);
        appendSilence(out, 25);
        appendTone(out, 246.94, 220, 0.24, false);
        return out.toByteArray();
    }

    private void appendTone(ByteArrayOutputStream out, double freqHz, int durationMs, double volume, boolean brassy) {
        int samples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        int attackSamples = Math.max(1, (int) (SAMPLE_RATE * 0.008));
        byte[] chunk = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double t = i / SAMPLE_RATE;
            double progress = (double) i / samples;
            double attack = i < attackSamples ? (double) i / attackSamples : 1.0;
            double decay = Math.exp(-3.2 * progress) * (1.0 - Math.pow(progress, 6));
            double env = attack * decay;

            double signal = Math.sin(2.0 * Math.PI * freqHz * t);
            if (brassy) {
                signal = 0.62 * signal
                        + 0.26 * Math.sin(4.0 * Math.PI * freqHz * t)
                        + 0.12 * Math.sin(6.0 * Math.PI * freqHz * t);
            } else {
                signal = 0.85 * signal + 0.15 * Math.sin(4.0 * Math.PI * freqHz * t);
            }

            short sample = clampToShort(signal * env * volume);
            writeLittleEndian(chunk, i * 2, sample);
        }
        out.writeBytes(chunk);
    }

    private void appendSilence(ByteArrayOutputStream out, int durationMs) {
        int bytes = (int) (SAMPLE_RATE * durationMs / 1000.0) * 2;
        out.writeBytes(new byte[bytes]);
    }

    private static short clampToShort(double normalized) {
        double clamped = Math.max(-1.0, Math.min(1.0, normalized));
        return (short) (clamped * Short.MAX_VALUE);
    }

    private static void writeLittleEndian(byte[] buffer, int offset, short value) {
        buffer[offset] = (byte) (value & 0xFF);
        buffer[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }
}

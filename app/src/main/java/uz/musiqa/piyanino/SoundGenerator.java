package uz.musiqa.piyanino;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.HashMap;
import java.util.Map;

public class SoundGenerator {
    private static final int SAMPLE_RATE = 44100;
    private final Map<Integer, short[]> noteCache = new HashMap<>();

    public void playNote(final int midiNote) {
        new Thread(() -> {
            short[] buffer = getOrGenerateTone(midiNote);
            int minBufferSize = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );
            int size = Math.max(buffer.length * 2, minBufferSize);

            AudioTrack audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(size)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();

            audioTrack.write(buffer, 0, buffer.length);
            audioTrack.play();

            try {
                Thread.sleep(1300);
            } catch (InterruptedException ignored) {
            } finally {
                audioTrack.release();
            }
        }).start();
    }

    private synchronized short[] getOrGenerateTone(int midiNote) {
        if (noteCache.containsKey(midiNote)) {
            return noteCache.get(midiNote);
        }

        double freq = 440.0 * Math.pow(2.0, (midiNote - 69) / 12.0);
        double durationSec = 1.25;
        int numSamples = (int) (SAMPLE_RATE * durationSec);
        short[] samples = new short[numSamples];

        for (int i = 0; i < numSamples; i++) {
            double t = (double) i / SAMPLE_RATE;

            // Piano-ga yaqin garmonik obertonlar (1, 2, 3, 4-garmonikalar)
            double wave = 0.60 * Math.sin(2.0 * Math.PI * freq * t)
                        + 0.25 * Math.sin(2.0 * Math.PI * freq * 2.0 * t) * Math.exp(-t * 2.0)
                        + 0.10 * Math.sin(2.0 * Math.PI * freq * 3.0 * t) * Math.exp(-t * 3.5)
                        + 0.05 * Math.sin(2.0 * Math.PI * freq * 4.0 * t) * Math.exp(-t * 5.0);

            // Hujum (Attack) va so'nish (Decay) o'rami
            double envelope;
            if (t < 0.012) {
                envelope = t / 0.012;
            } else {
                envelope = Math.exp(-(t - 0.012) * 2.6);
            }

            double val = wave * envelope * 26000.0;
            if (val > 32767) val = 32767;
            if (val < -32768) val = -32768;
            samples[i] = (short) val;
        }

        noteCache.put(midiNote, samples);
        return samples;
    }
}

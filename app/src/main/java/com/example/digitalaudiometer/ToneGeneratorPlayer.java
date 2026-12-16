package com.example.digitalaudiometer;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.HashMap;
import java.util.Map;

public class ToneGeneratorPlayer {

    private static final int SAMPLE_RATE = 44100;
    private static final double RAMP_DURATION_SEC = 0.025;
    private static final double TONE_DURATION_SEC = 1.20;
    private static final double MAX_SYSTEM_SPL = 105.0;

    private static final Map<Integer, Double> ISO_389_RETSPL = new HashMap<>();
    static {
        ISO_389_RETSPL.put(250, 25.5);
        ISO_389_RETSPL.put(500, 11.5);
        ISO_389_RETSPL.put(1000, 7.0);
        ISO_389_RETSPL.put(2000, 9.0);
        ISO_389_RETSPL.put(4000, 9.5);
        ISO_389_RETSPL.put(8000, 13.0);
    }

    private AudioTrack audioTrack;

    public synchronized void playPureTone(int frequencyHz, int levelDbHl, boolean isRightEar) {
        stopTone();

        double retspl = ISO_389_RETSPL.containsKey(frequencyHz) ? ISO_389_RETSPL.get(frequencyHz) : 10.0;
        double targetSpl = levelDbHl + retspl;
        double amplitude = Math.pow(10.0, (targetSpl - MAX_SYSTEM_SPL) / 20.0);
        amplitude = Math.max(0.0, Math.min(1.0, amplitude));

        int totalSamples = (int) (SAMPLE_RATE * TONE_DURATION_SEC);
        int rampSamples = (int) (SAMPLE_RATE * RAMP_DURATION_SEC);
        short[] stereoBuffer = new short[totalSamples * 2];

        for (int n = 0; n < totalSamples; n++) {
            double envelope = 1.0;
            if (n < rampSamples) {
                double phase = (Math.PI / 2.0) * (1.0 - ((double) n / rampSamples));
                envelope = Math.pow(Math.cos(phase), 2.0);
            } else if (n >= totalSamples - rampSamples) {
                int fallIdx = n - (totalSamples - rampSamples);
                double phase = (Math.PI / 2.0) * ((double) fallIdx / rampSamples);
                envelope = Math.pow(Math.cos(phase), 2.0);
            }

            double sampleVal = amplitude * envelope * Math.sin(2.0 * Math.PI * frequencyHz * n / SAMPLE_RATE);
            short pcm16 = (short) (sampleVal * Short.MAX_VALUE);

            if (isRightEar) {
                stereoBuffer[2 * n] = 0;
                stereoBuffer[2 * n + 1] = pcm16;
            } else {
                stereoBuffer[2 * n] = pcm16;
                stereoBuffer[2 * n + 1] = 0;
            }
        }

        int bufferBytes = stereoBuffer.length * 2;
        audioTrack = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build())
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();

        audioTrack.write(stereoBuffer, 0, stereoBuffer.length);
        audioTrack.play();
    }

    public synchronized void stopTone() {
        if (audioTrack != null) {
            try {
                if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                    audioTrack.stop();
                }
                audioTrack.release();
            } catch (IllegalStateException ignored) {
            } finally {
                audioTrack = null;
            }
        }
    }
}

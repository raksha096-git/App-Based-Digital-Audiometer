package com.example.digitalaudiometer;

import android.annotation.SuppressLint;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;

public class NoiseMonitor {

    public static final double NOISE_THRESHOLD_DBA = 45.0;
    private static final int SAMPLE_RATE = 44100;
    private static final double MIC_CALIBRATION_OFFSET = 94.0;

    private AudioRecord audioRecord;
    private volatile boolean isMonitoring = false;
    private volatile double currentAmbientDba = 35.0;
    private Thread monitorThread;

    public interface NoiseListener {
        void onNoiseUpdated(double ambientDba, boolean isQuietEnough);
    }

    @SuppressLint("MissingPermission")
    public void startMonitoring(NoiseListener listener) {
        if (isMonitoring) return;

        int minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
        );
        int bufferSize = Math.max(minBuf, SAMPLE_RATE / 5);

        audioRecord = new AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
        );

        if (audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
            return;
        }

        isMonitoring = true;
        audioRecord.startRecording();

        monitorThread = new Thread(() -> {
            short[] buffer = new short[bufferSize / 2];
            double prevX = 0.0;
            double prevY = 0.0;
            double alpha = 0.85;

            while (isMonitoring) {
                int read = audioRecord.read(buffer, 0, buffer.length);
                if (read > 0) {
                    double sumSquares = 0.0;
                    for (int i = 0; i < read; i++) {
                        double x = buffer[i] / 32768.0;
                        double y = alpha * (prevY + x - prevX);
                        prevX = x;
                        prevY = y;
                        sumSquares += y * y;
                    }
                    double rms = Math.sqrt(sumSquares / read);
                    double dbfs = (rms > 1e-7) ? 20.0 * Math.log10(rms) : -120.0;
                    currentAmbientDba = Math.max(20.0, dbfs + MIC_CALIBRATION_OFFSET);

                    if (listener != null) {
                        listener.onNoiseUpdated(currentAmbientDba, currentAmbientDba < NOISE_THRESHOLD_DBA);
                    }
                }
            }
        });
        monitorThread.start();
    }

    public double getCurrentAmbientDba() {
        return currentAmbientDba;
    }

    public boolean isEnvironmentQuiet() {
        return currentAmbientDba < NOISE_THRESHOLD_DBA;
    }

    public void stopMonitoring() {
        isMonitoring = false;
        if (audioRecord != null) {
            try {
                audioRecord.stop();
                audioRecord.release();
            } catch (IllegalStateException ignored) {
            } finally {
                audioRecord = null;
            }
        }
    }
}

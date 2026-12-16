package com.example.digitalaudiometer;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Locale;

public class TestingActivity extends AppCompatActivity {

    private TextView tvHeaderStatus;
    private TextView tvTestingFreq;
    private TextView tvNoiseStatus;
    private Button btnNoiseCheck;
    private Button btnPlayTone;
    private Button btnHeardTone;

    private NoiseMonitor noiseMonitor;
    private ToneGeneratorPlayer tonePlayer;
    private HughsonWestlakeEngine hwEngine;

    private final Handler responseHandler = new Handler(Looper.getMainLooper());
    private Runnable noResponseTimeoutRunnable;
    private boolean awaitingResponse = false;

    private String patientName;
    private int patientAge;
    private String patientGender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_testing);

        patientName = getIntent().getStringExtra("PATIENT_NAME");
        patientAge = getIntent().getIntExtra("PATIENT_AGE", 25);
        patientGender = getIntent().getStringExtra("PATIENT_GENDER");

        tvHeaderStatus = findViewById(R.id.tvHeaderStatus);
        tvTestingFreq = findViewById(R.id.tvTestingFreq);
        tvNoiseStatus = findViewById(R.id.tvNoiseStatus);
        btnNoiseCheck = findViewById(R.id.btnNoiseCheck);
        btnPlayTone = findViewById(R.id.btnPlayTone);
        btnHeardTone = findViewById(R.id.btnHeardTone);

        noiseMonitor = new NoiseMonitor();
        tonePlayer = new ToneGeneratorPlayer();
        hwEngine = new HughsonWestlakeEngine();

        updateUiState();

        btnNoiseCheck.setOnClickListener(v -> {
            double dba = noiseMonitor.getCurrentAmbientDba();
            boolean quiet = noiseMonitor.isEnvironmentQuiet();
            tvNoiseStatus.setText(String.format(Locale.US, "Ambient Noise: %.1f dBA (%s)",
                    dba, quiet ? "SAFE < 45 dBA" : "TOO NOISY >= 45 dBA"));
        });

        btnPlayTone.setOnClickListener(v -> presentStimulusTrial());

        btnHeardTone.setOnClickListener(v -> {
            if (!awaitingResponse) {
                Toast.makeText(this, "Tap 'PLAY PURE TONE' first.", Toast.LENGTH_SHORT).show();
                return;
            }
            cancelPendingTimeout();
            tonePlayer.stopTone();
            awaitingResponse = false;
            processStaircaseStep(true);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        noiseMonitor.startMonitoring((ambientDba, isQuietEnough) ->
                runOnUiThread(() -> tvNoiseStatus.setText(String.format(Locale.US,
                        "Ambient Noise: %.1f dBA (%s)",
                        ambientDba, isQuietEnough ? "SAFE < 45 dBA" : "PAUSED >= 45 dBA"))));
    }

    @Override
    protected void onPause() {
        super.onPause();
        cancelPendingTimeout();
        tonePlayer.stopTone();
        noiseMonitor.stopMonitoring();
    }

    private void presentStimulusTrial() {
        if (!noiseMonitor.isEnvironmentQuiet()) {
            Toast.makeText(this, "Environment too noisy (>= 45 dBA). Screening paused.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        cancelPendingTimeout();
        awaitingResponse = true;

        int freq = hwEngine.getCurrentFrequency();
        int levelHl = hwEngine.getCurrentLevelHl();
        boolean isRight = hwEngine.isTestingRightEar();

        tonePlayer.playPureTone(freq, levelHl, isRight);

        noResponseTimeoutRunnable = () -> {
            if (awaitingResponse) {
                awaitingResponse = false;
                tonePlayer.stopTone();
                processStaircaseStep(false);
            }
        };
        responseHandler.postDelayed(noResponseTimeoutRunnable, 2500);
    }

    private void processStaircaseStep(boolean heard) {
        boolean allFinished = hwEngine.recordResponse(heard);
        if (allFinished) {
            Intent intent = new Intent(this, AnalyzingActivity.class);
            intent.putExtra("PATIENT_NAME", patientName);
            intent.putExtra("PATIENT_AGE", patientAge);
            intent.putExtra("PATIENT_GENDER", patientGender);
            intent.putExtra("RIGHT_THRESHOLDS", new HashMap<>(hwEngine.getRightEarThresholds()));
            intent.putExtra("LEFT_THRESHOLDS", new HashMap<>(hwEngine.getLeftEarThresholds()));
            startActivity(intent);
            finish();
        } else {
            updateUiState();
        }
    }

    private void updateUiState() {
        String earLabel = hwEngine.isTestingRightEar() ? "Right Ear" : "Left Ear";
        tvHeaderStatus.setText(String.format(Locale.US, "Ear: %s | Level: %d dB HL",
                earLabel, hwEngine.getCurrentLevelHl()));
        tvTestingFreq.setText(String.format(Locale.US, "Testing frequency: %d Hz",
                hwEngine.getCurrentFrequency()));
    }

    private void cancelPendingTimeout() {
        if (noResponseTimeoutRunnable != null) {
            responseHandler.removeCallbacks(noResponseTimeoutRunnable);
        }
    }
}

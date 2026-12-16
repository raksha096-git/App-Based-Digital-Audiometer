package com.example.digitalaudiometer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        PatientRecord record = (PatientRecord) getIntent().getSerializableExtra("PATIENT_RECORD");

        AudiogramCanvasView audiogramView = findViewById(R.id.audiogramCanvasView);
        TextView tvSummaryTitle = findViewById(R.id.tvSummaryTitle);
        TextView tvPtaMetrics = findViewById(R.id.tvPtaMetrics);
        TextView tvRecommendation = findViewById(R.id.tvRecommendation);
        Button btnHistory = findViewById(R.id.btnOpenHistory);
        Button btnNewTest = findViewById(R.id.btnNewScreening);

        if (record != null) {
            audiogramView.setThresholds(record.getRightEarThresholds(), record.getLeftEarThresholds());
            tvSummaryTitle.setText(String.format(Locale.US, "%s (%d yrs) — %s",
                    record.getPatientName(), record.getAge(), record.getWhoSeverityGrade()));
            tvPtaMetrics.setText(String.format(Locale.US,
                    "Right Ear PTA4: %.1f dB HL  |  Left Ear PTA4: %.1f dB HL",
                    record.getRightPta4(), record.getLeftPta4()));
            tvRecommendation.setText(record.getRecommendation());
        }

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(ResultsActivity.this, PatientHistoryActivity.class)));

        btnNewTest.setOnClickListener(v -> {
            Intent intent = new Intent(ResultsActivity.this, UserDetailsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}

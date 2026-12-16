package com.example.digitalaudiometer;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class AnalyzingActivity extends AppCompatActivity {

    @Override
    @SuppressWarnings("unchecked")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analyzing);

        String name = getIntent().getStringExtra("PATIENT_NAME");
        int age = getIntent().getIntExtra("PATIENT_AGE", 25);
        String gender = getIntent().getStringExtra("PATIENT_GENDER");
        HashMap<Integer, Integer> rightMap =
                (HashMap<Integer, Integer>) getIntent().getSerializableExtra("RIGHT_THRESHOLDS");
        HashMap<Integer, Integer> leftMap =
                (HashMap<Integer, Integer>) getIntent().getSerializableExtra("LEFT_THRESHOLDS");

        double rightPta4 = ClassificationEngine.computePta4(rightMap);
        double leftPta4 = ClassificationEngine.computePta4(leftMap);
        double betterEarPta4 = Math.min(rightPta4, leftPta4);

        String whoGrade = ClassificationEngine.classifyWho2021Grade(betterEarPta4);
        String recommendation = ClassificationEngine.getClinicalRecommendation(whoGrade);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());

        PatientRecord record = new PatientRecord(
                name, age, gender, timestamp,
                rightMap, leftMap, rightPta4, leftPta4, whoGrade, recommendation
        );

        PatientDatabaseHelper dbHelper = new PatientDatabaseHelper(this);
        dbHelper.insertPatientRecord(record);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(AnalyzingActivity.this, ResultsActivity.class);
            intent.putExtra("PATIENT_RECORD", record);
            startActivity(intent);
            finish();
        }, 900);
    }
}

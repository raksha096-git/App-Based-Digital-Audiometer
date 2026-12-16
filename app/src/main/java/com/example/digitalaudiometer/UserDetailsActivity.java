package com.example.digitalaudiometer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class UserDetailsActivity extends AppCompatActivity {

    private static final int REQ_RECORD_AUDIO = 101;
    private EditText etPatientName;
    private EditText etPatientAge;
    private RadioGroup rgGender;
    private Button btnProceedToTesting;
    private Button btnViewHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details);

        etPatientName = findViewById(R.id.etPatientName);
        etPatientAge = findViewById(R.id.etPatientAge);
        rgGender = findViewById(R.id.rgGender);
        btnProceedToTesting = findViewById(R.id.btnProceedToTesting);
        btnViewHistory = findViewById(R.id.btnViewHistory);

        btnProceedToTesting.setOnClickListener(v -> validateAndStart());
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(UserDetailsActivity.this, PatientHistoryActivity.class)));
    }

    private void validateAndStart() {
        String name = etPatientName.getText().toString().trim();
        String ageStr = etPatientAge.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etPatientName.setError("Enter patient name");
            return;
        }
        if (TextUtils.isEmpty(ageStr)) {
            etPatientAge.setError("Enter age");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 1 || age > 120) {
                etPatientAge.setError("Enter valid age (1-120)");
                return;
            }
        } catch (NumberFormatException e) {
            etPatientAge.setError("Invalid numeric age");
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, REQ_RECORD_AUDIO);
            return;
        }

        launchTestingActivity(name, age);
    }

    private void launchTestingActivity(String name, int age) {
        int checkedId = rgGender.getCheckedRadioButtonId();
        String gender = (checkedId == R.id.rbFemale) ? "Female" : "Male";

        Intent intent = new Intent(this, TestingActivity.class);
        intent.putExtra("PATIENT_NAME", name);
        intent.putExtra("PATIENT_AGE", age);
        intent.putExtra("PATIENT_GENDER", gender);
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_RECORD_AUDIO && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            validateAndStart();
        } else {
            Toast.makeText(this, "Microphone permission is required for ambient noise gating.",
                    Toast.LENGTH_LONG).show();
        }
    }
}

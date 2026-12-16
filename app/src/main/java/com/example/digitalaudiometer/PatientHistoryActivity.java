package com.example.digitalaudiometer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PatientHistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_history);

        RecyclerView rvHistory = findViewById(R.id.rvPatientHistory);
        TextView tvEmpty = findViewById(R.id.tvEmptyHistory);

        PatientDatabaseHelper dbHelper = new PatientDatabaseHelper(this);
        List<PatientRecord> records = dbHelper.getAllRecords();

        if (records.isEmpty()) {
            tvEmpty.setVisibility(TextView.VISIBLE);
        } else {
            tvEmpty.setVisibility(TextView.GONE);
            rvHistory.setLayoutManager(new LinearLayoutManager(this));
            rvHistory.setAdapter(new PatientHistoryAdapter(records, record -> {
                Intent intent = new Intent(PatientHistoryActivity.this, ResultsActivity.class);
                intent.putExtra("PATIENT_RECORD", record);
                startActivity(intent);
            }));
        }
    }
}

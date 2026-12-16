package com.example.digitalaudiometer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class PatientHistoryAdapter extends RecyclerView.Adapter<PatientHistoryAdapter.ViewHolder> {

    public interface OnRecordClickListener {
        void onRecordClick(PatientRecord record);
    }

    private final List<PatientRecord> records;
    private final OnRecordClickListener listener;

    public PatientHistoryAdapter(List<PatientRecord> records, OnRecordClickListener listener) {
        this.records = records;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PatientRecord record = records.get(position);
        holder.tvNameAge.setText(String.format(Locale.US, "%s (%d yrs)",
                record.getPatientName(), record.getAge()));
        holder.tvGradePta.setText(String.format(Locale.US, "%s | R: %.1f dB | L: %.1f dB",
                record.getWhoSeverityGrade(), record.getRightPta4(), record.getLeftPta4()));
        holder.tvTimestamp.setText(record.getTimestamp());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecordClick(record);
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNameAge;
        final TextView tvGradePta;
        final TextView tvTimestamp;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNameAge = itemView.findViewById(R.id.tvItemNameAge);
            tvGradePta = itemView.findViewById(R.id.tvItemGradePta);
            tvTimestamp = itemView.findViewById(R.id.tvItemTimestamp);
        }
    }
}

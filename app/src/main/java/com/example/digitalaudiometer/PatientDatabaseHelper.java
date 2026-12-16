package com.example.digitalaudiometer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PatientDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "digital_audiometer.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_RECORDS = "patient_records";

    public PatientDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createSql = "CREATE TABLE " + TABLE_RECORDS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "age INTEGER, " +
                "gender TEXT, " +
                "timestamp TEXT, " +
                "right_thresholds TEXT, " +
                "left_thresholds TEXT, " +
                "right_pta4 REAL, " +
                "left_pta4 REAL, " +
                "who_grade TEXT, " +
                "recommendation TEXT)";
        db.execSQL(createSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    public long insertPatientRecord(PatientRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", record.getPatientName());
        values.put("age", record.getAge());
        values.put("gender", record.getGender());
        values.put("timestamp", record.getTimestamp());
        values.put("right_thresholds", serializeMap(record.getRightEarThresholds()));
        values.put("left_thresholds", serializeMap(record.getLeftEarThresholds()));
        values.put("right_pta4", record.getRightPta4());
        values.put("left_pta4", record.getLeftPta4());
        values.put("who_grade", record.getWhoSeverityGrade());
        values.put("recommendation", record.getRecommendation());
        long id = db.insert(TABLE_RECORDS, null, values);
        record.setId(id);
        return id;
    }

    public List<PatientRecord> getAllRecords() {
        List<PatientRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECORDS, null, null, null, null, null, "id DESC");
        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
            String gender = cursor.getString(cursor.getColumnIndexOrThrow("gender"));
            String timestamp = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"));
            Map<Integer, Integer> rightMap = deserializeMap(cursor.getString(cursor.getColumnIndexOrThrow("right_thresholds")));
            Map<Integer, Integer> leftMap = deserializeMap(cursor.getString(cursor.getColumnIndexOrThrow("left_thresholds")));
            double rPta = cursor.getDouble(cursor.getColumnIndexOrThrow("right_pta4"));
            double lPta = cursor.getDouble(cursor.getColumnIndexOrThrow("left_pta4"));
            String grade = cursor.getString(cursor.getColumnIndexOrThrow("who_grade"));
            String rec = cursor.getString(cursor.getColumnIndexOrThrow("recommendation"));

            PatientRecord record = new PatientRecord(name, age, gender, timestamp,
                    rightMap, leftMap, rPta, lPta, grade, rec);
            record.setId(id);
            list.add(record);
        }
        cursor.close();
        return list;
    }

    private String serializeMap(Map<Integer, Integer> map) {
        if (map == null || map.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (sb.length() > 0) sb.append(";");
            sb.append(entry.getKey()).append(":").append(entry.getValue());
        }
        return sb.toString();
    }

    private Map<Integer, Integer> deserializeMap(String raw) {
        Map<Integer, Integer> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split(";")) {
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                map.put(Integer.parseInt(kv[0]), Integer.parseInt(kv[1]));
            }
        }
        return map;
    }
}

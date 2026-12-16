package com.example.digitalaudiometer;

import java.io.Serializable;
import java.util.Map;

public class PatientRecord implements Serializable {

    private long id;
    private final String patientName;
    private final int age;
    private final String gender;
    private final String timestamp;
    private final Map<Integer, Integer> rightEarThresholds;
    private final Map<Integer, Integer> leftEarThresholds;
    private final double rightPta4;
    private final double leftPta4;
    private final String whoSeverityGrade;
    private final String recommendation;

    public PatientRecord(String patientName, int age, String gender, String timestamp,
                         Map<Integer, Integer> rightEarThresholds,
                         Map<Integer, Integer> leftEarThresholds,
                         double rightPta4, double leftPta4,
                         String whoSeverityGrade, String recommendation) {
        this.patientName = patientName;
        this.age = age;
        this.gender = gender;
        this.timestamp = timestamp;
        this.rightEarThresholds = rightEarThresholds;
        this.leftEarThresholds = leftEarThresholds;
        this.rightPta4 = rightPta4;
        this.leftPta4 = leftPta4;
        this.whoSeverityGrade = whoSeverityGrade;
        this.recommendation = recommendation;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getPatientName() { return patientName; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getTimestamp() { return timestamp; }
    public Map<Integer, Integer> getRightEarThresholds() { return rightEarThresholds; }
    public Map<Integer, Integer> getLeftEarThresholds() { return leftEarThresholds; }
    public double getRightPta4() { return rightPta4; }
    public double getLeftPta4() { return leftPta4; }
    public String getWhoSeverityGrade() { return whoSeverityGrade; }
    public String getRecommendation() { return recommendation; }
}

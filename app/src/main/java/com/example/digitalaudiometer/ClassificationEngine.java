package com.example.digitalaudiometer;

import java.util.Map;

public class ClassificationEngine {

    public static double computePta4(Map<Integer, Integer> thresholds) {
        int f500 = getOrDefault(thresholds, 500, 20);
        int f1000 = getOrDefault(thresholds, 1000, 20);
        int f2000 = getOrDefault(thresholds, 2000, 20);
        int f4000 = getOrDefault(thresholds, 4000, 20);
        return (f500 + f1000 + f2000 + f4000) / 4.0;
    }

    public static String classifyWho2021Grade(double pta4) {
        if (pta4 <= 20.0) {
            return "Normal Hearing";
        } else if (pta4 <= 35.0) {
            return "Mild Hearing Loss";
        } else if (pta4 <= 50.0) {
            return "Moderate Hearing Loss";
        } else if (pta4 <= 65.0) {
            return "Moderately Severe Hearing Loss";
        } else if (pta4 <= 80.0) {
            return "Severe Hearing Loss";
        } else {
            return "Profound Hearing Loss";
        }
    }

    public static String getClinicalRecommendation(String whoGrade) {
        switch (whoGrade) {
            case "Normal Hearing":
                return "Auditory thresholds are within normal WHO limits (<= 20 dB HL). Routine annual screening advised.";
            case "Mild Hearing Loss":
                return "Mild threshold elevation detected (20.1 - 35 dB HL). Monitor in noisy environments and schedule diagnostic audiology follow-up.";
            case "Moderate Hearing Loss":
                return "Moderate hearing impairment detected (35.1 - 50 dB HL). Consultation with an ENT specialist or certified audiologist is recommended.";
            case "Moderately Severe Hearing Loss":
                return "Significant conversational speech difficulty (50.1 - 65 dB HL). Formal clinical audiometry and hearing aid evaluation strongly advised.";
            default:
                return "Severe to profound hearing loss (> 65 dB HL). Immediate ENT and audiological intervention required.";
        }
    }

    private static int getOrDefault(Map<Integer, Integer> map, int key, int defVal) {
        return (map != null && map.containsKey(key)) ? map.get(key) : defVal;
    }
}

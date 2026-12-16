package com.example.digitalaudiometer;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class HughsonWestlakeEngine {

    public static final int[] TEST_FREQUENCIES = {1000, 2000, 4000, 8000, 500, 250};
    private static final int START_LEVEL_HL = 40;
    private static final int MIN_LEVEL_HL = 0;
    private static final int MAX_LEVEL_HL = 80;
    private static final int STEP_DOWN_DB = 10;
    private static final int STEP_UP_DB = 5;

    private int freqIndex = 0;
    private boolean testingRightEar = true;
    private int currentLevelHl = START_LEVEL_HL;
    private boolean lastStepWasAscending = false;

    private final Map<Integer, Integer> ascendingHits = new HashMap<>();
    private final Map<Integer, Integer> rightEarThresholds = new LinkedHashMap<>();
    private final Map<Integer, Integer> leftEarThresholds = new LinkedHashMap<>();

    public int getCurrentFrequency() {
        return TEST_FREQUENCIES[freqIndex];
    }

    public int getCurrentLevelHl() {
        return currentLevelHl;
    }

    public boolean isTestingRightEar() {
        return testingRightEar;
    }

    public boolean recordResponse(boolean heard) {
        int freq = getCurrentFrequency();

        if (heard) {
            if (lastStepWasAscending) {
                int hits = ascendingHits.containsKey(currentLevelHl) ? ascendingHits.get(currentLevelHl) : 0;
                hits++;
                ascendingHits.put(currentLevelHl, hits);

                if (hits >= 2) {
                    saveThreshold(freq, currentLevelHl);
                    return advanceToNextFrequency();
                }
            }
            currentLevelHl = Math.max(MIN_LEVEL_HL, currentLevelHl - STEP_DOWN_DB);
            lastStepWasAscending = false;
        } else {
            if (currentLevelHl >= MAX_LEVEL_HL) {
                saveThreshold(freq, MAX_LEVEL_HL);
                return advanceToNextFrequency();
            }
            currentLevelHl = Math.min(MAX_LEVEL_HL, currentLevelHl + STEP_UP_DB);
            lastStepWasAscending = true;
        }
        return false;
    }

    private void saveThreshold(int freq, int thresholdHl) {
        if (testingRightEar) {
            rightEarThresholds.put(freq, thresholdHl);
        } else {
            leftEarThresholds.put(freq, thresholdHl);
        }
    }

    private boolean advanceToNextFrequency() {
        ascendingHits.clear();
        currentLevelHl = START_LEVEL_HL;
        lastStepWasAscending = false;

        if (freqIndex < TEST_FREQUENCIES.length - 1) {
            freqIndex++;
            return false;
        } else if (testingRightEar) {
            testingRightEar = false;
            freqIndex = 0;
            return false;
        } else {
            return true;
        }
    }

    public Map<Integer, Integer> getRightEarThresholds() {
        return rightEarThresholds;
    }

    public Map<Integer, Integer> getLeftEarThresholds() {
        return leftEarThresholds;
    }
}

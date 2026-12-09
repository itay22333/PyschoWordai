package com.example.pyschowordai;

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public final class StatisticsService {
    private final FirebaseRepository repository;
    public StatisticsService(FirebaseRepository repository) { this.repository = repository; }

    public Statistics updateStatistics(String uid) {
        int learned = 0, known = 0, correct = 0, total = 0;
        for (Word word : repository.getWords()) {
            JSONObject data = repository.wordProgress(uid, word);
            if (data.optInt("total") > 0) learned++;
            if (data.optInt("intervalDays") >= 3) known++;
            correct += data.optInt("correct");
            total += data.optInt("total");
        }
        Statistics statistics = new Statistics(uid, learned, known, correct, total);
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("totalLearnedWords", learned);
        snapshot.put("knownWords", known);
        snapshot.put("successRate", statistics.successRate);
        repository.updateStatistics(uid, snapshot);
        return statistics;
    }
    public int countLearnedWords(String uid) { return updateStatistics(uid).totalLearnedWords; }
    public int countKnownWords(String uid) { return updateStatistics(uid).knownWords; }
    public double calculateSuccessRate(int correct, int total) { return Statistics.calculateSuccessRate(correct, total); }
    public int[] loadProgressHistory(String uid) {
        int[] weeks = new int[6];
        long now = System.currentTimeMillis();
        for (Word word : repository.getWords()) {
            long seen = repository.wordProgress(uid, word).optLong("firstSeen");
            if (seen <= 0 || seen > now) continue;
            long week = (now - seen) / (7 * SpacedRepetition.DAY);
            if (week < weeks.length) weeks[weeks.length - 1 - (int)week]++;
        }
        return weeks;
    }
}

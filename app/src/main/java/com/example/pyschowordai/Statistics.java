package com.example.pyschowordai;
public final class Statistics {
    public final String uid;
    public final int totalLearnedWords, knownWords, correct, total;
    public final double successRate;
    public Statistics(String uid, int learned, int known, int correct, int total) {
        this.uid = uid;
        totalLearnedWords = learned;
        knownWords = known;
        this.correct = correct;
        this.total = total;
        successRate = calculateSuccessRate(correct, total);
    }
    public static double calculateSuccessRate(int correct, int total) {
        return total == 0 ? 0 : 100.0 * correct / total;
    }
}

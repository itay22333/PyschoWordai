package com.example.pyschowordai;
public final class SpacedRepetition {
    public static final long DAY = 86_400_000L;
    public final String userId, wordId;
    public int intervalDays;
    public long nextReviewDate;
    public double easeFactor;
    public SpacedRepetition(String userId, String wordId, int interval, long next, double ease) {
        this.userId = userId;
        this.wordId = wordId;
        intervalDays = interval;
        nextReviewDate = next;
        easeFactor = ease;
    }
    public void calculateNextReview(boolean knewWord) {
        easeFactor = knewWord ? Math.min(2.8, easeFactor + 0.1) : Math.max(1.3, easeFactor - 0.25);
        intervalDays = knewWord ? Math.min(180, Math.max(1, (int)Math.ceil(intervalDays * easeFactor))) : 0;
        nextReviewDate = System.currentTimeMillis() + (knewWord ? DAY * intervalDays : 600_000L);
    }
}

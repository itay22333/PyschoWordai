package com.example.pyschowordai;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Battle {
    public static final long ROUND_MS = 15_000L;
    public final String battleId = UUID.randomUUID().toString();
    public final String player1Id;
    public String player2Id;
    public int player1Score, player2Score, currentQuestionIndex = -1;
    public String status = "waiting";
    public long startedAt;
    private final Map<String, Boolean> answers = new HashMap<>();

    private Battle(String player1Id) { this.player1Id = player1Id; }
    public static Battle createBattle(String player1Id) { return new Battle(player1Id); }
    public boolean joinBattle(String battleId, String player2Id) {
        if (!this.battleId.equals(battleId) || !status.equals("waiting") ||
                player2Id == null || player1Id.equals(player2Id)) return false;
        this.player2Id = player2Id;
        status = "active";
        return true;
    }
    public void startBattle(long now) {
        if (!status.equals("active")) return;
        currentQuestionIndex++;
        startedAt = now;
        answers.clear();
    }
    public int calculateScore(boolean correct, long elapsed) {
        if (!correct || elapsed < 0 || elapsed >= ROUND_MS) return 0;
        return 100 + (int)((ROUND_MS - elapsed) / 250);
    }
    public boolean submitAnswer(String playerId, boolean correct, long now) {
        if (!status.equals("active") || currentQuestionIndex < 0 || playerId == null ||
                !(playerId.equals(player1Id) || playerId.equals(player2Id)) ||
                answers.containsKey(playerId) || now < startedAt ||
                now - startedAt >= ROUND_MS) return false;
        answers.put(playerId, correct);
        int points = calculateScore(correct, now - startedAt);
        if (playerId.equals(player1Id)) player1Score += points;
        else player2Score += points;
        return true;
    }
    public String finishBattle() {
        status = "finished";
        return player1Score == player2Score ? null : player1Score > player2Score ? player1Id : player2Id;
    }
}

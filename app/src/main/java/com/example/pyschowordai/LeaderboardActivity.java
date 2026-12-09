package com.example.pyschowordai;

import android.os.Bundle;
import java.util.List;

public final class LeaderboardActivity extends BasePracticeActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!requireUser()) return;
        practicePage("לוח דירוג מקומי");
        heading("ניקוד בקרבות");
        List<Users> players = repository.leaderboard();
        if (players.isEmpty()) line("קרב שהושלם יוסיף את הניקוד שלכם ללוח.");
        for (int i = 0; i < players.size(); i++) {
            Users player = players.get(i);
            tile((i + 1) + ".  " + player.getFullName() + "  ·  " + repository.rankingPoints(player.getUid()), 18);
        }
    }
}

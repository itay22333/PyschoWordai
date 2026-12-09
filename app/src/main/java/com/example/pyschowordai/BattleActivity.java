package com.example.pyschowordai;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class BattleActivity extends BasePracticeActivity {
    private static final String BOT = "practice-opponent";
    private static final int ROUNDS = 5;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Random rng = new Random();
    private Battle battle;
    private List<Word> words;
    private Word word;
    private RadioGroup options;
    private TextView score, clock, feedback;
    private ProgressBar timeBar;
    private Button check;
    private boolean myTurnDone, botDone, botCorrect;
    private long botAt;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            long remaining = Math.max(0, battle.startedAt + Battle.ROUND_MS - now);
            if (!botDone && now >= botAt) {
                botDone = true;
                battle.submitAnswer(BOT, botCorrect, botAt);
                saveScore();
            }
            clock.setText("זמן שנותר: " + (remaining + 999) / 1000 + " שניות");
            timeBar.setProgress((int)remaining);
            if (remaining == 0 && !myTurnDone) {
                myTurnDone = true;
                repository.saveWordProgress(user.getUid(), word, false);
                feedback.setText("נגמר הזמן · " + word.getDefinition());
                lockAnswers();
            }
            if (myTurnDone && botDone) ui.postDelayed(BattleActivity.this::nextRound, 1250);
            else ui.postDelayed(this, 100);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (requireUser()) lobby();
    }
    private void lobby() {
        practicePage("קרבות מילים");
        heading("קרב מול יריב מדומה");
        line("חמישה סיבובים, 15 שניות לסיבוב. תשובה נכונה ומהירה מזכה ביותר נקודות.");
        action("התחלת קרב", () -> {
            battle = Battle.createBattle(user.getUid());
            repository.saveBattle(battle);
            battle.joinBattle(battle.battleId, BOT);
            words = new ArrayList<>(repository.getWords());
            Collections.shuffle(words);
            nextRound();
        });
        option("לוח דירוג מקומי", () -> go(LeaderboardActivity.class));
    }
    private void nextRound() {
        if (battle.currentQuestionIndex + 1 >= ROUNDS) { results(); return; }
        battle.startBattle(SystemClock.elapsedRealtime());
        word = words.get(battle.currentQuestionIndex);
        myTurnDone = false;
        botDone = false;
        botCorrect = rng.nextInt(100) < 70;
        botAt = battle.startedAt + 3000 + rng.nextInt(7000);
        practicePage("קרבות מילים");
        score = tile("", 18);
        saveScore();
        line("סיבוב " + (battle.currentQuestionIndex + 1) + " מתוך " + ROUNDS);
        clock = line("");
        timeBar = progress((int) Battle.ROUND_MS, (int) Battle.ROUND_MS);
        tile(word.getWordText(), 32);
        option("השמעת המילה", () -> pronounce(word));
        options = new RadioGroup(this);
        for (String choice : FlashcardSession.options(word, repository.getWords())) {
            RadioButton button = new RadioButton(this);
            button.setId(android.view.View.generateViewId());
            button.setText(choice);
            button.setTextColor(INK);
            button.setMinHeight(dp(48));
            options.addView(button);
        }
        add(options, 12);
        option("רמז", () -> feedback.setText(word.getExampleSentence()));
        check = action("בדוק תשובה", this::checkAnswer);
        feedback = line("");
        ui.post(tick);
    }
    private void checkAnswer() {
        if (myTurnDone) return;
        RadioButton picked = options.findViewById(options.getCheckedRadioButtonId());
        if (picked == null) { feedback.setText("בחרו תשובה לפני הבדיקה"); return; }
        boolean correct = word.validateAnswer(picked.getText().toString());
        if (!battle.submitAnswer(user.getUid(), correct, SystemClock.elapsedRealtime())) return;
        myTurnDone = true;
        repository.saveWordProgress(user.getUid(), word, correct);
        feedback.setText((correct ? "✓ נכון" : "הפירוש הנכון") + " · " + word.getDefinition());
        lockAnswers();
        saveScore();
    }
    private void lockAnswers() {
        check.setEnabled(false);
        for (int i = 0; i < options.getChildCount(); i++) {
            RadioButton choice = (RadioButton) options.getChildAt(i);
            choice.setEnabled(false);
            if (word.validateAnswer(choice.getText().toString())) choice.setText("✓ " + word.getDefinition());
        }
    }
    private void saveScore() {
        repository.saveBattle(battle);
        score.setText("הניקוד שלך " + battle.player1Score + " · יריב מדומה " + battle.player2Score);
    }
    private void results() {
        String winner = battle.finishBattle();
        boolean won = user.getUid().equals(winner);
        repository.saveBattle(battle);
        repository.saveBattleResult(user.getUid(), battle.player1Score, won);
        new StatisticsService(repository).updateStatistics(user.getUid());
        practicePage("תוצאות הקרב");
        heading(winner == null ? "תיקו" : won ? "ניצחתם!" : "היריב ניצח");
        tile("הניקוד שלך " + battle.player1Score + " · יריב מדומה " + battle.player2Score, 19);
        action("קרב נוסף", this::lobby);
        option("לוח דירוג מקומי", () -> go(LeaderboardActivity.class));
        option("חזרה לבית", this::finish);
    }
    @Override protected void onDestroy() { ui.removeCallbacksAndMessages(null); super.onDestroy(); }
}

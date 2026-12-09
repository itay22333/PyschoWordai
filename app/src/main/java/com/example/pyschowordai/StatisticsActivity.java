package com.example.pyschowordai;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

public final class StatisticsActivity extends BasePracticeActivity {
    private LinearLayout vocabulary;
    private String query = "";
    @Override protected void onResume() {
        super.onResume();
        if (!requireUser()) return;
        practicePage("אוצר מילים וסטטיסטיקה");
        heading("ההתקדמות שלך");
        StatisticsService service = new StatisticsService(repository);
        Statistics data = service.updateStatistics(user.getUid());
        tile("מילים שתורגלו: " + data.totalLearnedWords + " מתוך " + repository.getWords().size() +
                "\nמילים בשליטה: " + data.knownWords + "\nשיעור הצלחה: " + Math.round(data.successRate) + "%", 19);
        line("מילה נספרת בשליטה כאשר מועד החזרה הבא נקבע למרווח של שלושה ימים לפחות.");
        line("מילים שתורגלו לראשונה בששת השבועות האחרונים");
        int[] weeks = service.loadProgressHistory(user.getUid());
        add(new WeeklyProgressView(this, weeks), 14);
        line("השבוע האחרון מוצג בעמודה 6.");
        action("לתרגול מילים שממתינות לחזרה", () -> go(FlashcardActivity.class));
        heading("מאגר המילים");
        TextView count = line("");
        android.widget.EditText search = input("חיפוש מילה, פירוש או רמה", InputType.TYPE_CLASS_TEXT);
        vocabulary = new LinearLayout(this);
        vocabulary.setOrientation(LinearLayout.VERTICAL);
        add(vocabulary, 0);
        search.setText(query);
        filter(query, count);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int c, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int c) { query = s.toString(); filter(query, count); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
    private void filter(String value, TextView count) {
        String query = value.trim().toLowerCase(Locale.ROOT);
        vocabulary.removeAllViews();
        int matches = 0;
        for (Word word : repository.getWords()) {
            if (!(word.getWordDetails() + " " + word.difficultyLevel).toLowerCase(Locale.ROOT).contains(query)) continue;
            matches++;
            JSONObject review = repository.wordProgress(user.getUid(), word);
            long next = review.optLong("nextReviewDate");
            String status = next == 0 ? "חדשה" : next <= System.currentTimeMillis() ? "ממתינה לחזרה" :
                    "חזרה ב־" + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT,
                            Locale.forLanguageTag("he-IL")).format(new Date(next));
            TextView row = text(word.getWordDetails() + "\n" + word.difficultyLevel + " · " + status, 16, INK);
            row.setPadding(dp(14), dp(11), dp(14), dp(11));
            row.setBackground(rounded(android.graphics.Color.WHITE, 13));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(8);
            vocabulary.addView(row, params);
        }
        count.setText(matches == 0 ? "לא נמצאו מילים" : matches + " מילים");
    }
}

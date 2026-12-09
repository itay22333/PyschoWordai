package com.example.pyschowordai;

import android.os.Build;
import android.os.Bundle;
import android.content.pm.PackageManager;

public final class HomeActivity extends ScreenActivity {
    @Override protected void onResume() {
        super.onResume();
        if (!requireUser()) return;
        StudyPlanJob.schedule(this);
        page();
        heading("📖  PsychoWord AI");
        line("שלום, " + user.getFullName());
        String uid = user.getUid();
        Statistics statistics = new StatisticsService(repository).updateStatistics(uid);
        int words = repository.getWords().size();
        int percent = 100 * statistics.totalLearnedWords / words;
        tile(percent + "% מהמאגר תורגלו · " + repository.getDueWords(uid).size() + " מילים זמינות לתרגול", 16);
        progress(statistics.totalLearnedWords, words);
        String plan = repository.studyPlan(uid);
        if (!plan.isEmpty()) tile("המלצות מתוכנית הלימוד האחרונה\n" + plan, 16);
        action("▤  תרגול כרטיסיות", () -> go(FlashcardActivity.class));
        option("◉  שיחת תרגול", () -> go(ChatActivity.class));
        option("⚔  קרבות מילים", () -> go(BattleActivity.class));
        option("▥  אוצר מילים וסטטיסטיקה", () -> go(StatisticsActivity.class));
        option("לוח דירוג מקומי", () -> go(LeaderboardActivity.class));
        boolean enabled = repository.remindersEnabled(uid);
        option(enabled ? "כיבוי תזכורת יומית" : "הפעלת תזכורת יומית ב־19:00", () -> {
            if (!enabled && Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9);
            } else toggleReminder(!enabled);
        });
        option("התנתקות", () -> {
            ReminderReceiver.schedule(this, false);
            repository.logout();
            finish();
        });
        if (enabled) ReminderReceiver.schedule(this, true);
    }
    private void toggleReminder(boolean enabled) {
        repository.setRemindersEnabled(user.getUid(), enabled);
        ReminderReceiver.schedule(this, enabled);
        recreate();
    }
    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == 9 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED)
            toggleReminder(true);
    }
}

package com.example.pyschowordai;

import android.os.Bundle;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import org.json.JSONArray;
import org.json.JSONException;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public final class FlashcardActivity extends BasePracticeActivity {
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService network = Executors.newSingleThreadExecutor();
    private String geminiKey;
    private FlashcardSession session;
    private Word word;
    private List<String> choices;
    private final List<Button> choiceButtons = new ArrayList<>();
    private boolean revealed, answered, correct;
    private int aidVersion;
    private SpacedRepetition nextReview;
    private final Runnable advance = () -> {
        session.loadNextWord();
        if (session.current() == null) {
            session.finishSession();
            Toast.makeText(this, "סיימתם את התרגול", Toast.LENGTH_SHORT).show();
            finish();
        } else newCard();
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (requireUser()) setupSession();
    }
    private void setupSession() {
        practicePage("תרגול כרטיסיות");
        heading("בחירת רמת קושי");
        line("כאן מופיעות מילים חדשות ומילים שמועד החזרה שלהן הגיע.");
        for (String level : new String[]{"כל הרמות", "בסיסית", "בינונית", "מתקדמת"})
            option(level, () -> {
                session = new FlashcardSession(repository);
                session.startSession(user.getUid(), level);
                if (session.size() == 0) {
                    Toast.makeText(this, "אין כרגע מילים שממתינות לחזרה ברמה זו", Toast.LENGTH_LONG).show();
                    return;
                }
                newCard();
            });
    }
    private void newCard() {
        word = session.current();
        choices = FlashcardSession.options(word, repository.getWords());
        revealed = false;
        answered = false;
        aidVersion = 0;
        render();
    }
    private void render() {
        practicePage("תרגול כרטיסיות");
        line("כרטיסייה " + Math.min(session.position() + 1, session.size()) + " מתוך " + session.size());
        progress(session.position() + (answered ? 1 : 0), session.size());
        tile(word.getWordText(), 36);
        option("השמעת המילה", () -> pronounce(word));
        choiceButtons.clear();
        if (answered || revealed) {
            if (answered) {
                line((correct ? "✓ נכון" : "הפירוש הנכון מוצג כאן") + " · החזרה הבאה " +
                        (nextReview.intervalDays == 0 ? "בעוד 10 דקות" : "בעוד " + nextReview.intervalDays + " ימים"));
            }
            tile(session.revealAnswer(), 19);
            TextView memory = line(repository.memoryAid(user.getUid(), word));
            JSONArray saved = repository.geminiMemoryAids(user.getUid(), word);
            if (saved != null) option("עזרי Gemini שמורים", () -> chooseAid(saved, memory));
            Button[] generate = new Button[1];
            generate[0] = option("יצירת עזרי זיכרון עם Gemini", () -> requestGemini(memory, generate[0]));
            option("עזר זיכרון נוסף", () -> {
                ui.removeCallbacks(advance);
                String aid = new AIChatService(repository).generateMemoryAid(word, aidVersion++);
                memory.setText(aid);
                repository.saveMemoryAid(user.getUid(), word, aid);
            });
            if (answered) action("המשך", () -> { ui.removeCallbacks(advance); advance.run(); });
            else {
                action("ידעתי", () -> submit(true, null));
                option("התקשיתי", () -> submit(false, null));
            }
        } else {
            line("בחרו את הפירוש או נסו להיזכר בו לפני החשיפה.");
            for (String choice : choices)
                choiceButtons.add(option(choice, () -> submit(word.validateAnswer(choice), choice)));
            option("חשיפת הפירוש ומשפט דוגמה", () -> { revealed = true; render(); });
        }
    }
    private void requestGemini(TextView memory, Button generate) {
        ui.removeCallbacks(advance);
        if (geminiKey != null) {
            generateWithGemini(memory, generate);
            return;
        }
        EditText key = new EditText(this);
        key.setSingleLine(true);
        key.setHint("מפתח Gemini API");
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("חיבור ל־Gemini")
                .setMessage("המפתח יישמר בזיכרון במהלך התרגול. הבקשה כוללת את המילה, פירושה ומשפט הדוגמה.")
                .setView(key).setNegativeButton("ביטול", null).setPositiveButton("יצירה", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String value = key.getText().toString().trim();
            if (value.isEmpty()) { key.setError("הזינו מפתח"); return; }
            geminiKey = value;
            key.setText("");
            dialog.dismiss();
            generateWithGemini(memory, generate);
        }));
        dialog.show();
    }
    private void generateWithGemini(TextView memory, Button generate) {
        Word target = word;
        String key = geminiKey;
        generate.setEnabled(false);
        memory.setText("מכין עזרי זיכרון…");
        network.execute(() -> {
            try {
                JSONArray aids = new GeminiMemoryAidClient().generate(target, key);
                repository.saveGeminiMemoryAids(user.getUid(), target, aids);
                ui.post(() -> {
                    if (isDestroyed() || isFinishing() || target != word || !memory.isAttachedToWindow()) return;
                    generate.setEnabled(true);
                    chooseAid(aids, memory);
                });
            } catch (IOException | JSONException e) {
                ui.post(() -> {
                    if (isDestroyed() || isFinishing() || target != word || !memory.isAttachedToWindow()) return;
                    geminiKey = null;
                    generate.setEnabled(true);
                    memory.setText("Gemini לא החזיר עזר תקין. אפשר לנסות שוב או להשתמש בעזר המקומי.");
                });
            }
        });
    }
    private void chooseAid(JSONArray aids, TextView memory) {
        memory.setText(GeminiMemoryAidClient.LABELS[0] + " · " + aids.optString(0));
        new AlertDialog.Builder(this).setTitle("בחירת עזר זיכרון")
                .setItems(GeminiMemoryAidClient.LABELS, (dialog, index) -> {
                    String aid = GeminiMemoryAidClient.LABELS[index] + " · " + aids.optString(index);
                    repository.saveMemoryAid(user.getUid(), word, aid);
                    memory.setText(aid);
                }).show();
    }
    private void submit(boolean knew, String selected) {
        if (answered) return;
        correct = knew;
        nextReview = session.submitAnswer(knew);
        answered = true;
        if (selected == null) { render(); return; }
        for (int i = 0; i < choices.size(); i++) {
            Button button = choiceButtons.get(i);
            String choice = choices.get(i);
            button.setEnabled(false);
            if (word.validateAnswer(choice)) {
                button.setText("✓ " + choice);
                paint(button, 0xffd2f1de, 0xff174b34);
            } else if (choice.equals(selected)) paint(button, 0xffffdbe1, 0xff73172b);
        }
        line(correct ? "✓ נכון · עוברים לכרטיסייה הבאה" : "כדאי לחזור על המילה בעוד 10 דקות");
        option("פירוש, דוגמה ועזר זיכרון", () -> { ui.removeCallbacks(advance); render(); });
        ui.postDelayed(advance, correct ? 2300 : 5500);
    }
    @Override protected void onStop() {
        super.onStop();
        if (answered && !isFinishing()) {
            ui.removeCallbacks(advance);
            render();
        }
    }
    @Override protected void onDestroy() { network.shutdownNow(); ui.removeCallbacksAndMessages(null); super.onDestroy(); }
}

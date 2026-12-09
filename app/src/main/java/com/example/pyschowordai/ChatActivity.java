package com.example.pyschowordai;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import java.util.ArrayList;

public final class ChatActivity extends BasePracticeActivity {
    private AIChatService coach;
    private EditText message;
    private String draft = "";
    private boolean expanded;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!requireUser()) return;
        coach = new AIChatService(repository);
        coach.startConversation(user.getUid());
        if (state != null) { draft = state.getString("draft", ""); expanded = state.getBoolean("expanded"); }
        render();
    }
    private void render() {
        practicePage("שיחת תרגול");
        heading("מוכנים לתרגל?");
        line("משוב מקומי של האבטיפוס על שילוב מילות המטרה");
        Word word = coach.target();
        tile("כתבו משפט עם " + word.getWordText() + "\n" + word.getDefinition(), 19);
        JSONArray messages = coach.history();
        if (messages.length() > 2)
            option(expanded ? "הצגת ההודעות האחרונות" : "הצגת היסטוריית השיחה", () -> {
                draft = message.getText().toString();
                expanded = !expanded;
                render();
            });
        int start = expanded ? 0 : Math.max(0, messages.length() - 2);
        for (int i = start; i < messages.length(); i++) {
            TextView bubble = tile((i % 2 == 0 ? "אני\n" : "משוב\n") + messages.optString(i), 16);
            if (i % 2 == 1) bubble.setBackground(rounded(0xffe0e9ff, 16));
        }
        message = input("כתבו משפט לתרגול", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        message.setText(draft);
        action("שליחה", () -> {
            String value = message.getText().toString().trim();
            if (value.isEmpty()) { message.setError("כתבו הודעה לפני השליחה"); return; }
            coach.sendMessage(value);
            draft = "";
            expanded = false;
            render();
        });
        option("🎙  הכתבת משפט", () -> {
            Intent speech = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            speech.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            speech.putExtra(RecognizerIntent.EXTRA_LANGUAGE, word.getWordText().matches(".*[א-ת].*") ? "he-IL" : "en-US");
            try { startActivityForResult(speech, 11); }
            catch (ActivityNotFoundException e) { Toast.makeText(this, "אין שירות הכתבה זמין במכשיר", Toast.LENGTH_SHORT).show(); }
        });
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 11 || result != RESULT_OK || data == null || message == null) return;
        ArrayList<String> matches = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (matches != null && !matches.isEmpty()) message.setText(matches.get(0));
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (message != null) state.putString("draft", message.getText().toString());
        state.putBoolean("expanded", expanded);
    }
}

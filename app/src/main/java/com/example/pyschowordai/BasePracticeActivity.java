package com.example.pyschowordai;

import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Toolbar;
import android.widget.Toast;
import java.util.Locale;

public abstract class BasePracticeActivity extends ScreenActivity {
    protected Toolbar topAppBar;
    private TextToSpeech voice;
    private boolean voiceReady;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (user != null)
            voice = new TextToSpeech(this, status -> voiceReady = status == TextToSpeech.SUCCESS);
    }
    protected void setupTopNavigation() {
        topAppBar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        topAppBar.setNavigationContentDescription("חזרה");
        topAppBar.setNavigationOnClickListener(view -> finish());
    }
    protected void practicePage(String title) {
        shell();
        topAppBar = new Toolbar(this);
        topAppBar.setBackgroundColor(Color.WHITE);
        topAppBar.setTitleTextColor(INK);
        topAppBar.setTitle(title);
        setupTopNavigation();
        addHeader(topAppBar);
        body();
    }
    protected void pronounce(Word word) {
        String phrase = word.getWordText();
        Locale language = phrase.matches(".*[א-ת].*") ? Locale.forLanguageTag("he-IL") : Locale.US;
        if (!voiceReady || voice.setLanguage(language) < TextToSpeech.LANG_AVAILABLE) {
            Toast.makeText(this, "הגייה אינה זמינה בשפה זו במכשיר", Toast.LENGTH_SHORT).show();
            return;
        }
        voice.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, word.wordId);
    }
    @Override protected void onDestroy() {
        if (voice != null) voice.shutdown();
        super.onDestroy();
    }
}

package com.example.pyschowordai;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public final class FlashcardSession {
    private final FirebaseRepository repository;
    private List<Word> queue = Collections.emptyList();
    private String uid;
    private int index;
    private boolean answered;

    public FlashcardSession(FirebaseRepository repository) { this.repository = repository; }
    public void startSession(String userId, String level) {
        uid = userId;
        queue = new ArrayList<>(repository.getDueWords(uid));
        if (!level.equals("כל הרמות")) queue.removeIf(word -> !level.equals(word.difficultyLevel));
        index = 0;
        answered = false;
    }
    public Word current() { return index < queue.size() ? queue.get(index) : null; }
    public String revealAnswer() { return current().getWordDetails(); }
    public int position() { return index; }
    public int size() { return queue.size(); }
    public SpacedRepetition submitAnswer(boolean knewWord) {
        if (answered || current() == null) return null;
        SpacedRepetition next = repository.saveWordProgress(uid, current(), knewWord);
        answered = true;
        return next;
    }
    public Word loadNextWord() {
        if (answered) index++;
        answered = false;
        return current();
    }
    public void finishSession() { new StatisticsService(repository).updateStatistics(uid); }

    static List<String> options(Word word, List<Word> words) {
        List<String> options = new ArrayList<>();
        for (Word other : words)
            if (!other.wordId.equals(word.wordId) && !options.contains(other.getDefinition())) options.add(other.getDefinition());
        Collections.shuffle(options);
        List<String> choices = new ArrayList<>(options.subList(0, Math.min(3, options.size())));
        choices.add(word.getDefinition());
        Collections.shuffle(choices);
        return choices;
    }
}

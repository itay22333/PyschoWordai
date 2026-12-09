package com.example.pyschowordai;
public final class Word {
    public final String wordId, difficultyLevel;
    private final String wordText, definition, exampleSentence, memoryCue;
    public Word(String id, String text, String definition, String level, String example, String cue) {
        wordId = id;
        wordText = text;
        this.definition = definition;
        difficultyLevel = level;
        exampleSentence = example;
        memoryCue = cue;
    }
    public String getWordText() { return wordText; }
    public String getDefinition() { return definition; }
    public String getExampleSentence() { return exampleSentence; }
    public String getMemoryCue() { return memoryCue; }
    public String getWordDetails() { return wordText + " · " + definition + "\n" + exampleSentence; }
    public boolean validateAnswer(String guess) { return guess != null && definition.equals(guess.trim()); }
}

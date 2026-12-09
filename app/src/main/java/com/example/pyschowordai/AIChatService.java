package com.example.pyschowordai;

import org.json.JSONArray;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class AIChatService {
    private final FirebaseRepository repository;
    private String uid;
    private JSONArray history;
    private int turn;
    public AIChatService(FirebaseRepository repository) { this.repository = repository; }
    public String startConversation(String userId) {
        uid = userId;
        history = repository.conversation(uid);
        turn = repository.conversationTurn(uid);
        return UUID.randomUUID().toString();
    }
    public JSONArray history() { return history; }
    public Word target() { return repository.getWords().get(turn % repository.getWords().size()); }

    private boolean uses(Word word, String message) {
        return Pattern.compile("(?<![\\p{L}])" + Pattern.quote(word.getWordText()) + "(?![\\p{L}])",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(message).find();
    }
    public List<Word> analyzeWordUsage(String message) {
        List<Word> found = new ArrayList<>();
        for (Word word : repository.getWords()) if (uses(word, message)) found.add(word);
        return found;
    }
    public String getAIResponse(String message) {
        Word word = target();
        if (!uses(word, message)) return "נסו לשלב את " + word.getWordText() + ". דוגמה לשימוש:\n" + word.getExampleSentence();
        if (message.trim().split("\\s+").length < 3) return "מצאתם את מילת המטרה. עכשיו נסו לכתוב משפט שלם.\n" + word.getExampleSentence();
        turn++;
        return "שילבתם את " + word.getWordText() + ". השוו את ההקשר שלכם לדוגמה:\n" +
                word.getExampleSentence() + "\n\nמילה חדשה לתרגול: " + target().getWordText();
    }
    public String sendMessage(String message) {
        if (message.trim().isEmpty()) throw new IllegalArgumentException("Empty message");
        int previousTurn = turn;
        Word practiced = target();
        String reply = getAIResponse(message);
        if (turn != previousTurn) repository.saveWordProgress(uid, practiced, true);
        history.put(message.trim()).put(reply);
        saveConversation();
        return reply;
    }
    public void saveConversation() { repository.saveConversation(uid, history, turn); }
    public String generateMemoryAid(Word word, int version) {
        switch (Math.floorMod(version, 3)) {
            case 0: return "אסוציאציה · " + word.getMemoryCue();
            case 1: return "סיפור קצר · " + word.getMemoryCue() + " בסוף הסצנה אחד המשתתפים אומר: ״" +
                    word.getWordText() + " — " + word.getDefinition() + "״.";
            default: return "קומיקס · פריים 1: " + word.getMemoryCue() + " פריים 2: הוסיפו בועת דיבור עם המשפט ״" +
                    word.getExampleSentence() + "״.";
        }
    }
}

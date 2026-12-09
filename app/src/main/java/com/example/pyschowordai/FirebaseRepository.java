package com.example.pyschowordai;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import android.util.Base64;

/** Data boundary for the prototype. The active implementation stores data in SQLite on this device. */
public final class FirebaseRepository {
    private static final Map<String, Battle> BATTLES = new java.util.LinkedHashMap<String, Battle>() {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Battle> eldest) { return size() > 16; }
    };
    private final LearningDatabase store;

    public FirebaseRepository(Context context) {
        store = LearningDatabase.open(context);
    }
    private JSONObject read(String key) {
        try { return new JSONObject(store.get(key, "{}")); }
        catch (JSONException e) { throw new IllegalStateException(e); }
    }
    private static JSONObject fields(Object... entries) {
        JSONObject result = new JSONObject();
        try {
            for (int i = 0; i < entries.length; i += 2) result.put((String) entries[i], entries[i + 1]);
        } catch (JSONException e) { throw new IllegalArgumentException(e); }
        return result;
    }
    private void save(String key, JSONObject data) { store.put(key, data.toString()); }
    private String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    public Users register(String name, String email, String password) {
        email = normalize(email);
        String key = "account/" + email;
        if (store.contains(key)) return null;
        Users user = new Users(UUID.randomUUID().toString(), name.trim(), email, System.currentTimeMillis());
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String credentials = fields("uid", user.getUid(), "salt", encode(salt),
                "hash", encode(hash(password, salt))).toString();
        store.transaction(() -> {
            store.put(key, credentials);
            saveUser(user);
            store.put("session", user.getUid());
        });
        return user;
    }
    private static String encode(byte[] data) { return Base64.encodeToString(data, Base64.NO_WRAP); }
    private static byte[] hash(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded(); }
        catch (GeneralSecurityException e) { throw new IllegalStateException(e); }
        finally { spec.clearPassword(); }
    }
    public Users login(String email, String password) {
        JSONObject data = read("account/" + normalize(email));
        if (!data.has("uid")) return null;
        byte[] salt = Base64.decode(data.optString("salt"), Base64.NO_WRAP);
        byte[] expected = Base64.decode(data.optString("hash"), Base64.NO_WRAP);
        if (!MessageDigest.isEqual(expected, hash(password, salt))) return null;
        Users user = getUser(data.optString("uid"));
        if (user != null) store.put("session", user.getUid());
        return user;
    }
    public Users currentUser() { return getUser(store.get("session", "")); }
    public void logout() { store.remove("session"); }
    private JSONObject profile(Users user) {
        return fields("fullName", user.getFullName(), "email", user.getEmail(), "createdAt", user.getCreatedAt());
    }
    public void saveUser(Users user) { save("users/" + user.getUid(), profile(user)); }
    public Users getUser(String uid) {
        JSONObject data = read("users/" + uid);
        return data.has("email") ? new Users(uid, data.optString("fullName"), data.optString("email"),
                data.optLong("createdAt")) : null;
    }
    public List<Word> getWords() { return WordBank.WORDS; }
    private String reviewKey(String uid, Word word) { return "spacedRepetition/" + uid + "_" + word.wordId; }
    public JSONObject wordProgress(String uid, Word word) { return read(reviewKey(uid, word)); }
    public List<Word> getDueWords(String uid) {
        long now = System.currentTimeMillis();
        List<Word> due = new ArrayList<>();
        for (Word word : getWords()) if (wordProgress(uid, word).optLong("nextReviewDate") <= now) due.add(word);
        due.sort(Comparator.comparingLong(word -> {
            long next = wordProgress(uid, word).optLong("nextReviewDate");
            return next == 0 ? Long.MAX_VALUE : next;
        }));
        return due;
    }
    public SpacedRepetition saveWordProgress(String uid, Word word, boolean correct) {
        JSONObject old = wordProgress(uid, word);
        SpacedRepetition next = new SpacedRepetition(uid, word.wordId, old.optInt("intervalDays"),
                old.optLong("nextReviewDate"), old.optDouble("easeFactor", word.difficultyLevel.equals("מתקדמת") ? 1.6 : 2.0));
        next.calculateNextReview(correct);
        save(reviewKey(uid, word), fields("intervalDays", next.intervalDays, "nextReviewDate", next.nextReviewDate,
                "easeFactor", next.easeFactor, "firstSeen", old.optLong("firstSeen", System.currentTimeMillis()),
                "total", old.optInt("total") + 1, "correct", old.optInt("correct") + (correct ? 1 : 0)));
        return next;
    }
    public void saveBattle(Battle battle) { BATTLES.put(battle.battleId, battle); }
    public Battle getBattle(String battleId) { return BATTLES.get(battleId); }
    public void saveBattleResult(String uid, int score, boolean won) {
        JSONObject old = read("ranking/" + uid);
        save("ranking/" + uid, fields("points", old.optInt("points") + score,
                "wins", old.optInt("wins") + (won ? 1 : 0)));
    }
    public List<Users> leaderboard() {
        List<Users> users = new ArrayList<>();
        for (String key : store.keys("ranking")) {
            if (key.startsWith("ranking/")) {
                Users user = getUser(key.substring("ranking/".length()));
                if (user != null) users.add(user);
            }
        }
        users.sort(Comparator.comparingInt((Users user) -> rankingPoints(user.getUid())).reversed()
                .thenComparing(Users::getFullName).thenComparing(Users::getUid));
        return users;
    }
    public int rankingPoints(String uid) { return read("ranking/" + uid).optInt("points"); }
    public void updateStatistics(String uid, Map<String, Object> data) {
        save("statistics/" + uid, new JSONObject(data));
    }
    public JSONArray conversation(String uid) {
        JSONArray messages = read("conversation/" + uid).optJSONArray("messages");
        return messages == null ? new JSONArray() : messages;
    }
    public int conversationTurn(String uid) { return read("conversation/" + uid).optInt("turn"); }
    public void saveConversation(String uid, JSONArray messages, int turn) {
        save("conversation/" + uid, fields("messages", messages, "turn", turn));
    }
    public void saveMemoryAid(String uid, Word word, String aid) {
        store.put("memory/" + uid + "/" + word.wordId, aid);
    }
    public String memoryAid(String uid, Word word) { return store.get("memory/" + uid + "/" + word.wordId, ""); }
    public void saveGeminiMemoryAids(String uid, Word word, JSONArray aids) {
        save("geminiMemory/" + uid + "/" + word.wordId, fields("aids", aids));
    }
    public JSONArray geminiMemoryAids(String uid, Word word) {
        return read("geminiMemory/" + uid + "/" + word.wordId).optJSONArray("aids");
    }
    public void saveStudyPlan(String uid, List<String> words) {
        save("studyPlan/" + uid, fields("words", new JSONArray(words), "createdAt", System.currentTimeMillis()));
    }
    public String studyPlan(String uid) {
        JSONObject plan = read("studyPlan/" + uid);
        if (System.currentTimeMillis() - plan.optLong("createdAt") > SpacedRepetition.DAY) return "";
        JSONArray words = plan.optJSONArray("words");
        if (words == null || words.length() == 0) return "";
        List<String> names = new ArrayList<>();
        for (int i = 0; i < words.length(); i++) names.add(words.optString(i));
        return android.text.TextUtils.join(" · ", names);
    }
    public boolean remindersEnabled(String uid) { return Boolean.parseBoolean(store.get("reminder/" + uid, "false")); }
    public void setRemindersEnabled(String uid, boolean enabled) {
        store.put("reminder/" + uid, Boolean.toString(enabled));
    }
}

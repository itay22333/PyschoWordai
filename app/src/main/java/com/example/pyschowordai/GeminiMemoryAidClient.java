package com.example.pyschowordai;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;

final class GeminiMemoryAidClient {
    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/" +
            "gemini-3.5-flash-lite:generateContent";
    private static final String[] FIELDS = {"association", "story", "comic"};
    static final String[] LABELS = {"אסוציאציה", "סיפור קצר", "תיאור קומיקס"};

    JSONArray generate(Word word, String key) throws IOException, JSONException {
        HttpsURLConnection call = (HttpsURLConnection) new URL(URL).openConnection();
        try {
            call.setRequestMethod("POST");
            call.setInstanceFollowRedirects(false);
            call.setConnectTimeout(10_000);
            call.setReadTimeout(20_000);
            call.setDoOutput(true);
            call.setRequestProperty("Content-Type", "application/json");
            call.setRequestProperty("x-goog-api-key", key);
            byte[] request = request(word).toString().getBytes(StandardCharsets.UTF_8);
            call.setFixedLengthStreamingMode(request.length);
            try (OutputStream output = call.getOutputStream()) { output.write(request); }
            int status = call.getResponseCode();
            if (status != 200) throw new IOException("Gemini HTTP " + status);
            try (InputStream input = call.getInputStream()) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] chunk = new byte[4096];
                int length;
                while ((length = input.read(chunk)) != -1) {
                    if (buffer.size() + length > 65_536) throw new IOException("Response too large");
                    buffer.write(chunk, 0, length);
                }
                return parse(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
            }
        } finally { call.disconnect(); }
    }
    static JSONObject request(Word word) throws JSONException {
        JSONObject properties = new JSONObject();
        for (String name : FIELDS) properties.put(name, new JSONObject().put("type", "string"));
        JSONObject schema = new JSONObject().put("type", "object").put("properties", properties)
                .put("required", new JSONArray(FIELDS));
        String prompt = "צור שלושה עזרי זיכרון בעברית לתלמיד פסיכומטרי: אסוציאציה, סיפור קצר ותיאור קומיקס. " +
                "שמור על הפירוש המקורי והגבל כל עזר לשני משפטים. המילה: " + word.getWordText() +
                ". הפירוש: " + word.getDefinition() + ". דוגמה: " + word.getExampleSentence();
        return new JSONObject()
                .put("contents", new JSONArray().put(new JSONObject().put("parts",
                        new JSONArray().put(new JSONObject().put("text", prompt)))))
                .put("generationConfig", new JSONObject().put("responseMimeType", "application/json")
                        .put("responseJsonSchema", schema));
    }
    static JSONArray parse(String response) throws JSONException {
        JSONObject candidate = new JSONObject(response).getJSONArray("candidates").getJSONObject(0);
        if (!"STOP".equals(candidate.optString("finishReason"))) throw new JSONException("Incomplete response");
        JSONArray parts = candidate.getJSONObject("content").getJSONArray("parts");
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.getJSONObject(i);
            if (!part.optBoolean("thought")) text.append(part.optString("text"));
        }
        JSONObject result = new JSONObject(text.toString());
        JSONArray aids = new JSONArray();
        for (String name : FIELDS) {
            Object raw = result.get(name);
            if (!(raw instanceof String)) throw new JSONException("Invalid " + name);
            String aid = ((String) raw).trim();
            if (aid.isEmpty() || aid.length() > 450) throw new JSONException("Invalid " + name);
            aids.put(aid);
        }
        return aids;
    }
}

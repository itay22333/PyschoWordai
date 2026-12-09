package com.example.pyschowordai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class LearningDatabase extends SQLiteOpenHelper {
    private static LearningDatabase instance;
    private static final String MIGRATED = "internal/migrated";

    static synchronized LearningDatabase open(Context context) {
        if (instance == null) {
            LearningDatabase database = new LearningDatabase(context.getApplicationContext());
            database.migrate(context.getSharedPreferences("psychoword_prototype", Context.MODE_PRIVATE).getAll());
            instance = database;
        }
        return instance;
    }
    private LearningDatabase(Context context) { super(context, "learning.db", null, 1); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE learning_records (namespace TEXT NOT NULL, record_key TEXT NOT NULL, " +
                "payload TEXT NOT NULL, PRIMARY KEY(namespace, record_key))");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Missing database migration from " + oldVersion);
    }
    private String[] address(String key) {
        int slash = key.indexOf('/');
        return slash == -1 ? new String[]{"settings", key} : new String[]{key.substring(0, slash), key.substring(slash + 1)};
    }
    String get(String key, String fallback) {
        try (Cursor row = getReadableDatabase().query("learning_records", new String[]{"payload"},
                "namespace=? AND record_key=?", address(key), null, null, null)) {
            return row.moveToFirst() ? row.getString(0) : fallback;
        }
    }
    boolean contains(String key) { return get(key, null) != null; }

    Set<String> keys(String namespace) {
        Set<String> keys = new HashSet<>();
        try (Cursor rows = getReadableDatabase().query("learning_records", new String[]{"record_key"},
                "namespace=?", new String[]{namespace}, null, null, null)) {
            while (rows.moveToNext()) keys.add(namespace + "/" + rows.getString(0));
        }
        return keys;
    }
    void put(String key, String value) {
        String[] location = address(key);
        ContentValues values = new ContentValues();
        values.put("namespace", location[0]);
        values.put("record_key", location[1]);
        values.put("payload", value);
        getWritableDatabase().insertWithOnConflict("learning_records", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }
    void remove(String key) {
        getWritableDatabase().delete("learning_records", "namespace=? AND record_key=?", address(key));
    }
    void transaction(Runnable write) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            write.run();
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }
    private void migrate(Map<String, ?> legacy) {
        if (contains(MIGRATED)) return;
        transaction(() -> {
            for (Map.Entry<String, ?> entry : legacy.entrySet()) put(entry.getKey(), String.valueOf(entry.getValue()));
            put(MIGRATED, "true");
        });
    }
}

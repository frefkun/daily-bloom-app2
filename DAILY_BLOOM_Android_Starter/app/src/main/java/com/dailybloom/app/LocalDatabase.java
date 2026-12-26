package com.dailybloom.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Local persistence foundation.
 * The current app state is migrated from SharedPreferences JSON on first read.
 * Existing JSON remains in SharedPreferences as a compatibility/fallback copy.
 */
public final class LocalDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "daily_bloom.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_STATE = "app_state";
    private static final String KEY_ID = "id";
    private static final String KEY_PAYLOAD = "payload";

    public LocalDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_STATE + " (" +
                KEY_ID + " INTEGER PRIMARY KEY CHECK(" + KEY_ID + "=1), " +
                KEY_PAYLOAD + " TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Future schema changes must use additive migrations to preserve local data.
    }

    public synchronized String readState() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_STATE, new String[]{KEY_PAYLOAD},
                KEY_ID + "=?", new String[]{"1"}, null, null, null)) {
            return cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    public synchronized boolean writeState(String payload) {
        if (payload == null) return false;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ID, 1);
        values.put(KEY_PAYLOAD, payload);
        return db.insertWithOnConflict(TABLE_STATE, null, values,
                SQLiteDatabase.CONFLICT_REPLACE) != -1;
    }
}

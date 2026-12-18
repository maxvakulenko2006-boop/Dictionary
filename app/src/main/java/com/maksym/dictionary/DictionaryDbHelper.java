package com.maksym.dictionary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DictionaryDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "dictionary.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_WORDS = "words";
    public static final String COL_ID = "_id";
    public static final String COL_WORD = "word";
    public static final String COL_TRANSLATION = "translation";
    public static final String COL_LANGUAGE = "language";
    public static final String COL_EXAMPLE = "example";
    public static final String COL_CREATED = "created_at";

    public DictionaryDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_WORDS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_WORD + " TEXT NOT NULL, "
                + COL_TRANSLATION + " TEXT NOT NULL, "
                + COL_LANGUAGE + " TEXT, "
                + COL_EXAMPLE + " TEXT, "
                + COL_CREATED + " INTEGER)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORDS);
        onCreate(db);
    }

    public long insertWord(Word w) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = toContentValues(w);
        cv.put(COL_CREATED, System.currentTimeMillis());
        return db.insert(TABLE_WORDS, null, cv);
    }

    public int updateWord(Word w) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_WORDS, toContentValues(w),
                COL_ID + " = ?", new String[]{String.valueOf(w.getId())});
    }

    public int deleteWord(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_WORDS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public Word getWord(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_WORDS, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Word w = null;
        if (c.moveToFirst()) {
            w = fromCursor(c);
        }
        c.close();
        return w;
    }

    public List<Word> getWords(String query) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = null;
        String[] args = null;
        if (query != null && !query.trim().isEmpty()) {
            selection = COL_WORD + " LIKE ? OR " + COL_TRANSLATION + " LIKE ?";
            String pattern = "%" + query.trim() + "%";
            args = new String[]{pattern, pattern};
        }
        Cursor c = db.query(TABLE_WORDS, null, selection, args,
                null, null, COL_WORD + " COLLATE NOCASE ASC");
        List<Word> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    private ContentValues toContentValues(Word w) {
        ContentValues cv = new ContentValues();
        cv.put(COL_WORD, w.getWord());
        cv.put(COL_TRANSLATION, w.getTranslation());
        cv.put(COL_LANGUAGE, w.getLanguage());
        cv.put(COL_EXAMPLE, w.getExample());
        return cv;
    }

    private Word fromCursor(Cursor c) {
        return new Word(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_WORD)),
                c.getString(c.getColumnIndexOrThrow(COL_TRANSLATION)),
                c.getString(c.getColumnIndexOrThrow(COL_LANGUAGE)),
                c.getString(c.getColumnIndexOrThrow(COL_EXAMPLE)),
                c.getLong(c.getColumnIndexOrThrow(COL_CREATED)));
    }
}
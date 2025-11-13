package com.example.ac_meowfactsapi_13_11_2025;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "CatFacts.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_FACTS = "facts";
    private static final String COL_ID = "id";
    private static final String COL_FACT = "fact";

    public DBHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_FACTS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_FACT + " TEXT NOT NULL" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FACTS);
        onCreate(db);
    }

    public long insertFact(String fact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FACT, fact);
        return db.insert(TABLE_FACTS, null, values);
    }

    public boolean updateFact(int id, String fact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FACT, fact);
        int rows = db.update(TABLE_FACTS, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteFact(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_FACTS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public ArrayList<CatFact> getAllFacts() {
        ArrayList<CatFact> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ID + ", " + COL_FACT + " FROM " + TABLE_FACTS + " ORDER BY " + COL_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                CatFact f = new CatFact();
                f.id = cursor.getInt(0);
                f.fact = cursor.getString(1);
                list.add(f);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public CatFact getFactById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ID + ", " + COL_FACT + " FROM " + TABLE_FACTS + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
        CatFact f = null;
        if (cursor.moveToFirst()) {
            f = new CatFact();
            f.id = cursor.getInt(0);
            f.fact = cursor.getString(1);
        }
        cursor.close();
        return f;
    }
}
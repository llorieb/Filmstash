package com.llorieb.filmstash;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "FilmStash.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE films (id INTEGER PRIMARY KEY AUTOINCREMENT, manufacturer TEXT, brand TEXT, iso INTEGER, format TEXT, expiry TEXT, stock INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS films");
        onCreate(db);
    }

    public void addFilm(Film film) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("manufacturer", film.getManufacturer());
        cv.put("brand", film.getBrand());
        cv.put("iso", film.getIso());
        cv.put("format", film.getFormat());
        cv.put("expiry", film.getExpiryDate());
        cv.put("stock", film.getStock());
        db.insert("films", null, cv);
    }

    public void updateStock(int id, int newStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("stock", newStock);
        db.update("films", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Film> getAllFilms() {
        List<Film> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM films ORDER BY manufacturer ASC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new Film(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3), c.getString(4), c.getString(5), c.getInt(6)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }
}
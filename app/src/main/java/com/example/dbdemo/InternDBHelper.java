package com.example.dbdemo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class InternDBHelper extends SQLiteOpenHelper {

    public static class Company {
        public final int id;
        public final String name;
        public final String address;

        public Company(int id, String name, String address) {
            this.id = id;
            this.name = name;
            this.address = address;
        }

        @NonNull
        @Override
        public String toString() {
            return id + ". " + name + " - " + address;
        }
    }


    public InternDBHelper(@Nullable Context context) {
        super(context, "Intern_DB", null , 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createCompanyTable = "CREATE TABLE company (id INTEGER, name TEXT,  address TEXT);";
        db.execSQL(createCompanyTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
    public long insertData(int id, String name, String address) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("name", name);
        v.put("address", address);
        return db.insert("company", null, v);
    }

    public long insertData(String name, String address) {
        SQLiteDatabase db = getWritableDatabase();
        int nextId = 1;
        try (Cursor cursor = db.rawQuery("SELECT COALESCE(MAX(id), 0) + 1 FROM company", null)) {
            if (cursor.moveToFirst()) {
                nextId = cursor.getInt(0);
            }
        }
        return insertData(nextId, name, address);
    }

    public String getAllData() {
        SQLiteDatabase db = getReadableDatabase();
        StringBuilder sb = new StringBuilder();
        try (Cursor cursor = db.rawQuery("SELECT id, name, address FROM company", null)) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String address = cursor.getString(2);
                sb.append(id).append(". ").append(name).append(" - ").append(address).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public List<Company> getAllCompanies() {
        SQLiteDatabase db = getReadableDatabase();
        List<Company> companies = new ArrayList<>();
        try (Cursor cursor = db.rawQuery("SELECT id, name, address FROM company ORDER BY id", null)) {
            while (cursor.moveToNext()) {
                companies.add(new Company(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2)
                ));
            }
        }
        return companies;
    }

    public int updateCompany(int id, String name, String address) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("address", address);
        return db.update("company", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteCompany(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("company", "id = ?", new String[]{String.valueOf(id)});
    }
}
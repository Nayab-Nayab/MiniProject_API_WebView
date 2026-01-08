package com.example.miniproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "api_data.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_POSTS = "posts";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_POSTS + "(" +
                "id INTEGER PRIMARY KEY," +
                "userId INTEGER," +
                "title TEXT," +
                "body TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POSTS);
        onCreate(db);
    }

    // Insert single post
    public void insertPost(Post post) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", post.getId());
        values.put("userId", post.getUserId());
        values.put("title", post.getTitle());
        values.put("body", post.getBody());
        db.insertWithOnConflict(TABLE_POSTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    // Delete all posts
    public void deleteAllPosts() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_POSTS, null, null);
        db.close();
    }

    // Get all posts
    public ArrayList<Post> getPosts() {
        ArrayList<Post> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_POSTS + " ORDER BY id ASC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndex("id"));
                int userId = cursor.getInt(cursor.getColumnIndex("userId"));
                String title = cursor.getString(cursor.getColumnIndex("title"));
                String body = cursor.getString(cursor.getColumnIndex("body"));

                list.add(new Post(id, userId, title, body));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}
package com.example.lostandfoundapp.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "lostandfound.db"
        private const val DATABASE_VERSION = 1

        // User table
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_UID = "uid"
        const val COLUMN_USER_NAME = "username"
        const val COLUMN_USER_EMAIL = "email"
        const val COLUMN_USER_PHONE = "phone"
        const val COLUMN_USER_PASSWORD = "password"

        // Posts table
        const val TABLE_POSTS = "posts"
        const val COLUMN_POST_ID = "id"
        const val COLUMN_POST_TITLE = "title"
        const val COLUMN_POST_DESCRIPTION = "description"
        const val COLUMN_POST_LOCATION = "location"
        const val COLUMN_POST_CATEGORY = "category"
        const val COLUMN_POST_STATUS = "status"
        const val COLUMN_POST_AUTHOR_ID = "authorId"
        const val COLUMN_POST_RECOVERED = "recovered"
        const val COLUMN_POST_TIMESTAMP = "timestamp"
        const val COLUMN_POST_IMAGE_URL = "imageUrl"
        const val COLUMN_POST_CONTACT = "contact"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUserTable = "CREATE TABLE $TABLE_USERS (" +
                "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_USER_UID TEXT, " +
                "$COLUMN_USER_NAME TEXT, " +
                "$COLUMN_USER_EMAIL TEXT, " +
                "$COLUMN_USER_PHONE TEXT, " +
                "$COLUMN_USER_PASSWORD TEXT)"
        db.execSQL(createUserTable)

        val createPostsTable = "CREATE TABLE $TABLE_POSTS (" +
                "$COLUMN_POST_ID TEXT PRIMARY KEY, " +
                "$COLUMN_POST_TITLE TEXT, " +
                "$COLUMN_POST_DESCRIPTION TEXT, " +
                "$COLUMN_POST_LOCATION TEXT, " +
                "$COLUMN_POST_CATEGORY TEXT, " +
                "$COLUMN_POST_STATUS TEXT, " +
                "$COLUMN_POST_AUTHOR_ID TEXT, " +
                "$COLUMN_POST_RECOVERED INTEGER, " +
                "$COLUMN_POST_TIMESTAMP INTEGER, " +
                "$COLUMN_POST_IMAGE_URL TEXT, " +
                "$COLUMN_POST_CONTACT TEXT)"
        db.execSQL(createPostsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_POSTS")
        onCreate(db)
    }
}

package com.example.persistenceapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "PersistenceDB.db"
        private const val DATABASE_VERSION = 1

        // Users table
        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"

        // Tasks table
        const val TABLE_TASKS = "tasks"
        const val COL_TASK_ID = "id"
        const val COL_TASK_TITLE = "title"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = ("CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USERNAME + " TEXT UNIQUE,"
                + COL_PASSWORD + " TEXT" + ")")
        
        val createTasksTable = ("CREATE TABLE " + TABLE_TASKS + "("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_TASK_TITLE + " TEXT" + ")")

        db.execSQL(createUsersTable)
        db.execSQL(createTasksTable)

        // Seed default credentials
        val values = ContentValues().apply {
            put(COL_USERNAME, "admin")
            put(COL_PASSWORD, "admin123")
        }
        db.insert(TABLE_USERS, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    // Insert new task
    fun addTask(title: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK_TITLE, title)
        }
        val result = db.insert(TABLE_TASKS, null, values)
        return result != -1L
    }

    // Get all tasks
    fun getAllTasks(): List<Pair<Int, String>> {
        val list = mutableListOf<Pair<Int, String>>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TASKS ORDER BY $COL_TASK_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE))
                list.add(Pair(id, title))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Delete a task
    fun deleteTask(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_TASKS, "$COL_TASK_ID=?", arrayOf(id.toString()))
        return result > 0
    }

    // Check if user exists in database
    fun checkUser(username: String, pword: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USERS WHERE $COL_USERNAME=? AND $COL_PASSWORD=?",
            arrayOf(username, pword)
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
}

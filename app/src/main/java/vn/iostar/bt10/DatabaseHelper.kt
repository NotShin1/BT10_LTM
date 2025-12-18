package vn.iostar.bt10

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ToDoList.db"
        private const val DATABASE_VERSION = 1

        // Bảng User
        const val TABLE_USER = "users"
        const val COL_USER_ID = "id"
        const val COL_USERNAME = "username"
        const val COL_PASSWORD = "password"

        // Bảng Task
        const val TABLE_TASK = "tasks"
        const val COL_TASK_ID = "id"
        const val COL_TASK_TITLE = "title"
        const val COL_TASK_DESC = "description"
        const val COL_TASK_USER_ID = "user_id"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Tạo bảng User
        val createUserTable = ("CREATE TABLE $TABLE_USER (" +
                "$COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COL_USERNAME TEXT," +
                "$COL_PASSWORD TEXT)")
        db?.execSQL(createUserTable)

        // Tạo bảng Task
        val createTaskTable = ("CREATE TABLE $TABLE_TASK (" +
                "$COL_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COL_TASK_TITLE TEXT," +
                "$COL_TASK_DESC TEXT," +
                "$COL_TASK_USER_ID INTEGER)")
        db?.execSQL(createTaskTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TASK")
        onCreate(db)
    }

    // --- CHỨC NĂNG USER (Đăng ký/Đăng nhập) ---

    fun registerUser(user: String, pass: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_USERNAME, user)
        values.put(COL_PASSWORD, pass)
        return db.insert(TABLE_USER, null, values)
    }

    fun checkLogin(user: String, pass: String): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USER WHERE $COL_USERNAME=? AND $COL_PASSWORD=?", arrayOf(user, pass))
        var userId = -1
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))
        }
        cursor.close()
        return userId
    }

    // --- CHỨC NĂNG TASK (Thêm, Xem, Sửa, Xóa) ---

    fun addTask(title: String, desc: String, userId: Int): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TASK_TITLE, title)
        values.put(COL_TASK_DESC, desc)
        values.put(COL_TASK_USER_ID, userId)
        return db.insert(TABLE_TASK, null, values)
    }

    fun getAllTasks(userId: Int): ArrayList<Task> {
        val taskList = ArrayList<Task>()
        val selectQuery = "SELECT * FROM $TABLE_TASK WHERE $COL_TASK_USER_ID = $userId"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TITLE))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESC))
                taskList.add(Task(id, title, desc, userId))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return taskList
    }

    fun updateTask(task: Task): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_TASK_TITLE, task.title)
        values.put(COL_TASK_DESC, task.description)
        return db.update(TABLE_TASK, values, "$COL_TASK_ID=?", arrayOf(task.id.toString()))
    }

    fun deleteTask(taskId: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_TASK, "$COL_TASK_ID=?", arrayOf(taskId.toString()))
    }

    // Hàm tạo dữ liệu mẫu (Demo)
    fun createDemoData(userId: Int) {
        addTask("Học Android", "Làm bài tập SQLite", userId)
        addTask("Đi siêu thị", "Mua rau, thịt, trứng", userId)
        addTask("Tập thể dục", "Chạy bộ 30 phút", userId)
    }
}
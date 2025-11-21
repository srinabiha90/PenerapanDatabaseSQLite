package id.ac.polbeng.srinabiha.sqliteexample

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

class StudentDBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "FeedReader.db"

        private const val SQL_CREATE_ENTRIES =
            "CREATE TABLE ${DBContract.UserEntry.TABLE_NAME} (" +
                    "${DBContract.UserEntry.COLUMN_NIM} TEXT PRIMARY KEY, " +
                    "${DBContract.UserEntry.COLUMN_NAME} TEXT, " +
                    "${DBContract.UserEntry.COLUMN_AGE} TEXT)"

        private const val SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS ${DBContract.UserEntry.TABLE_NAME}"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_ENTRIES)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_ENTRIES)
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }

    // INSERT
    @Throws(SQLiteConstraintException::class)
    fun createStudent(student: StudentModel): Long {
        val db = writableDatabase
        val values = ContentValues()

        values.put(DBContract.UserEntry.COLUMN_NIM, student.nim)
        values.put(DBContract.UserEntry.COLUMN_NAME, student.name)
        values.put(DBContract.UserEntry.COLUMN_AGE, student.age)

        return db.insert(DBContract.UserEntry.TABLE_NAME, null, values)
    }

    // SEARCH BY NIM
    fun searchStudentByNIM(nim: String): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val query = "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} WHERE ${DBContract.UserEntry.COLUMN_NIM} = ?"
        val cursor = db.rawQuery(query, arrayOf(nim))

        if (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, name, age))
        }

        cursor.close()
        return students
    }

    // SEARCH BY NAME
    fun searchStudentByName(name: String): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val query = "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} " +
                "WHERE ${DBContract.UserEntry.COLUMN_NAME} LIKE ?"
        val cursor = db.rawQuery(query, arrayOf("%$name%"))

        while (cursor.moveToNext()) {
            val nim = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NIM))
            val nama = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, nama, age))
        }

        cursor.close()
        return students
    }

    // READ ALL
    fun readStudents(): ArrayList<StudentModel> {
        val students = ArrayList<StudentModel>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM ${DBContract.UserEntry.TABLE_NAME} ORDER BY ${DBContract.UserEntry.COLUMN_NIM}",
            null
        )

        while (cursor.moveToNext()) {
            val nim = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NIM))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DBContract.UserEntry.COLUMN_AGE))

            students.add(StudentModel(nim, name, age))
        }

        cursor.close()
        return students
    }

    // UPDATE
    @Throws(SQLiteConstraintException::class)
    fun updateStudent(student: StudentModel): Int {
        val db = writableDatabase

        val values = ContentValues()
        values.put(DBContract.UserEntry.COLUMN_NAME, student.name)
        values.put(DBContract.UserEntry.COLUMN_AGE, student.age)

        return db.update(
            DBContract.UserEntry.TABLE_NAME,
            values,
            "${DBContract.UserEntry.COLUMN_NIM} = ?",
            arrayOf(student.nim)
        )
    }

    // DELETE
    @Throws(SQLiteConstraintException::class)
    fun deleteStudent(nim: String): Int {
        val db = writableDatabase
        return db.delete(
            DBContract.UserEntry.TABLE_NAME,
            "${DBContract.UserEntry.COLUMN_NIM} = ?",
            arrayOf(nim)
        )
    }
}

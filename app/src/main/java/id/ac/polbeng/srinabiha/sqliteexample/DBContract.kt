package id.ac.polbeng.srinabiha.sqliteexample

import android.provider.BaseColumns

object DBContract {
    object UserEntry : BaseColumns {
        const val TABLE_NAME = "students"
        const val COLUMN_NIM = "nim"
        const val COLUMN_NAME = "name"
        const val COLUMN_AGE = "age"
    }
}

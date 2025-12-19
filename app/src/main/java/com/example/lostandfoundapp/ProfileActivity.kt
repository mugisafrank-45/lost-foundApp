package com.example.lostandfoundapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.User

class ProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneTextView: TextView

    companion object {
        const val EXTRA_USER_ID = "extra_user_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        dbHelper = DatabaseHelper(this)
        nameTextView = findViewById(R.id.profileName)
        emailTextView = findViewById(R.id.profileEmail)
        phoneTextView = findViewById(R.id.profilePhone)

        val userId = intent.getStringExtra(EXTRA_USER_ID)
        if (userId != null) {
            loadUserProfile(userId)
        }
    }

    private fun loadUserProfile(userId: String) {
        val db = dbHelper.readableDatabase
        val selection = "${DatabaseHelper.COLUMN_USER_UID} = ?"
        val selectionArgs = arrayOf(userId)
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            null,
            selection,
            selectionArgs,
            null, null, null
        )

        if (cursor.moveToFirst()) {
            val user = User(
                uid = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_UID)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PHONE))
            )
            nameTextView.text = user.username
            emailTextView.text = user.email
            phoneTextView.text = user.phone
        }
        cursor.close()
    }
}

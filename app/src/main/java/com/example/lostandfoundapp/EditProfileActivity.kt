package com.example.lostandfoundapp

import android.content.ContentValues
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.SessionManager
import com.example.lostandfoundapp.data.User

class EditProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var saveButton: Button
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        dbHelper = DatabaseHelper(this)
        sessionManager = SessionManager(this)

        nameEditText = findViewById(R.id.editName)
        emailEditText = findViewById(R.id.editEmail)
        phoneEditText = findViewById(R.id.editPhone)
        saveButton = findViewById(R.id.buttonSave)

        loadUserProfile()

        saveButton.setOnClickListener {
            saveUserProfile()
        }
    }

    private fun loadUserProfile() {
        val userId = sessionManager.getUserId()
        if (userId != null) {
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
                currentUser = User(
                    uid = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_UID)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PHONE))
                )
                nameEditText.setText(currentUser?.username)
                emailEditText.setText(currentUser?.email)
                phoneEditText.setText(currentUser?.phone)
            }
            cursor.close()
        }
    }

    private fun saveUserProfile() {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()

        if (name.isNotEmpty() && email.isNotEmpty() && phone.isNotEmpty()) {
            val userId = sessionManager.getUserId()
            if (userId != null) {
                val db = dbHelper.writableDatabase
                val values = ContentValues().apply {
                    put(DatabaseHelper.COLUMN_USER_NAME, name)
                    put(DatabaseHelper.COLUMN_USER_EMAIL, email)
                    put(DatabaseHelper.COLUMN_USER_PHONE, phone)
                }
                val selection = "${DatabaseHelper.COLUMN_USER_UID} = ?"
                val selectionArgs = arrayOf(userId)
                val count = db.update(DatabaseHelper.TABLE_USERS, values, selection, selectionArgs)

                if (count > 0) {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
}

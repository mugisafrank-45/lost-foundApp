package com.example.lostandfoundapp

import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.Post

class EditPostActivity : AppCompatActivity() {

    private lateinit var editItemName: EditText
    private lateinit var editDescription: EditText
    private lateinit var editLocation: EditText
    private lateinit var editContact: EditText
    private lateinit var buttonUpdatePost: Button
    private lateinit var dbHelper: DatabaseHelper
    private var post: Post? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_post)

        dbHelper = DatabaseHelper(this)

        editItemName = findViewById(R.id.editItemName)
        editDescription = findViewById(R.id.editDescription)
        editLocation = findViewById(R.id.editLocation)
        editContact = findViewById(R.id.editContact)
        buttonUpdatePost = findViewById(R.id.buttonUpdatePost)

        post = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("post", Post::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Post>("post")
        }

        if (post != null) {
            editItemName.setText(post!!.title)
            editDescription.setText(post!!.description)
            editLocation.setText(post!!.location)
            editContact.setText(post!!.contact)
        }

        buttonUpdatePost.setOnClickListener {
            updatePost()
        }
    }

    private fun updatePost() {
        val itemName = editItemName.text.toString().trim()
        val description = editDescription.text.toString().trim()
        val location = editLocation.text.toString().trim()
        val contact = editContact.text.toString().trim()

        if (itemName.isNotEmpty() && description.isNotEmpty() && location.isNotEmpty() && contact.isNotEmpty()) {
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put(DatabaseHelper.COLUMN_POST_TITLE, itemName)
                put(DatabaseHelper.COLUMN_POST_DESCRIPTION, description)
                put(DatabaseHelper.COLUMN_POST_LOCATION, location)
                put(DatabaseHelper.COLUMN_POST_CONTACT, contact)
            }

            val count = db.update(DatabaseHelper.TABLE_POSTS, values, "${DatabaseHelper.COLUMN_POST_ID} = ?", arrayOf(post!!.id))

            if (count > 0) {
                Toast.makeText(this, "Post updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Failed to update post", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
}

package com.example.lostandfoundapp

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.MimeTypeMap
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.MediaController
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.Post
import com.example.lostandfoundapp.data.SessionManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostDetailsActivity : AppCompatActivity() {

    private lateinit var postImage: ImageView
    private lateinit var postVideo: VideoView
    private lateinit var postTitle: TextView
    private lateinit var postDescription: TextView
    private lateinit var postCategory: TextView
    private lateinit var postLocation: TextView
    private lateinit var postDate: TextView
    private lateinit var postContact: TextView
    private lateinit var markAsRecovered: CheckBox
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_details)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        sessionManager = SessionManager(this)
        dbHelper = DatabaseHelper(this)

        postImage = findViewById(R.id.postImage)
        postVideo = findViewById(R.id.postVideo)
        postTitle = findViewById(R.id.postTitle)
        postDescription = findViewById(R.id.postDescription)
        postCategory = findViewById(R.id.postCategory)
        postLocation = findViewById(R.id.postLocation)
        postDate = findViewById(R.id.postDate)
        postContact = findViewById(R.id.postContact)
        markAsRecovered = findViewById(R.id.markAsRecovered)

        val post = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("post", Post::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Post>("post")
        }

        if (post != null) {
            supportActionBar?.title = post.title
            postTitle.text = post.title
            postDescription.text = post.description
            postCategory.text = "Category: ${post.category}"
            postLocation.text = "Location: ${post.location}"
            postContact.text = "Contact: ${post.contact}"

            val sdf = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm:ss", Locale.getDefault())
            val date = Date(post.timestamp ?: System.currentTimeMillis())
            postDate.text = "Posted: ${sdf.format(date)}"

            if (post.imageUrl != null) {
                val uri = Uri.parse(post.imageUrl)
                val mimeType = post.imageUrl.let { getMimeType(it) }
                if (mimeType?.startsWith("video") == true) {
                    postImage.visibility = View.GONE
                    postVideo.visibility = View.VISIBLE
                    postVideo.setVideoURI(uri)
                    val mediaController = MediaController(this)
                    mediaController.setAnchorView(postVideo)
                    postVideo.setMediaController(mediaController)
                    postVideo.start()
                } else {
                    postVideo.visibility = View.GONE
                    postImage.visibility = View.VISIBLE
                    Glide.with(this)
                        .load(uri)
                        .into(postImage)
                }
            } else {
                postImage.visibility = View.GONE
                postVideo.visibility = View.GONE
            }

            if (sessionManager.getUserId() == post.authorId) {
                markAsRecovered.visibility = View.VISIBLE
                markAsRecovered.isChecked = post.recovered
                markAsRecovered.setOnCheckedChangeListener { _, isChecked ->
                    post.recovered = isChecked
                    updatePostStatus(post)
                }
            } else {
                markAsRecovered.visibility = View.GONE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun getMimeType(url: String): String? {
        val uri = Uri.parse(url)
        return if (uri.scheme == "content") {
            contentResolver.getType(uri)
        } else {
            val fileExtension = MimeTypeMap.getFileExtensionFromUrl(url)
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension?.lowercase())
        }
    }

    private fun updatePostStatus(post: Post) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_POST_RECOVERED, if (post.recovered) 1 else 0)
        }
        db.update(DatabaseHelper.TABLE_POSTS, values, "${DatabaseHelper.COLUMN_POST_ID} = ?", arrayOf(post.id))
    }
}

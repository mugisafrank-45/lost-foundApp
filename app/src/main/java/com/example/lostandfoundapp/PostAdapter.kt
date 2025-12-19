package com.example.lostandfoundapp

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.ImageView
import android.widget.MediaController
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.Post
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostAdapter(
    var posts: MutableList<Post>,
    private val onItemClick: (Post) -> Unit,
    private val currentUserId: String,
    private val dbHelper: DatabaseHelper
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    private val adapterScope = CoroutineScope(Dispatchers.Default)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.bind(post)
    }

    override fun getItemCount(): Int = posts.size

    fun updateData(newPosts: List<Post>) {
        val diffCallback = PostDiffCallback(posts, newPosts)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        posts.clear()
        posts.addAll(newPosts)
        diffResult.dispatchUpdatesTo(this)
    }

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val postImage: ImageView = itemView.findViewById(R.id.postImage)
        private val postVideo: VideoView = itemView.findViewById(R.id.postVideo)
        private val postTitle: TextView = itemView.findViewById(R.id.postTitle)
        private val postDescription: TextView = itemView.findViewById(R.id.postDescription)
        private val postCategory: TextView = itemView.findViewById(R.id.postCategory)
        private val postContact: TextView = itemView.findViewById(R.id.postContact)
        private val postDate: TextView = itemView.findViewById(R.id.postDate)
        private val recoveredLabel: TextView = itemView.findViewById(R.id.recoveredLabel)
        private val postMenu: ImageView = itemView.findViewById(R.id.postMenu)
        private val mediaController: MediaController = MediaController(itemView.context)

        fun bind(post: Post) {
            postTitle.text = post.title
            postDescription.text = post.description
            postCategory.text = "Category: ${post.category}"
            postContact.text = "Contact: ${post.contact}"

            val sdf = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm:ss", Locale.getDefault())
            val date = Date(post.timestamp ?: System.currentTimeMillis())
            postDate.text = "Posted ${sdf.format(date)}"

            postDate.visibility = View.VISIBLE
            postContact.visibility = View.VISIBLE

            if (post.imageUrl != null) {
                try {
                    val uri = Uri.parse(post.imageUrl)
                    val mimeType = post.imageUrl.let { getMimeType(it) }
                    if (mimeType?.startsWith("video") == true) {
                        postImage.visibility = View.GONE
                        postVideo.visibility = View.VISIBLE
                        postVideo.setVideoURI(uri)
                        mediaController.setAnchorView(postVideo)
                        postVideo.setMediaController(mediaController)
                    } else {
                        postVideo.visibility = View.GONE
                        postImage.visibility = View.VISIBLE
                        Glide.with(itemView.context)
                            .load(uri)
                            .fitCenter()
                            .into(postImage)
                    }
                } catch (e: Exception) {
                    Log.e("PostAdapter", "Failed to load media", e)
                    postImage.visibility = View.GONE
                    postVideo.visibility = View.GONE
                }
            } else {
                postImage.visibility = View.GONE
                postVideo.visibility = View.GONE
            }

            if (post.recovered) {
                recoveredLabel.visibility = View.VISIBLE
            } else {
                recoveredLabel.visibility = View.GONE
            }

            postMenu.visibility = View.VISIBLE
            postMenu.setOnClickListener { view ->
                showPopupMenu(view, post)
            }

            itemView.setOnClickListener { onItemClick(post) }
        }

        private fun showPopupMenu(view: View, post: Post) {
            val popup = PopupMenu(view.context, view)
            popup.inflate(R.menu.post_options_menu)

            if (post.authorId == currentUserId) {
                popup.menu.findItem(R.id.action_visit_profile).isVisible = false
                val markAsRecoveredItem = popup.menu.findItem(R.id.action_mark_as_recovered)
                markAsRecoveredItem.title = if (post.recovered) "Unmark as Recovered" else "Mark as Recovered"
            } else {
                popup.menu.findItem(R.id.action_edit_post).isVisible = false
                popup.menu.findItem(R.id.action_mark_as_recovered).isVisible = false
                popup.menu.findItem(R.id.action_delete_post).isVisible = false
            }

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit_post -> {
                        val intent = Intent(view.context, EditPostActivity::class.java).apply {
                            putExtra("post", post)
                        }
                        startActivity(view.context, intent, null)
                        true
                    }
                    R.id.action_visit_profile -> {
                        val intent = Intent(view.context, ProfileActivity::class.java).apply {
                            putExtra(ProfileActivity.EXTRA_USER_ID, post.authorId)
                        }
                        view.context.startActivity(intent)
                        true
                    }
                    R.id.action_mark_as_recovered -> {
                        post.recovered = !post.recovered
                        adapterScope.launch {
                            val db = dbHelper.writableDatabase
                            val values = ContentValues().apply {
                                put(DatabaseHelper.COLUMN_POST_RECOVERED, if (post.recovered) 1 else 0)
                            }
                            db.update(DatabaseHelper.TABLE_POSTS, values, "${DatabaseHelper.COLUMN_POST_ID} = ?", arrayOf(post.id))
                            withContext(Dispatchers.Main) {
                                notifyItemChanged(bindingAdapterPosition)
                            }
                        }
                        true
                    }
                    R.id.action_delete_post -> {
                        AlertDialog.Builder(view.context)
                            .setTitle("Delete Post")
                            .setMessage("Are you sure you want to delete this post?")
                            .setPositiveButton("Delete") { _, _ ->
                                adapterScope.launch {
                                    val db = dbHelper.writableDatabase
                                    db.delete(DatabaseHelper.TABLE_POSTS, "${DatabaseHelper.COLUMN_POST_ID} = ?", arrayOf(post.id))
                                    withContext(Dispatchers.Main) {
                                        val position = bindingAdapterPosition
                                        if (position != RecyclerView.NO_POSITION) {
                                            val newPosts = posts.toMutableList()
                                            newPosts.removeAt(position)
                                            updateData(newPosts)
                                        }
                                    }
                                }
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        private fun getMimeType(url: String): String? {
            val uri = Uri.parse(url)
            return if (uri.scheme == "content") {
                itemView.context.contentResolver.getType(uri)
            } else {
                val fileExtension = MimeTypeMap.getFileExtensionFromUrl(url)
                MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension?.lowercase())
            }
        }
    }
}
package com.example.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.Post
import com.example.lostandfoundapp.data.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private val posts = mutableListOf<Post>()
    private var isFetching = false
    private var offset = 0

    companion object {
        private const val PAGE_SIZE = 10
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        recyclerView = view.findViewById(R.id.recyclerView)
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)
        recyclerView.layoutManager = LinearLayoutManager(context)
        postAdapter = PostAdapter(posts, { post ->
            val intent = Intent(context, PostDetailsActivity::class.java)
            intent.putExtra("post", post)
            startActivity(intent)
        }, sessionManager.getUserId()!!, dbHelper)
        recyclerView.adapter = postAdapter

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                if (!isFetching && totalItemCount <= (lastVisibleItem + 2)) {
                    fetchPosts()
                }
            }
        })

        swipeRefreshLayout.setOnRefreshListener {
            posts.clear()
            offset = 0
            postAdapter.notifyDataSetChanged()
            fetchPosts()
        }

        fetchPosts()

        return view
    }

    private fun fetchPosts() {
        if (isFetching) return
        isFetching = true
        swipeRefreshLayout.isRefreshing = true

        lifecycleScope.launch(Dispatchers.IO) {
            val db = dbHelper.readableDatabase
            val cursor = db.query(
                DatabaseHelper.TABLE_POSTS,
                null, null, null, null, null,
                "${DatabaseHelper.COLUMN_POST_TIMESTAMP} DESC",
                "$offset, $PAGE_SIZE"
            )

            val newPosts = mutableListOf<Post>()
            with(cursor) {
                while (moveToNext()) {
                    val post = Post(
                        id = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_ID)),
                        title = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_TITLE)),
                        description = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_DESCRIPTION)),
                        location = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_LOCATION)),
                        category = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_CATEGORY)),
                        status = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_STATUS)),
                        authorId = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_AUTHOR_ID)),
                        recovered = getInt(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_RECOVERED)) == 1,
                        timestamp = getLong(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_TIMESTAMP)),
                        imageUrl = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_IMAGE_URL)),
                        contact = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_POST_CONTACT))
                    )
                    newPosts.add(post)
                }
            }
            cursor.close()

            withContext(Dispatchers.Main) {
                if (newPosts.isNotEmpty()) {
                    offset += newPosts.size
                    posts.addAll(newPosts)
                    postAdapter.notifyDataSetChanged()
                }
                isFetching = false
                swipeRefreshLayout.isRefreshing = false
            }
        }
    }
}

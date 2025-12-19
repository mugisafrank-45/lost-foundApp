package com.example.lostandfoundapp.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val category: String = "",
    val status: String = "Lost", // "Lost" or "Found"
    val authorId: String = "",
    var recovered: Boolean = false,
    val timestamp: Long? = null,
    val imageUrl: String? = null,
    val contact: String = ""
) : Parcelable

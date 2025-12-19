package com.example.lostandfoundapp.data

data class User(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val profilePictureUrl: String? = null
)

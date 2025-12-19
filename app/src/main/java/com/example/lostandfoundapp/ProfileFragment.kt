package com.example.lostandfoundapp

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.SessionManager
import com.example.lostandfoundapp.data.User

class ProfileFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneTextView: TextView
    private lateinit var logoutButton: Button
    private lateinit var editProfileButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        nameTextView = view.findViewById(R.id.editName)
        emailTextView = view.findViewById(R.id.editEmail)
        phoneTextView = view.findViewById(R.id.editPhone)
        logoutButton = view.findViewById(R.id.buttonLogout)
        editProfileButton = view.findViewById(R.id.buttonEditProfile)

        loadUserProfile()

        logoutButton.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(activity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            activity?.finish()
        }

        editProfileButton.setOnClickListener {
            val intent = Intent(activity, EditProfileActivity::class.java)
            startActivity(intent)
        }

        return view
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

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }
}

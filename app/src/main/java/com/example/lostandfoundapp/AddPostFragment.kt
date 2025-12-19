package com.example.lostandfoundapp

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.lostandfoundapp.data.DatabaseHelper
import com.example.lostandfoundapp.data.SessionManager
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Date
import java.util.UUID

class AddPostFragment : Fragment() {

    private lateinit var editItemName: EditText
    private lateinit var editDescription: EditText
    private lateinit var editLocation: EditText
    private lateinit var editContact: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var radioGroupType: RadioGroup
    private lateinit var buttonSubmitPost: Button
    private lateinit var buttonAddMedia: Button
    private lateinit var imagePreview: ImageView
    private lateinit var videoPreview: VideoView
    private lateinit var progressBar: ProgressBar
    private lateinit var categoriesAdapter: ArrayAdapter<String>
    private var selectedMediaUri: Uri? = null
    private val categories = mutableListOf("Personal items","Electronics","Documents & IDs","Livestocks","People","Others(Specify)")
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            handleMediaSelection(it)
        }
    }

    private val pickVideo = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            handleMediaSelection(it)
        }
    }

    private fun handleMediaSelection(uri: Uri) {
        val context = requireContext()
        val copiedUri = copyFileToInternalStorage(uri, context)
        if (copiedUri == null) {
            Toast.makeText(context, "Failed to load media", Toast.LENGTH_SHORT).show()
            return
        }

        selectedMediaUri = copiedUri
        val mimeType = context.contentResolver.getType(uri)
        if (mimeType?.startsWith("video") == true) {
            videoPreview.setVideoURI(selectedMediaUri)
            videoPreview.visibility = View.VISIBLE
            imagePreview.visibility = View.GONE
            videoPreview.start()
        } else {
            videoPreview.visibility = View.GONE
            imagePreview.visibility = View.VISIBLE
            Glide.with(this)
                .load(selectedMediaUri)
                .into(imagePreview)
        }
    }

    private fun copyFileToInternalStorage(uri: Uri, context: Context): Uri? {
        val contentResolver = context.contentResolver
        val fileExtension = getFileExtension(uri, context)
        val fileName = "media_${System.currentTimeMillis()}.$fileExtension"
        val outputFile = File(context.cacheDir, fileName)

        try {
            val inputStream = contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(outputFile)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            return Uri.fromFile(outputFile)
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }
    }

    private fun getFileExtension(uri: Uri, context: Context): String? {
        val contentResolver = context.contentResolver
        val mime = MimeTypeMap.getSingleton()
        return mime.getExtensionFromMimeType(contentResolver.getType(uri))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_post, container, false)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        editItemName = view.findViewById(R.id.editItemName)
        editDescription = view.findViewById(R.id.editDescription)
        editLocation = view.findViewById(R.id.editLocation)
        editContact = view.findViewById(R.id.editContact)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        radioGroupType = view.findViewById(R.id.radioGroupType)
        buttonSubmitPost = view.findViewById(R.id.buttonSubmitPost)
        buttonAddMedia = view.findViewById(R.id.buttonAddMedia)
        imagePreview = view.findViewById(R.id.imagePreview)
        videoPreview = view.findViewById(R.id.videoPreview)
        progressBar = view.findViewById(R.id.progressBar)

        categoriesAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        categoriesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoriesAdapter

        spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (parent.getItemAtPosition(position).toString() == "Others(Specify)") {
                    showSpecifyCategoryDialog()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }

        buttonAddMedia.setOnClickListener {
            showMediaSourceDialog()
        }

        buttonSubmitPost.setOnClickListener {
            submitPost()
        }

        return view
    }

    private fun showMediaSourceDialog() {
        val options = arrayOf("Image", "Video")
        AlertDialog.Builder(requireContext())
            .setTitle("Choose Media Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> pickImage.launch("image/*")
                    1 -> pickVideo.launch("video/*")
                }
            }
            .show()
    }

    private fun showSpecifyCategoryDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Specify Category")

        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_TEXT
        builder.setView(input)

        builder.setPositiveButton("OK") { dialog, _ ->
            val specifiedCategory = input.text.toString().trim()
            if (specifiedCategory.isNotEmpty() && !categories.contains(specifiedCategory)) {
                categories.add(categories.size - 1, specifiedCategory)
                categoriesAdapter.notifyDataSetChanged()
                spinnerCategory.setSelection(categories.indexOf(specifiedCategory))
            } else if (categories.contains(specifiedCategory)) {
                spinnerCategory.setSelection(categories.indexOf(specifiedCategory))
            } else {
                spinnerCategory.setSelection(0)
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            spinnerCategory.setSelection(0)
            dialog.cancel()
        }

        builder.show()
    }

    private fun submitPost() {
        val itemName = editItemName.text.toString().trim()
        val description = editDescription.text.toString().trim()
        val location = editLocation.text.toString().trim()
        val contact = editContact.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()
        val selectedTypeId = radioGroupType.checkedRadioButtonId
        val type = if (selectedTypeId == R.id.radioLost) "Lost" else "Found"
        val currentUserId = sessionManager.getUserId()

        if (category == "Others(Specify)") {
            Toast.makeText(requireContext(), "Please specify a category.", Toast.LENGTH_SHORT).show()
            return
        }

        if (itemName.isNotEmpty() && description.isNotEmpty() && location.isNotEmpty() && contact.isNotEmpty() && selectedTypeId != -1 && currentUserId != null) {
            setSubmitting(true)
            savePost(itemName, description, location, contact, category, type, currentUserId, selectedMediaUri?.toString())
        } else {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }

    private fun savePost(itemName: String, description: String, location: String, contact: String, category: String, type: String, currentUserId: String, mediaUrl: String?) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_POST_ID, UUID.randomUUID().toString())
            put(DatabaseHelper.COLUMN_POST_TITLE, itemName)
            put(DatabaseHelper.COLUMN_POST_DESCRIPTION, description)
            put(DatabaseHelper.COLUMN_POST_LOCATION, location)
            put(DatabaseHelper.COLUMN_POST_CATEGORY, category)
            put(DatabaseHelper.COLUMN_POST_STATUS, type)
            put(DatabaseHelper.COLUMN_POST_AUTHOR_ID, currentUserId)
            put(DatabaseHelper.COLUMN_POST_RECOVERED, 0)
            put(DatabaseHelper.COLUMN_POST_TIMESTAMP, System.currentTimeMillis())
            put(DatabaseHelper.COLUMN_POST_IMAGE_URL, mediaUrl)
            put(DatabaseHelper.COLUMN_POST_CONTACT, contact)
        }

        val newRowId = db.insert(DatabaseHelper.TABLE_POSTS, null, values)

        setSubmitting(false)
        if (newRowId != -1L) {
            Toast.makeText(requireContext(), "Post submitted successfully", Toast.LENGTH_SHORT).show()
            (activity as? HomeActivity)?.navigateToHome()
        } else {
            Toast.makeText(requireContext(), "Failed to submit post", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setSubmitting(isSubmitting: Boolean) {
        if (isSubmitting) {
            progressBar.visibility = View.VISIBLE
            buttonSubmitPost.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            buttonSubmitPost.isEnabled = true
        }
    }
}

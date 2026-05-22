package com.example.connective

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.connective.utils.FileUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.util.*

class AddPostActivity : AppCompatActivity() {

    private lateinit var postImageView: ImageView
    private lateinit var postDescription: EditText
    private lateinit var saveNewPostBtn: ImageView
    private lateinit var closeAddPostBtn: ImageView
    private var imageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_post)

        // Initialize Cloudinary if not already done
        initCloudinary()

        // Initialize views
        postImageView = findViewById(R.id.post_image_view)
        postDescription = findViewById(R.id.post_description)
        saveNewPostBtn = findViewById(R.id.save_new_post_btn)
        closeAddPostBtn = findViewById(R.id.close_add_post_btn)

        // Open gallery when image is clicked
        postImageView.setOnClickListener {
            openGallery()
        }

        // Close button
        closeAddPostBtn.setOnClickListener {
            finish()
        }

        // Save post button
        saveNewPostBtn.setOnClickListener {
            if (imageUri != null) {
                uploadImageToCloudinary()
            } else {
                Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun initCloudinary() {
        try {
            // Configure Cloudinary
            val config = HashMap<String, String>()
            config["cloud_name"] = "dwkr5mcvh"
            config["api_key"] = "678441747972417"
            config["api_secret"] = "r5STNyLTuyLkVbdMHHBiyU2iQ7Q"
            MediaManager.init(this, config)
        } catch (e: IllegalStateException) {
            // MediaManager is already initialized, this is fine
        } catch (e: Exception) {
            Toast.makeText(this, "Cloudinary initialization error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, 1001)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == Activity.RESULT_OK && data != null) {
            imageUri = data.data
            postImageView.setImageURI(imageUri)
        }
    }

    private fun uploadImageToCloudinary() {
        if (imageUri == null) return

        val progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Uploading Post")
        progressDialog.setMessage("Please wait, we're uploading your image...")
        progressDialog.setCanceledOnTouchOutside(false)
        progressDialog.show()

        try {
            // Get file path from URI
            val filePath = FileUtils.getPath(this, imageUri!!)
            if (filePath == null) {
                progressDialog.dismiss()
                Toast.makeText(this, "Unable to process this image", Toast.LENGTH_SHORT).show()
                return
            }

            val file = File(filePath)

            // Upload using MediaManager
            MediaManager.get().upload(file.path)
                .unsigned("connective_app_uploads") // Use your upload preset here
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {
                        // Upload started
                    }

                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                        // Upload progress
                    }

                    override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                        val imageUrl = resultData?.get("secure_url").toString()
                        runOnUiThread {
                            progressDialog.dismiss()
                            savePostToDatabase(imageUrl)
                        }
                    }

                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        runOnUiThread {
                            progressDialog.dismiss()
                            Toast.makeText(
                                this@AddPostActivity,
                                "Upload error: ${error?.description}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                        // Upload rescheduled
                    }
                })
                .dispatch()

        } catch (e: Exception) {
            progressDialog.dismiss()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun savePostToDatabase(imageUrl: String) {
        val postId = FirebaseDatabase.getInstance().reference.child("Posts").push().key!!
        val description = postDescription.text.toString()
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "You need to be logged in to post", Toast.LENGTH_SHORT).show()
            return
        }

        val postMap = hashMapOf(
            "postid" to postId,
            "description" to description,
            "publisher" to uid,
            "postimage" to imageUrl,
            "timestamp" to System.currentTimeMillis()
        )

        FirebaseDatabase.getInstance().reference.child("Posts")
            .child(postId)
            .setValue(postMap)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Post added successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
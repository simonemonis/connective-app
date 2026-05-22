package com.example.connective

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.connective.databinding.ActivityCreateThoughtBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.squareup.picasso.Picasso
import java.util.*

class CreateThoughtActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateThoughtBinding
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateThoughtBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up progress dialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Posting...")
        progressDialog.setCancelable(false)

        // Load user profile image
        loadUserProfileImage()

        // Set up character counter
        binding.thoughtDescription.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val charCount = s?.length ?: 0
                binding.characterCount.text = "$charCount/500"
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Close button click listener
        binding.closeThoughtBtn.setOnClickListener {
            finish()
        }

        // Post thought button click listener
        binding.postThoughtBtn.setOnClickListener {
            uploadThought()
        }
    }

    private fun loadUserProfileImage() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
        if (currentUserId != null) {
            FirebaseDatabase.getInstance().reference.child("Users").child(currentUserId)
                .child("image").get().addOnSuccessListener { dataSnapshot ->
                    val image = dataSnapshot.value.toString()
                    if (image.isNotEmpty() && image != "default") {
                        Picasso.get().load(image).placeholder(R.drawable.profile).into(binding.profileImageThought)
                    }
                }
        }
    }

    private fun uploadThought() {
        val description = binding.thoughtDescription.text.toString().trim()

        if (description.isEmpty()) {
            Toast.makeText(this, "Please write something...", Toast.LENGTH_SHORT).show()
            return
        }

        progressDialog.show()

        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val postsRef = FirebaseDatabase.getInstance().reference.child("Posts")
        val postId = postsRef.push().key ?: return

        val postMap = HashMap<String, Any>()
        postMap["postid"] = postId
        postMap["description"] = description
        postMap["publisher"] = currentUserId
        postMap["postimage"] = "" // Empty since it's a thought/status with no image
        postMap["timestamp"] = System.currentTimeMillis()
        postMap["isThought"] = true

        postsRef.child(postId).updateChildren(postMap)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Thought posted successfully", Toast.LENGTH_SHORT).show()

                    // Go back to main activity
                    val intent = Intent(this@CreateThoughtActivity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
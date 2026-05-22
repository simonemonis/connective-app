package com.example.connective

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.example.connective.databinding.ActivityAccountSettingsBinding
import com.example.connective.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.squareup.picasso.Picasso
import java.io.File
import java.io.FileOutputStream

class AccountSettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAccountSettingsBinding
    private lateinit var firebaseUser: FirebaseUser
    private var checker = ""
    private var imageUri: Uri? = null
    private val TAG = "AccountSettingsActivity"

    // Modern image picker
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            imageUri = it
            binding.profileImageViewProfileFrag.setImageURI(imageUri)
            checker = "clicked"
            Log.d(TAG, "Image selected: $uri")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAccountSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseUser = FirebaseAuth.getInstance().currentUser!!
        Log.d(TAG, "Current user: ${firebaseUser.uid}")

        binding.logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, SignInActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

        binding.changeImageTextBtn.setOnClickListener {
            checker = "" // Reset checker first to avoid state issues
            pickImageLauncher.launch("image/*")
        }

        binding.saveInfoProfileBtn.setOnClickListener {
            if (checker == "clicked" && imageUri != null) {
                uploadImageAndUpdateInfo()
            } else {
                updateUserInfoOnly()
            }
        }

        // Initialize Cloudinary if not already initialized
        try {
            MediaManager.get()
            Log.d(TAG, "Cloudinary already initialized")
        } catch (e: IllegalStateException) {
            Log.d(TAG, "Initializing Cloudinary")
            try {
                initCloudinary()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize Cloudinary", e)
                Toast.makeText(this, "Cloud service initialization failed", Toast.LENGTH_LONG).show()
            }
        }

        userInfo()
    }

    // Add initialization function if not already defined elsewhere
    private fun initCloudinary() {
        val config = HashMap<String, Any>()
        config["cloud_name"] = "dwkr5mcvh" // Replace with your actual cloud name
        MediaManager.init(this, config)
    }

    private fun updateUserInfoOnly() {
        val fullName = binding.fullNameProfileFrag.text.toString().trim()
        val username = binding.usernameProfileFrag.text.toString().trim()
        val bio = binding.bioProfileFrag.text.toString().trim()

        if (fullName.isEmpty() || username.isEmpty()) {
            Toast.makeText(this, "Please fill in name and username.", Toast.LENGTH_LONG).show()
            return
        }

        val userRef = FirebaseDatabase.getInstance().reference.child("Users")
        val userMap = hashMapOf<String, Any>(
            "fullName" to fullName,  // Removed lowercase to preserve case if needed
            "username" to username.lowercase(),  // Username lowercase makes sense
            "bio" to bio  // Removed lowercase to preserve case
        )

        // Get the current image URL, if it exists, and include it in the update
        // This helps prevent losing the image URL during text-only updates
        userRef.child(firebaseUser.uid).child("image").get().addOnSuccessListener { snapshot ->
            if (snapshot.exists() && snapshot.value != null) {
                val currentImageUrl = snapshot.getValue(String::class.java)
                Log.d(TAG, "Including existing image URL in update: $currentImageUrl")
                if (!currentImageUrl.isNullOrEmpty()) {
                    userMap["image"] = currentImageUrl
                }
            }

            Log.d(TAG, "Updating user info in Firebase for user: ${firebaseUser.uid}")
            Log.d(TAG, "User data being sent: $userMap")

            userRef.child(firebaseUser.uid).updateChildren(userMap).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Error updating profile: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    Log.e(TAG, "Error updating profile", task.exception)
                }
            }
        }.addOnFailureListener { e ->
            Log.e(TAG, "Failed to get current image URL", e)
            // Continue with update even if we couldn't get the current image URL
            userRef.child(firebaseUser.uid).updateChildren(userMap).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Profile updated successfully.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Error updating profile: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    Log.e(TAG, "Error updating profile", task.exception)
                }
            }
        }
    }

    private fun userInfo() {
        val userRef = FirebaseDatabase.getInstance().reference.child("Users").child(firebaseUser.uid)
        Log.d(TAG, "Fetching user info from Firebase")

        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    Log.d(TAG, "User data snapshot does not exist")
                    return
                }

                try {
                    // Log the entire snapshot to debug
                    Log.d(TAG, "User snapshot: ${snapshot.value}")

                    val user = snapshot.getValue(User::class.java)
                    if (user == null) {
                        Log.e(TAG, "Failed to convert snapshot to User object")
                        return
                    }

                    binding.usernameProfileFrag.setText(user.getUsername() ?: "")
                    binding.fullNameProfileFrag.setText(user.getFullName() ?: "")
                    binding.bioProfileFrag.setText(user.getBio() ?: "")

                    val imageUrl = user.getImage()
                    Log.d(TAG, "Profile image URL from Firebase: $imageUrl")

                    if (!imageUrl.isNullOrBlank()) {
                        Picasso.get()
                            .load(imageUrl)
                            .placeholder(R.drawable.profile)
                            .error(R.drawable.profile)
                            .into(binding.profileImageViewProfileFrag, object : com.squareup.picasso.Callback {
                                override fun onSuccess() {
                                    Log.d(TAG, "Picasso successfully loaded image")
                                }

                                override fun onError(e: Exception?) {
                                    Log.e(TAG, "Picasso failed to load image", e)
                                    binding.profileImageViewProfileFrag.setImageResource(R.drawable.profile)
                                }
                            })
                    } else {
                        Log.d(TAG, "No profile image URL available, using default")
                        binding.profileImageViewProfileFrag.setImageResource(R.drawable.profile)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing user data", e)
                    Toast.makeText(applicationContext, "Error loading profile data", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Database read failed", error.toException())
            }
        })
    }

    private fun uploadImageAndUpdateInfo() {
        val fullName = binding.fullNameProfileFrag.text.toString().trim()
        val username = binding.usernameProfileFrag.text.toString().trim()
        val bio = binding.bioProfileFrag.text.toString().trim()

        if (imageUri == null) {
            Toast.makeText(this, "Please select an image first.", Toast.LENGTH_LONG).show()
            return
        }

        if (fullName.isEmpty() || username.isEmpty()) {
            Toast.makeText(this, "Please fill in name and username.", Toast.LENGTH_LONG).show()
            return
        }

        val progressDialog = AlertDialog.Builder(this)
            .setTitle("Updating Profile")
            .setMessage("Please wait while we update your profile...")
            .setCancelable(false)
            .create()
        progressDialog.show()

        try {
            // Get the input stream from the Uri
            val inputStream = contentResolver.openInputStream(imageUri!!)
            if (inputStream == null) {
                progressDialog.dismiss()
                Toast.makeText(this, "Could not read the selected image", Toast.LENGTH_LONG).show()
                return
            }

            // Create a temporary file with proper error handling
            val tempFile = File.createTempFile("upload", ".jpg", cacheDir)
            var uploadSuccess = false

            try {
                // Copy input stream to the temp file
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                    uploadSuccess = true
                }
            } finally {
                inputStream.close()
                if (!uploadSuccess) {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Failed to process the image", Toast.LENGTH_LONG).show()
                    return
                }
            }

            // Log the file path and check if it exists
            Log.d(TAG, "Temp file path: ${tempFile.absolutePath}")
            Log.d(TAG, "File exists: ${tempFile.exists()}, File size: ${tempFile.length()}")

            if (!tempFile.exists() || tempFile.length() == 0L) {
                progressDialog.dismiss()
                Toast.makeText(this, "Invalid image file", Toast.LENGTH_LONG).show()
                return
            }


            // Now upload the file to Cloudinary
            Log.d(TAG, "Starting Cloudinary upload with preset: connective_preset")
            MediaManager.get().upload(tempFile.absolutePath)
                .option("upload_preset", "connective_preset")
                .callback(object : com.cloudinary.android.callback.UploadCallback {
                    override fun onStart(requestId: String?) {
                        Log.d(TAG, "Upload started with requestId: $requestId")
                    }

                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                        val progress = if (totalBytes > 0) (bytes * 100) / totalBytes else 0
                        Log.d(TAG, "Upload progress: $progress%")
                    }

                    override fun onSuccess(requestId: String?, resultData: Map<*, *>) {
                        Log.d(TAG, "Upload successful: $resultData")
                        val imageUrl = resultData["secure_url"]?.toString() ?: ""

                        if (imageUrl.isEmpty()) {
                            runOnUiThread {
                                progressDialog.dismiss()
                                Toast.makeText(this@AccountSettingsActivity,
                                    "Upload completed but no image URL returned",
                                    Toast.LENGTH_LONG).show()
                            }
                            return
                        }

                        Log.d(TAG, "Image URL from Cloudinary: $imageUrl")

                        val userRef = FirebaseDatabase.getInstance().reference.child("Users")
                        val userMap = hashMapOf<String, Any>(
                            "fullName" to fullName,  // Removed lowercase
                            "username" to username.lowercase(),
                            "bio" to bio,  // Removed lowercase
                            "image" to imageUrl
                        )

                        // Log exactly what we're sending to Firebase
                        Log.d(TAG, "User data being sent to Firebase: $userMap")

                        runOnUiThread {
                            userRef.child(firebaseUser.uid).updateChildren(userMap).addOnCompleteListener { task ->
                                progressDialog.dismiss()
                                if (task.isSuccessful) {
                                    Log.d(TAG, "Firebase update successful")

                                    // Verify that the image URL was actually stored
                                    userRef.child(firebaseUser.uid).child("image").get().addOnSuccessListener { snapshot ->
                                        val storedImageUrl = snapshot.getValue(String::class.java)
                                        Log.d(TAG, "Verified image URL in Firebase: $storedImageUrl")

                                        // Check if the URL got stored correctly
                                        if (storedImageUrl != imageUrl) {
                                            Log.w(TAG, "WARNING: Stored image URL doesn't match what we tried to store!")
                                        }
                                    }

                                    Toast.makeText(this@AccountSettingsActivity,
                                        "Profile updated successfully", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this@AccountSettingsActivity, MainActivity::class.java))
                                    finish()
                                } else {
                                    Log.e(TAG, "Firebase update failed", task.exception)
                                    Toast.makeText(this@AccountSettingsActivity,
                                        "Failed to update profile: ${task.exception?.message}",
                                        Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }

                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        Log.e(TAG, "Upload error: ${error?.description}, Code: ${error?.code}")
                        runOnUiThread {
                            progressDialog.dismiss()
                            val errorMsg = "Upload failed: Server returned ${error?.code} - ${error?.description}"
                            Toast.makeText(this@AccountSettingsActivity, errorMsg, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                        Log.d(TAG, "Upload rescheduled: ${error?.description}")
                    }
                })
                .dispatch()

        } catch (e: Exception) {
            Log.e(TAG, "Exception during upload process", e)
            progressDialog.dismiss()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
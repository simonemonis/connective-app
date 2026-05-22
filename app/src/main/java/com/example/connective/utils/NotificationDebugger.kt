package com.example.connective.util

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object NotificationDebugger {

    // Call this function from your activity or fragment to debug notifications
    fun debugAllNotifications() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val notificationsRef = FirebaseDatabase.getInstance().getReference("Notifications").child(currentUserId)
        notificationsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("NotificationDebug", "Total notifications: ${snapshot.childrenCount}")

                snapshot.children.forEach { notificationSnapshot ->
                    val id = notificationSnapshot.key
                    val text = notificationSnapshot.child("text").value?.toString() ?: "N/A"
                    val isPost = notificationSnapshot.child("ispost").value?.toString() ?: "false"
                    val postId = notificationSnapshot.child("postid").value?.toString() ?: "N/A"
                    val postImage = notificationSnapshot.child("postimage").value?.toString() ?: "N/A"

                    Log.d("NotificationDebug", "Notification ID: $id")
                    Log.d("NotificationDebug", "  - text: $text")
                    Log.d("NotificationDebug", "  - isPost: $isPost")
                    Log.d("NotificationDebug", "  - postId: $postId")
                    Log.d("NotificationDebug", "  - postImage: $postImage")
                    Log.d("NotificationDebug", "-------------------")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationDebug", "Error: ${error.message}")
            }
        })
    }

    // Call this to fix all existing notifications that are missing the postimage
    fun fixMissingPostImages() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val notificationsRef = FirebaseDatabase.getInstance().getReference("Notifications").child(currentUserId)
        notificationsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.children.forEach { notificationSnapshot ->
                    // Only process like notifications that have ispost=true but missing postimage
                    val isPost = notificationSnapshot.child("ispost").value as? Boolean ?: false
                    val hasPostImage = notificationSnapshot.hasChild("postimage") &&
                            !notificationSnapshot.child("postimage").value.toString().isNullOrEmpty()
                    val isLikeNotification = (notificationSnapshot.child("text").value?.toString() ?: "").contains("liked")

                    if (isPost && !hasPostImage && isLikeNotification) {
                        val postId = notificationSnapshot.child("postid").value?.toString() ?: return@forEach

                        // Fetch the post image from Posts node
                        FirebaseDatabase.getInstance().getReference("Posts").child(postId)
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(postSnapshot: DataSnapshot) {
                                    if (postSnapshot.exists()) {
                                        val postImageUrl = postSnapshot.child("postimage").value?.toString() ?: return

                                        // Update the notification with the post image
                                        notificationSnapshot.ref.child("postimage").setValue(postImageUrl)
                                            .addOnSuccessListener {
                                                Log.d("NotificationDebug", "Fixed notification ${notificationSnapshot.key} with image $postImageUrl")
                                            }
                                    }
                                }

                                override fun onCancelled(error: DatabaseError) {
                                    Log.e("NotificationDebug", "Error: ${error.message}")
                                }
                            })
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationDebug", "Error: ${error.message}")
            }
        })
    }
}
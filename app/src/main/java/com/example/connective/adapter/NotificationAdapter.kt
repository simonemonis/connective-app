package com.example.connective.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.fragments.PostDetailsFragment
import com.example.connective.fragments.ProfileFragment
import com.example.connective.model.Notification
import com.example.connective.model.User
import com.google.firebase.database.*
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView

class NotificationAdapter(
    private val mContext: Context,
    private val mNotification: List<Notification>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.notifications_item_layout, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = mNotification.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = mNotification[position]

        holder.text.text = when {
            notification.getText().contains("started following") -> "started following you"
            notification.getText().contains("likes") -> "liked your post"
            notification.getText().contains("commented:") -> notification.getText()
            else -> notification.getText()
        }

        holder.userName.visibility = View.VISIBLE
        getUserInfo(holder.profileImage, holder.userName, notification.getUser())

        if (notification.isIsPost()) {
            holder.postImage.visibility = View.VISIBLE
            if (notification.getText().contains("commented:") && notification.getPostImage().isNullOrEmpty()) {
                holder.postImage.setImageResource(R.drawable.ic_thought)
            } else {
                loadPostImage(holder.postImage, notification.getPost(), notification)
            }
        } else {
            holder.postImage.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            val editor = mContext.getSharedPreferences("PREFS", Context.MODE_PRIVATE).edit()
            if (notification.isIsPost()) {
                editor.putString("postId", notification.getPost()).apply()
                (mContext as FragmentActivity).supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, PostDetailsFragment())
                    .commit()
            } else {
                editor.putString("profileId", notification.getUser()).apply()
                (mContext as FragmentActivity).supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, ProfileFragment())
                    .commit()
            }
        }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val postImage: ImageView = itemView.findViewById(R.id.notification_post_image)
        val profileImage: CircleImageView = itemView.findViewById(R.id.notification_profile_image)
        val userName: TextView = itemView.findViewById(R.id.username_notification)
        val text: TextView = itemView.findViewById(R.id.comment_notification)
    }

    private fun getUserInfo(imageView: ImageView, usernameView: TextView, userId: String) {
        val ref = FirebaseDatabase.getInstance().getReference("Users").child(userId)
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        usernameView.text = user.getUsername()
                        if (!user.getImage().isNullOrEmpty()) {
                            Picasso.get().load(user.getImage())
                                .placeholder(R.drawable.profile)
                                .into(imageView)
                        } else {
                            imageView.setImageResource(R.drawable.profile)
                        }
                    } else {
                        usernameView.text = "Unknown"
                        imageView.setImageResource(R.drawable.profile)
                    }
                } else {
                    usernameView.text = "User"
                    imageView.setImageResource(R.drawable.profile)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationAdapter", "User info error: ${error.message}")
                usernameView.text = "Error"
            }
        })
    }

    private fun loadPostImage(imageView: ImageView, postId: String, notification: Notification) {
        val postImageUrl = notification.getPostImage()
        if (!postImageUrl.isNullOrEmpty()) {
            Picasso.get().load(postImageUrl)
                .placeholder(R.drawable.image_placeholder)
                .error(R.drawable.image_placeholder)
                .into(imageView)
        } else {
            fetchPostImageFromDatabase(imageView, postId)
        }
    }

    private fun fetchPostImageFromDatabase(imageView: ImageView, postId: String) {
        val ref = FirebaseDatabase.getInstance().getReference("Posts").child(postId)
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val imageUrl = snapshot.child("postimage").value?.toString()
                if (!imageUrl.isNullOrEmpty()) {
                    Picasso.get().load(imageUrl)
                        .placeholder(R.drawable.image_placeholder)
                        .into(imageView)
                } else {
                    imageView.setImageResource(R.drawable.image_placeholder)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationAdapter", "Post image error: ${error.message}")
                imageView.setImageResource(R.drawable.image_placeholder)
            }
        })
    }
}

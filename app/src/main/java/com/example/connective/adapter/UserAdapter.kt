package com.example.connective.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.collection.emptyLongSet
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.MainActivity
import com.example.connective.R
import com.example.connective.UserProfileActivity
import com.example.connective.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.squareup.picasso.Picasso

class UserAdapter(
    private val mContext: Context,
    private var mUser: List<User>
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    private val firebaseUser: FirebaseUser? = FirebaseAuth.getInstance().currentUser

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.user_item_layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = mUser[position]
        holder.userNameTextView.text = user.getUsername()
        holder.userFullNameTextView.text = user.getFullName()

        if (user.getImage().isNotEmpty()) {
            Picasso.get().load(user.getImage()).placeholder(R.drawable.profile).into(holder.userProfileImage)
        } else {
            holder.userProfileImage.setImageResource(R.drawable.profile)
        }

        checkFollowingStatus(user.getUid(), holder.followButton)

        // Open UserProfileActivity when user is clicked
        holder.itemView.setOnClickListener {
            if (user.getUid() == firebaseUser?.uid) {
                val intent = Intent(mContext, MainActivity::class.java)
                intent.putExtra("publisherId", user.getUid())
                mContext.startActivity(intent)
            } else {
                val intent = Intent(mContext, UserProfileActivity::class.java)
                intent.putExtra("userId", user.getUid())
                mContext.startActivity(intent)
            }
        }


        holder.followButton.setOnClickListener {
            val currentUserId = firebaseUser?.uid ?: return@setOnClickListener

            if (holder.followButton.text.toString() == mContext.getString(R.string.follow)) {
                FirebaseDatabase.getInstance().reference
                    .child("Follow").child(currentUserId)
                    .child("Following").child(user.getUid())
                    .setValue(true).addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            FirebaseDatabase.getInstance().reference
                                .child("Follow").child(user.getUid())
                                .child("Followers").child(currentUserId)
                                .setValue(true)
                        }
                    }

                addNotification(user.getUid())
            } else {
                FirebaseDatabase.getInstance().reference
                    .child("Follow").child(currentUserId)
                    .child("Following").child(user.getUid())
                    .removeValue().addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            FirebaseDatabase.getInstance().reference
                                .child("Follow").child(user.getUid())
                                .child("Followers").child(currentUserId)
                                .removeValue()
                        }
                    }
            }
        }
    }

    override fun getItemCount(): Int {
        return mUser.size
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userNameTextView: TextView = itemView.findViewById(R.id.user_name_search)
        val userFullNameTextView: TextView = itemView.findViewById(R.id.user_full_name_search)
        val userProfileImage: ImageView = itemView.findViewById(R.id.user_profile_image_search)
        val followButton: Button = itemView.findViewById(R.id.follow_btn_search)
    }

    private fun checkFollowingStatus(uid: String, followButton: Button) {
        val currentUserId = firebaseUser?.uid ?: return
        val followingRef = FirebaseDatabase.getInstance().reference
            .child("Follow").child(currentUserId)
            .child("Following")

        followingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.child(uid).exists()) {
                    followButton.text = mContext.getString(R.string.following)
                } else {
                    followButton.text = mContext.getString(R.string.follow)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
    private fun addNotification(userId: String){

        val notiRef = FirebaseDatabase.getInstance()
            .reference.child("Notifications")
            .child(userId)

        val notiMap = HashMap<String,Any>()
        notiMap["userid"] = firebaseUser!!.uid
        notiMap["text"] = "started following you "
        notiMap["postid"] = ""
        notiMap["ispost"] = false

        notiRef.push().setValue(notiMap)
    }

}

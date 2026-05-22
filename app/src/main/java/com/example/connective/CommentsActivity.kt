package com.example.connective

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.adapter.CommentsAdapter
import com.example.connective.databinding.ActivityCommentsBinding
import com.example.connective.model.Comment
import com.example.connective.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.squareup.picasso.Picasso

class CommentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCommentsBinding
    private var postId = ""
    private var publisherId = ""
    private var postImage: String = ""
    private var firebaseUser: FirebaseUser? = null
    private var commentAdapter: CommentsAdapter? = null
    private var commentList: MutableList<Comment>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        postId = intent.getStringExtra("postId") ?: ""
        publisherId = intent.getStringExtra("publisherId") ?: ""

        firebaseUser = FirebaseAuth.getInstance().currentUser

        val recyclerView: RecyclerView = binding.recyclerViewComments
        val linearLayoutManager = LinearLayoutManager(this)
        linearLayoutManager.reverseLayout = true
        recyclerView.layoutManager = linearLayoutManager

        commentList = ArrayList()
        commentAdapter = CommentsAdapter(this, commentList!!)
        recyclerView.adapter = commentAdapter

        userInfo()
        readComments()
        getPostImage()

        binding.postComment.setOnClickListener {
            val commentText = binding.addComment.text.toString()
            if (commentText.isEmpty()) {
                Toast.makeText(this, "Please write a comment first.", Toast.LENGTH_LONG).show()
            } else {
                addComment(commentText)
            }
        }
    }

    private fun addComment(commentText: String) {
        val commentRef = FirebaseDatabase.getInstance().reference
            .child("Comments")
            .child(postId)

        val commentsMap = HashMap<String, Any>()
        commentsMap["comment"] = commentText
        commentsMap["publisher"] = firebaseUser!!.uid

        commentRef.push().setValue(commentsMap)
        addNotification(commentText)
        binding.addComment.text.clear()
    }

    private fun userInfo() {
        val userRef = FirebaseDatabase.getInstance().reference
            .child("Users")
            .child(firebaseUser!!.uid)

        userRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                user?.let {
                    Picasso.get()
                        .load(it.getImage())
                        .placeholder(R.drawable.profile)
                        .into(binding.profileImageComment)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getPostImage() {
        val postRef = FirebaseDatabase.getInstance().reference
            .child("Posts")
            .child(postId)

        postRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val type = snapshot.child("type").value?.toString()
                val image = snapshot.child("postimage").value?.toString() ?: ""

                if ((type == "image" && image.isNotEmpty()) || (type == null && image.isNotEmpty())) {
                    Picasso.get()
                        .load(image)
                        .placeholder(R.drawable.profile)
                        .into(binding.postImageComment)
                    binding.postImageComment.visibility = View.VISIBLE
                } else {
                    binding.postImageComment.visibility = View.GONE
                }

                postImage = image // Save for notifications
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun readComments() {
        val commentsRef = FirebaseDatabase.getInstance()
            .reference
            .child("Comments")
            .child(postId)

        commentsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                commentList!!.clear()
                for (dataSnap in snapshot.children) {
                    val comment = dataSnap.getValue(Comment::class.java)
                    comment?.let { commentList!!.add(it) }
                }
                commentAdapter!!.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun addNotification(commentText: String) {
        val notiRef = FirebaseDatabase.getInstance()
            .reference.child("Notifications")
            .child(publisherId)

        val notiMap = HashMap<String, Any>()
        notiMap["user"] = firebaseUser!!.uid
        notiMap["text"] = "commented: $commentText"
        notiMap["postid"] = postId
        notiMap["ispost"] = true
        notiMap["postimage"] = postImage

        notiRef.push().setValue(notiMap)
    }
}

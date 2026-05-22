package com.example.connective.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.CommentsActivity
import com.example.connective.R
import com.example.connective.ShowUsersActivity
import com.example.connective.model.Post
import com.example.connective.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView

class PostAdapter(private val context: Context, private val postList: List<Post>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var firebaseUser: FirebaseUser? = null

    private val VIEW_TYPE_THOUGHT = 1
    private val VIEW_TYPE_IMAGE_POST = 0

    override fun getItemCount(): Int = postList.size

    override fun getItemViewType(position: Int): Int {
        return if (postList[position].getIsThought()) VIEW_TYPE_THOUGHT else VIEW_TYPE_IMAGE_POST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_THOUGHT) {
            val view = LayoutInflater.from(context).inflate(R.layout.thought_layout, parent, false)
            ThoughtViewHolder(view)
        } else {
            val view = LayoutInflater.from(context).inflate(R.layout.post_layout, parent, false)
            PostViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        firebaseUser = FirebaseAuth.getInstance().currentUser
        val post = postList[position]

        if (holder is ThoughtViewHolder) {
            // Set data
            holder.thoughtText.text = post.getDescription()

            // Load user info
            publisherInfo(holder.profileImage, holder.userName, holder.publisher, post.getPublisher())

            // Likes & comments
            isLikes(post.getPostId(), holder.likeButton)
            numberOfLikes(holder.likes, post.getPostId())
            getTotalComments(holder.comment, post.getPostId())


            // Click events
            val commentIntent = Intent(context, CommentsActivity::class.java).apply {
                putExtra("postId", post.getPostId())
                putExtra("publisherId", post.getPublisher())
            }

            holder.comment.setOnClickListener { context.startActivity(commentIntent) }
            holder.likeButton.setOnClickListener {
                if (holder.likeButton.tag == "Like") {
                    FirebaseDatabase.getInstance().reference
                        .child("Likes").child(post.getPostId()).child(firebaseUser!!.uid)
                        .setValue(true)
                    addNotification(post.getPublisher(), post.getPostId(), "")
                } else {
                    FirebaseDatabase.getInstance().reference
                        .child("Likes").child(post.getPostId()).child(firebaseUser!!.uid)
                        .removeValue()
                }
            }



        } else if (holder is PostViewHolder) {
            val postImageUrl = post.getPostImage()
            if (!postImageUrl.isNullOrEmpty()) {
                Picasso.get().load(postImageUrl)
                    .placeholder(R.drawable.image_placeholder)
                    .into(holder.postImage)
            } else {
                holder.postImage.setImageResource(R.drawable.image_placeholder)
            }

            if (post.getDescription().isNullOrEmpty()) {
                holder.description.visibility = View.GONE
            } else {
                holder.description.visibility = View.VISIBLE
                holder.description.text = post.getDescription()
            }

            publisherInfo(holder.profileImage, holder.userName, holder.publisher, post.getPublisher())
            isLikes(post.getPostId(), holder.likeButton)
            numberOfLikes(holder.likes, post.getPostId())
            getTotalComments(holder.comment, post.getPostId())
            checkSavedStatus(post.getPostId(), holder.saveButton)

            val commentIntent = Intent(context, CommentsActivity::class.java).apply {
                putExtra("postId", post.getPostId())
                putExtra("publisherId", post.getPublisher())
            }

            holder.commentButton.setOnClickListener { context.startActivity(commentIntent) }
            holder.comment.setOnClickListener { context.startActivity(commentIntent) }

            holder.likes.setOnClickListener {
                val intent = Intent(context, ShowUsersActivity::class.java)
                intent.putExtra("id", post.getPostId())
                intent.putExtra("title", "likes")
                context.startActivity(intent)
            }

            holder.saveButton.setOnClickListener {
                val saveRef = FirebaseDatabase.getInstance().reference
                    .child("Saves").child(firebaseUser!!.uid).child(post.getPostId())
                if (holder.saveButton.tag == "Save") {
                    saveRef.setValue(true)
                } else {
                    saveRef.removeValue()
                }
            }

            holder.likeButton.setOnClickListener {
                if (holder.likeButton.tag == "Like") {
                    FirebaseDatabase.getInstance().reference
                        .child("Likes").child(post.getPostId()).child(firebaseUser!!.uid)
                        .setValue(true)
                    addNotification(post.getPublisher(), post.getPostId(), postImageUrl)
                } else {
                    FirebaseDatabase.getInstance().reference
                        .child("Likes").child(post.getPostId()).child(firebaseUser!!.uid)
                        .removeValue()
                }
            }
        }
    }

    // ------------------- ViewHolders -------------------

    inner class ThoughtViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: CircleImageView = view.findViewById(R.id.thought_profile_image)
        val userName: TextView = view.findViewById(R.id.thought_username)
        val publisher: TextView = view.findViewById(R.id.thought_publisher)
        val thoughtText: TextView = view.findViewById(R.id.thought_text)
        val likeButton: ImageView = view.findViewById(R.id.thought_like_btn)
        val comment: TextView = view.findViewById(R.id.thought_comments)
        val likes: TextView = view.findViewById(R.id.thought_likes)

    }

    inner class PostViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val profileImage: CircleImageView = view.findViewById(R.id.user_profile_image_post)
        val postImage: ImageView = view.findViewById(R.id.post_image_home)
        val likeButton: ImageView = view.findViewById(R.id.post_image_like_btn)
        val commentButton: ImageView = view.findViewById(R.id.post_image_comment_btn)
        val saveButton: ImageView = view.findViewById(R.id.post_save_comment_btn)
        val userName: TextView = view.findViewById(R.id.user_name_search)
        val likes: TextView = view.findViewById(R.id.likes)
        val publisher: TextView = view.findViewById(R.id.publisher)
        val description: TextView = view.findViewById(R.id.description)
        val comment: TextView = view.findViewById(R.id.comments)
    }

    // ------------------- Firebase Helpers -------------------

    private fun publisherInfo(profileImage: CircleImageView, userName: TextView, publisher: TextView, publisherId: String) {
        val ref = FirebaseDatabase.getInstance().reference.child("Users").child(publisherId)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                if (user != null) {
                    if (!user.getImage().isNullOrEmpty()) {
                        Picasso.get().load(user.getImage()).placeholder(R.drawable.profile).into(profileImage)
                    } else {
                        profileImage.setImageResource(R.drawable.profile)
                    }
                    userName.text = user.getUsername()
                    publisher.text = user.getFullName()
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun isLikes(postId: String, likeButton: ImageView) {
        val ref = FirebaseDatabase.getInstance().reference.child("Likes").child(postId)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.child(firebaseUser!!.uid).exists()) {
                    likeButton.setImageResource(R.drawable.heart_clicked)
                    likeButton.tag = "Liked"
                } else {
                    likeButton.setImageResource(R.drawable.heart_not_clicked)
                    likeButton.tag = "Like"
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun numberOfLikes(likes: TextView, postId: String) {
        val ref = FirebaseDatabase.getInstance().reference.child("Likes").child(postId)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                likes.text = context.getString(R.string.likes_text, snapshot.childrenCount)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getTotalComments(comments: TextView, postId: String) {
        val ref = FirebaseDatabase.getInstance().reference.child("Comments").child(postId)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                comments.text = context.getString(R.string.comments_text, snapshot.childrenCount)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun checkSavedStatus(postId: String, imageView: ImageView) {
        val ref = FirebaseDatabase.getInstance().reference.child("Saves").child(firebaseUser!!.uid)
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.child(postId).exists()) {
                    imageView.setImageResource(R.drawable.save_large_icon)
                    imageView.tag = "Saved"
                } else {
                    imageView.setImageResource(R.drawable.save_unfilled_large_icon)
                    imageView.tag = "Save"
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun addNotification(publisherId: String, postId: String, postImageUrl: String) {
        val currentUserId = FirebaseAuth.getInstance().currentUser!!.uid
        if (publisherId == currentUserId) return

        val notificationRef = FirebaseDatabase.getInstance()
            .getReference("Notifications")
            .child(publisherId)

        val notification = HashMap<String, Any>()
        notification["user"] = currentUserId
        notification["text"] = "liked your post"
        notification["postid"] = postId
        notification["ispost"] = true
        if (postImageUrl.isNotEmpty()) {
            notification["postimage"] = postImageUrl
        }

        notificationRef.push().setValue(notification)
    }
}

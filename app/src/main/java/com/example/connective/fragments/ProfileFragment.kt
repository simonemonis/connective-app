package com.example.connective.fragments

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.AccountSettingsActivity
import com.example.connective.ShowUsersActivity
import com.example.connective.adapter.MyimagesAdapter
import com.example.connective.model.Post
import com.example.connective.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*
import com.squareup.picasso.Picasso

class ProfileFragment : Fragment() {

    private lateinit var profileId: String
    private lateinit var firebaseUser: FirebaseUser
    private lateinit var editProfileButton: Button
    private lateinit var followersCount: TextView
    private lateinit var followingCount: TextView
    private lateinit var postsCount: TextView
    private lateinit var username: TextView
    private lateinit var fullname: TextView
    private lateinit var bio: TextView
    private lateinit var profileImage: ImageView

    private lateinit var recyclerViewUploaded: RecyclerView
    private lateinit var recyclerViewSaved: RecyclerView

    private var postList: ArrayList<Post> = ArrayList()
    private var postListSaved: ArrayList<Post> = ArrayList()
    private var mySavesImg: ArrayList<String> = ArrayList()

    private lateinit var uploadedImagesAdapter: MyimagesAdapter
    private lateinit var savedImagesAdapter: MyimagesAdapter

    private lateinit var gridButton: ImageView
    private lateinit var saveButton: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        firebaseUser = FirebaseAuth.getInstance().currentUser!!
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        editProfileButton = view.findViewById(R.id.edit_profile)
        followersCount = view.findViewById(R.id.total_followers)
        followingCount = view.findViewById(R.id.total_following)
        postsCount = view.findViewById(R.id.total_posts)
        username = view.findViewById(R.id.profile_fragment_username)
        fullname = view.findViewById(R.id.full_name_profile_frag)
        bio = view.findViewById(R.id.bio_profile_frag)
        profileImage = view.findViewById(R.id.pro_image_profile_image)
        gridButton = view.findViewById(R.id.image_grid_view_btn)
        saveButton = view.findViewById(R.id.image_save_btn)

        recyclerViewUploaded = view.findViewById(R.id.recycler_view_posts)
        recyclerViewSaved = view.findViewById(R.id.recycler_view_saved_pic)

        recyclerViewUploaded.setHasFixedSize(true)
        recyclerViewSaved.setHasFixedSize(true)

        recyclerViewUploaded.layoutManager = GridLayoutManager(context, 3)
        recyclerViewSaved.layoutManager = GridLayoutManager(context, 3)

        uploadedImagesAdapter = MyimagesAdapter(requireContext(), postList)
        savedImagesAdapter = MyimagesAdapter(requireContext(), postListSaved)

        recyclerViewUploaded.adapter = uploadedImagesAdapter
        recyclerViewSaved.adapter = savedImagesAdapter

        profileId = arguments?.getString("profileId") ?: firebaseUser.uid

        if (profileId == firebaseUser.uid) {
            editProfileButton.text = getString(R.string.edit_profile)
        } else {
            checkFollowStatus()
        }

        gridButton.setOnClickListener {
            recyclerViewUploaded.visibility = View.VISIBLE
            recyclerViewSaved.visibility = View.GONE
        }

        saveButton.setOnClickListener {
            recyclerViewUploaded.visibility = View.GONE
            recyclerViewSaved.visibility = View.VISIBLE
        }

        // Corrected followersCount and followingCount click listeners
        followersCount.setOnClickListener {
            val intent = Intent(context, ShowUsersActivity::class.java)
            intent.putExtra("id", profileId)
            intent.putExtra("title", "followers")
            startActivity(intent)
        }

        followingCount.setOnClickListener {
            val intent = Intent(context, ShowUsersActivity::class.java)
            intent.putExtra("id", profileId)
            intent.putExtra("title", "following")
            startActivity(intent)
        }

        editProfileButton.setOnClickListener {
            val getButtonText = editProfileButton.text.toString()
            when (getButtonText) {
                "Edit Profile" -> startActivity(Intent(context, AccountSettingsActivity::class.java))
                "Follow" -> {
                    FirebaseDatabase.getInstance().reference
                        .child("Follow").child(firebaseUser.uid)
                        .child("Following").child(profileId)
                        .setValue(true)
                    FirebaseDatabase.getInstance().reference
                        .child("Follow").child(profileId)
                        .child("Followers").child(firebaseUser.uid)
                        .setValue(true)

                    addNotification()
                }


                "Following" -> {
                    FirebaseDatabase.getInstance().reference
                        .child("Follow").child(firebaseUser.uid)
                        .child("Following").child(profileId)
                        .removeValue()
                    FirebaseDatabase.getInstance().reference
                        .child("Follow").child(profileId)
                        .child("Followers").child(firebaseUser.uid)
                        .removeValue()
                }
            }
        }

        getFollowers()
        getFollowing()
        userInfo()
        loadUserPosts()
        getTotalNumberOfPosts()
        mySaves()

        return view
    }

    private fun checkFollowStatus() {
        val followingRef = FirebaseDatabase.getInstance().reference
            .child("Follow").child(firebaseUser.uid)
            .child("Following")

        followingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return
                editProfileButton.text = if (snapshot.child(profileId).exists()) {
                    getString(R.string.following)
                } else {
                    getString(R.string.follow)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun getFollowers() {
        FirebaseDatabase.getInstance().reference
            .child("Follow").child(profileId).child("Followers")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (isAdded) {
                        followersCount.text = snapshot.childrenCount.toString()
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun getFollowing() {
        FirebaseDatabase.getInstance().reference
            .child("Follow").child(profileId).child("Following")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (isAdded) {
                        followingCount.text = snapshot.childrenCount.toString()
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun userInfo() {
        FirebaseDatabase.getInstance().reference
            .child("Users").child(profileId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!isAdded || !snapshot.exists()) return
                    val user = snapshot.getValue(User::class.java)
                    user?.let {
                        username.text = it.getUsername()
                        fullname.text = it.getFullName()
                        bio.text = it.getBio()
                        if (it.getImage().isNotEmpty()) {
                            Picasso.get()
                                .load(it.getImage())
                                .placeholder(R.drawable.profile)
                                .into(profileImage)
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun loadUserPosts() {
        FirebaseDatabase.getInstance().reference.child("Posts")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!isAdded) return
                    postList.clear()
                    for (postSnapshot in snapshot.children) {
                        val post = postSnapshot.getValue(Post::class.java)
                        if (post != null &&
                            post.getPublisher() == profileId &&
                            (try { !post.getIsThought() } catch (e: Exception) { true })) {
                            postList.add(post)
                        }
                    }
                    postList.sortByDescending { it.getTimestamp() }
                    uploadedImagesAdapter.notifyDataSetChanged()
                    postsCount.text = postList.size.toString()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }


    private fun getTotalNumberOfPosts() {
        FirebaseDatabase.getInstance().reference.child("Posts")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var counter = 0
                    for (snap in snapshot.children) {
                        val post = snap.getValue(Post::class.java)
                        if (post != null && post.getPublisher() == profileId) {
                            counter++
                        }
                    }
                    postsCount.text = counter.toString()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun mySaves() {
        val savedRef = FirebaseDatabase.getInstance().reference
            .child("Saves").child(firebaseUser.uid)

        savedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                mySavesImg.clear()
                if (snapshot.exists()) {
                    for (snap in snapshot.children) {
                        snap.key?.let { mySavesImg.add(it) }
                    }
                    readSavedImagesData()
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun readSavedImagesData() {
        FirebaseDatabase.getInstance().reference.child("Posts")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    postListSaved.clear()
                    for (snap in snapshot.children) {
                        val post = snap.getValue(Post::class.java)
                        if (post != null &&
                            mySavesImg.contains(post.getPostId()) &&
                            (try { !post.getIsThought() } catch (e: Exception) { true })) {
                            postListSaved.add(post)
                        }
                    }
                    savedImagesAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }


    override fun onStop() {
        super.onStop()
        context?.getSharedPreferences("PREFS", Context.MODE_PRIVATE)?.edit()?.apply {
            putString("profileId", firebaseUser.uid)
            apply()
        }
    }

    override fun onPause() {
        super.onPause()
        context?.getSharedPreferences("PREFS", Context.MODE_PRIVATE)?.edit()?.apply {
            putString("profileId", firebaseUser.uid)
            apply()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        context?.getSharedPreferences("PREFS", Context.MODE_PRIVATE)?.edit()?.apply {
            putString("profileId", firebaseUser.uid)
            apply()
        }
    }

    private fun addNotification(){

        val notiRef = FirebaseDatabase.getInstance()
            .reference.child("Notifications")
            .child(profileId)

        val notiMap = HashMap<String,Any>()
        notiMap["userid"] = firebaseUser!!.uid
        notiMap["text"] = "started following you "
        notiMap["postid"] = ""
        notiMap["ispost"] = false

        notiRef.push().setValue(notiMap)
    }
}

package com.example.connective.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.adapter.PostAdapter
import com.example.connective.model.Post
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

import com.example.connective.CreateThoughtActivity

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var postAdapter: PostAdapter? = null
    private var postList: MutableList<Post>? = null
    private var followingLists: MutableList<String>? = null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // 🔹 Setup Post RecyclerView
        val recyclerView: RecyclerView = view.findViewById(R.id.recycler_view_home)
        val linearLayoutManager = LinearLayoutManager(context)
        linearLayoutManager.reverseLayout = true
        linearLayoutManager.stackFromEnd = true
        recyclerView.layoutManager = linearLayoutManager

        postList = ArrayList()
        postAdapter = context?.let { PostAdapter(it, postList as ArrayList<Post>) }
        recyclerView.adapter = postAdapter



        // 🔹 Setup FAB for Thought Creation
        val fabCreateThought = view.findViewById<FloatingActionButton>(R.id.fab_create_thought)
        fabCreateThought.setOnClickListener {
            startActivity(Intent(context, CreateThoughtActivity::class.java))
        }

        // 🔹 Start fetching data
        checkFollowings()

        return view
    }

    private fun checkFollowings() {
        followingLists = ArrayList()

        val followingRef = FirebaseDatabase.getInstance().reference
            .child("Follow").child(FirebaseAuth.getInstance().currentUser!!.uid)
            .child("Following")

        followingRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                if (dataSnapshot.exists()) {
                    (followingLists as ArrayList<String>).clear()
                    for (childSnapshot in dataSnapshot.children) {
                        childSnapshot.key?.let {
                            (followingLists as ArrayList<String>).add(it)
                        }
                    }
                    retrievePosts()

                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun retrievePosts() {
        val postsRef = FirebaseDatabase.getInstance().reference.child("Posts")

        postsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                postList?.clear()

                for (snapshot in dataSnapshot.children) {
                    val post = snapshot.getValue(Post::class.java)
                    for (id in followingLists!!) {
                        if (post?.getPublisher() == id) {
                            postList!!.add(post)
                        }
                    }
                }
                postAdapter!!.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }


}

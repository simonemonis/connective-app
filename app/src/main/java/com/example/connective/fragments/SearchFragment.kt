package com.example.connective.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.adapter.UserAdapter
import com.example.connective.model.User
import com.google.firebase.database.*

class SearchFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var noResultsText: TextView
    private lateinit var userAdapter: UserAdapter
    private var mUser: MutableList<User> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        recyclerView = view.findViewById(R.id.recycler_view_search)
        searchEditText = view.findViewById(R.id.search_edit_text)
        searchButton = view.findViewById(R.id.search_button)
        noResultsText = view.findViewById(R.id.no_users_text) // Add this TextView in your XML

        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(context)

        userAdapter = UserAdapter(requireContext(), mUser)
        recyclerView.adapter = userAdapter

        retrieveUsers()

        searchButton.setOnClickListener {
            val searchText = searchEditText.text.toString().trim()
            if (searchText.isNotEmpty()) {
                searchUser(searchText)
            } else {
                Toast.makeText(context, "Enter a name to search", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun retrieveUsers() {
        val userRef = FirebaseDatabase.getInstance().getReference("Users")

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                mUser.clear()
                for (snapshot in dataSnapshot.children) {
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        mUser.add(user)
                        Log.d("RetrieveUsers", "User: ${user.getUsername()} - ${user.getFullName()}")
                    }
                }
                userAdapter.notifyDataSetChanged()
                toggleResultView()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SearchFragment", "Database error: ${error.message}")
            }
        })
    }

    private fun searchUser(input: String) {
        val query = FirebaseDatabase.getInstance().getReference("Users")

        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                mUser.clear()
                for (snapshot in dataSnapshot.children) {
                    val user = snapshot.getValue(User::class.java)
                    if (user != null && user.getFullName().contains(input, ignoreCase = true)) {
                        mUser.add(user)
                        Log.d("SearchUser", "User found: ${user.getUsername()}")
                    }
                }
                userAdapter.notifyDataSetChanged()
                toggleResultView()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SearchUser", "Database error: ${error.message}")
            }
        })
    }

    private fun toggleResultView() {
        if (mUser.isEmpty()) {
            recyclerView.visibility = View.GONE
            noResultsText.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            noResultsText.visibility = View.GONE
        }
    }
}

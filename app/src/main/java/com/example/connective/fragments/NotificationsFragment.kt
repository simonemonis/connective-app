package com.example.connective.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.adapter.NotificationAdapter
import com.example.connective.model.Notification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.Collections

class NotificationsFragment : Fragment() {

    private var notificationList: ArrayList<Notification>? = null
    private var notificationAdapter: NotificationAdapter? = null
    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        recyclerView = view.findViewById(R.id.recycler_view_notifications)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(context)

        notificationList = ArrayList()
        notificationAdapter = NotificationAdapter(requireContext(), notificationList!!)
        recyclerView.adapter = notificationAdapter

        readNotification()

        return view
    }

    private fun readNotification() {
        val notiRef = FirebaseDatabase.getInstance()
            .reference.child("Notifications")
            .child(FirebaseAuth.getInstance().currentUser!!.uid)

        notiRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    notificationList!!.clear()

                    for (snap in snapshot.children) {
                        val notification = snap.getValue(Notification::class.java)
                        if (notification != null) {
                            // Log notification details to check values
                            Log.d("NotificationsFragment", "Notification: userID=${notification.getUser()}, text=${notification.getText()}, isPost=${notification.isIsPost()}")
                            notificationList!!.add(notification)
                        }
                    }

                    // Log the total notifications loaded
                    Log.d("NotificationsFragment", "Loaded ${notificationList!!.size} notifications")

                    Collections.reverse(notificationList)
                    notificationAdapter!!.notifyDataSetChanged()
                } else {
                    Log.d("NotificationsFragment", "No notifications found")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationsFragment", "Error loading notifications: ${error.message}")
            }
        })
    }
}
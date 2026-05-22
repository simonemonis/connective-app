package com.example.connective

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.connective.fragments.ProfileFragment

class UserProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        val userId = intent.getStringExtra("userId")

        if (userId != null) {
            val profileFragment = ProfileFragment()
            val bundle = Bundle()
            bundle.putString("profileId", userId)
            profileFragment.arguments = bundle

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container_user_profile, profileFragment)
                .commit()
        }
    }
}

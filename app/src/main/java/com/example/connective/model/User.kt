package com.example.connective.model

class User {

   private var username: String = ""
   private var fullName: String = ""
   private var uid: String = ""
   private var bio: String = ""  // Fixed bio placement
   private var image: String = ""

    constructor()

    constructor(username: String, fullName: String, uid: String, bio: String, image: String) {
        this.username = username
        this.fullName = fullName
        this.uid = uid
        this.bio = bio   // Added bio in constructor
        this.image = image
    }

    fun getUsername(): String = username
    fun setUsername(username: String) { this.username = username }

    fun getFullName(): String = fullName
    fun setFullName(fullName: String) { this.fullName = fullName }

    fun getUid(): String = uid
    fun setUid(uid: String) { this.uid = uid }

    fun getBio(): String = bio  // Now correctly defined
    fun setBio(bio: String) { this.bio = bio }

    fun getImage(): String = image
    fun setImage(image: String) { this.image = image }
}
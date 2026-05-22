package com.example.connective.model

class Post {
    private var postid: String = ""
    private var postimage: String = ""
    private var publisher: String = ""
    private var description: String = ""
    private var timestamp: Long = 0
    private var isThought: Boolean = false // New field for status updates/thoughts

    constructor()

    constructor(postid: String, postimage: String, publisher: String, description: String, timestamp: Long, isThought: Boolean = false) {
        this.postid = postid
        this.postimage = postimage
        this.publisher = publisher
        this.description = description
        this.timestamp = timestamp
        this.isThought = isThought
    }

    fun getPostId(): String = postid
    fun getPostImage(): String = postimage
    fun getPublisher(): String = publisher
    fun getDescription(): String = description
    fun getTimestamp(): Long = timestamp
    fun getIsThought(): Boolean = isThought

    fun setPostId(postid: String) { this.postid = postid }
    fun setPostImage(postimage: String) { this.postimage = postimage }
    fun setPublisher(publisher: String) { this.publisher = publisher }
    fun setDescription(description: String) { this.description = description }
    fun setTimestamp(timestamp: Long) { this.timestamp = timestamp }
    fun setIsThought(isThought: Boolean) { this.isThought = isThought }
}
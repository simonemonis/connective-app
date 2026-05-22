package com.example.connective.model

import org.w3c.dom.Text

class Notification {

    private var user: String = ""
    private var text: String = ""
    private var postid: String = ""
    private var ispost = false
    private var postimage: String = ""

    constructor()

    constructor(user: String, text: String, postid: String, ispost: Boolean,postImage: String) {
        this.user = user
        this.text = text
        this.postid = postid
        this.ispost = ispost
        this.postimage = postImage

    }

    fun getUser(): String {
        return user
    }

    fun getText(): String {
        return text
    }

    fun getPost(): String {
        return postid
    }

    fun isIsPost(): Boolean {
        return ispost
    }

    fun getPostImage(): String {
        return postimage
    }


    fun setUser(user: String) {
        this.user = user
    }

    fun setText(text: String) {
        this.text = text
    }

    fun setPostId(postid: String) {
        this.postid = postid
    }

    fun setIsPost(ispost: Boolean) {
        this.ispost = ispost
    }


    fun setPostImage(postimage: String) {
        this.postimage = postimage
    }
}

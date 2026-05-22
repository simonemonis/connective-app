package com.example.connective.model

import java.util.concurrent.Flow.Publisher

class Comment
{
    private var comment:String = ""
    private var publisher :String= ""

    constructor()

    constructor(comment : String, publisher: String) {
        this.comment = comment
        this.publisher = publisher

    }

    fun getComment() : String{
        return comment
    }

    fun getPublisher() : String{
        return publisher
    }

    fun setComment (comment: String){
        this.comment = comment
    }

    fun setPublisher(publisher: String) {
        this.publisher = publisher  // FIXED: Was incorrectly using 'comment' parameter instead of 'publisher'
    }
}
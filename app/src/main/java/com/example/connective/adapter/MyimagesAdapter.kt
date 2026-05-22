package com.example.connective.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.view.menu.MenuView.ItemView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.connective.R
import com.example.connective.fragments.PostDetailsFragment
import com.example.connective.model.Post
import com.squareup.picasso.Picasso
import javax.annotation.Nonnull

class MyimagesAdapter(private val mContext:Context,mPost: List<Post>)
    :RecyclerView.Adapter<MyimagesAdapter.ViewHolder?>()
{
        private  var mPost :List<Post>? = null

    init {
        this.mPost = mPost
    }

        inner class ViewHolder(@Nonnull itemView: View)
            :RecyclerView.ViewHolder(itemView)
        {
                var postImage :ImageView

                init{
                    postImage = itemView.findViewById(R.id.post_image)
                }
            }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(mContext).inflate(R.layout.images_item_layout,parent,false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return mPost!!.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post: Post = mPost!![position]
        Picasso.get().load(post.getPostImage()).into(holder.postImage)

        holder.postImage.setOnClickListener {
            val editor = mContext.getSharedPreferences("PREFS", Context.MODE_PRIVATE).edit()
            editor.putString("postId",post.getPostId())
            editor.apply()
            (mContext as FragmentActivity).supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container,PostDetailsFragment()).commit()
        }
    }



}
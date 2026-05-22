package com.example.connective

import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils


    object CloudinaryConfig {
        private val cloudinary: Cloudinary = Cloudinary(ObjectUtils.asMap(
            "cloud_name", "dwkr5mcvh",
            "api_key", "678441747972417",
            "api_secret", "r5STNyLTuyLkVbdMHHBiyU2iQ7Q"
        ))

        fun getCloudinaryInstance(): Cloudinary {
            return cloudinary
        }
    }

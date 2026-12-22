
package com.example.campushub.data.model

import com.google.gson.annotations.SerializedName

data class Material(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("course_id")
    val courseId: Int,

    @SerializedName("file_name")
    val fileName: String,

    @SerializedName("file_type")
    val fileType: String
)

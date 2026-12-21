
package com.example.campushub.data.remote

import com.example.campushub.data.model.Material
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

interface MaterialApi {

    @GET("api/courses/{id}/materials")
    suspend fun getMaterials(
        @Path("id") courseId: Int
    ): List<Material>

    @Streaming
    @GET("uploads/{fileName}")
    suspend fun downloadPdf(
        @Path("fileName") fileName: String
    ): Response<ResponseBody>
}

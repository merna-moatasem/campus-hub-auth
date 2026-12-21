package com.example.campushub.data.repository

import android.content.Context
import com.example.campushub.data.model.Material
import com.example.campushub.data.remote.RetrofitClient
import java.io.File

class MaterialRepository {

    suspend fun getMaterials(courseId: Int): List<Material> {
        return RetrofitClient.materialApi.getMaterials(courseId)
    }

    suspend fun downloadPdf(
        context: Context,
        fileName: String
    ): File {
        val response = RetrofitClient.materialApi.downloadPdf(fileName)

        if (!response.isSuccessful) {
            throw Exception("Failed to download PDF")
        }

        val body = response.body()
            ?: throw Exception("Empty PDF file")

        val pdfDirectory = File(context.cacheDir, "pdfs")
        pdfDirectory.mkdirs()

        val pdfFile = File(pdfDirectory, fileName)

        body.byteStream().use { input ->
            pdfFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return pdfFile
    }
}
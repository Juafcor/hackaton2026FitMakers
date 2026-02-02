package com.example.hackathonfitmakers.repository

import com.google.ai.client.generativeai.GenerativeModel

class MessageRepository {
    private val generativeModel: GenerativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = "AIzaSyC99U8ZjpZXzXFpecPqaQHRtWAj-1PcHD0"
    )

    suspend fun generateResponse(prompt: String): String {
        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "No tengo respuesta para eso."
        } catch (e: Exception) {
            throw e
        }
    }
}

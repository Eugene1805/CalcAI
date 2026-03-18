package com.eugene.calculatorappai.ui.chat

import com.eugene.calculatorappai.BuildConfig
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

object ChatRepository {
    // Cliente HTTP con timeouts
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json { encodeDefaults = true ; ignoreUnknownKeys = true })
        }
        engine {
            requestTimeout = 30_000
        }
    }

    // Instancia de Json que INCLUYE valores por defecto
    private val json = Json { encodeDefaults = true }

    suspend fun getAIResponse(userMessage: String): String? {
        // Crear request con modelo EXPLÍCITO
        val requestBody = ChatCompletionRequest(
            model = "llama-3.1-8b-instant",
            messages = listOf(Message("user", userMessage))
        )

        return try {
            println("🚀 Enviando petición a Groq")
            println("🔑 API Key: ${BuildConfig.GROQ_API_KEY.take(5)}...")

            // Serializar usando la instancia con encodeDefaults = true
            val jsonBody = json.encodeToString(requestBody)
            println("📤 Request JSON: $jsonBody")

            val httpResponse: HttpResponse = client.post("https://api.groq.com/openai/v1/chat/completions") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${BuildConfig.GROQ_API_KEY}")
                setBody(jsonBody)
            }

            println("📡 Código de respuesta: ${httpResponse.status.value}")
            val responseBody = httpResponse.bodyAsText()
            println("📦 Cuerpo de respuesta: $responseBody")

            if (httpResponse.status.isSuccess()) {
                val completion = Json { ignoreUnknownKeys = true }.decodeFromString<ChatCompletionResponse>(responseBody)
                completion.choices.firstOrNull()?.message?.content
            } else {
                println("❌ Error HTTP: ${httpResponse.status}")
                null
            }
        } catch (e: Exception) {
            println("💥 Excepción: ${e.message}")
            e.printStackTrace()
            null
        }
    }
}
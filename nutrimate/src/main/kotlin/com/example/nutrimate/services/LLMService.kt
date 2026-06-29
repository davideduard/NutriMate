package com.example.nutrimate.services

import com.example.nutrimate.exception.Errors
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.time.Duration
import java.util.Base64

@Service
class LLMService(
    @Value("\${llm.base-url}") private val baseUrl: String,
    @Value("\${llm.model}") private val model: String,
    @Value("\${llm.api-key:}") private val apiKey: String
) {

    private val requestFactory = SimpleClientHttpRequestFactory().apply {
        setConnectTimeout(Duration.ofSeconds(15))
        setReadTimeout(Duration.ofMinutes(3))
    }

    private val logger = LoggerFactory.getLogger(LLMService::class.java)

    private val client = RestClient.builder()
        .baseUrl(baseUrl)
        .requestFactory(requestFactory)
        .build()

    fun chat(prompt: String): String = send(
        mapOf(
            "model" to model,
            "messages" to listOf(mapOf("role" to "user", "content" to prompt))
        )
    )

    class FileAttachment(val bytes: ByteArray, val filename: String, val mimeType: String)

    /**
     * Sends one or more attachments straight to a vision-capable model so it reads the content
     * from its actual layout instead of a flattened text stream — requires a model with native
     * file/vision support (e.g. google/gemini-2.5-flash). Multiple attachments are read together
     * in a single call (e.g. several photos of one menu).
     *
     * Routes each by MIME type: images go in an `image_url` block; everything else goes in a
     * `file` block using OpenRouter's "native" PDF engine. Only PDFs and images are supported by
     * the provider — Word/other docs must be converted to PDF first.
     */
    fun chatWithFiles(prompt: String, files: List<FileAttachment>): String {
        val attachments = files.map { f ->
            val dataUrl = "data:${f.mimeType};base64," + Base64.getEncoder().encodeToString(f.bytes)
            if (f.mimeType.startsWith("image/"))
                mapOf("type" to "image_url", "image_url" to mapOf("url" to dataUrl))
            else
                mapOf("type" to "file", "file" to mapOf("filename" to f.filename, "file_data" to dataUrl))
        }

        val request = buildMap<String, Any> {
            put("model", model)
            put(
                "messages",
                listOf(
                    mapOf(
                        "role" to "user",
                        "content" to listOf(mapOf("type" to "text", "text" to prompt)) + attachments
                    )
                )
            )
            // The file-parser plugin only applies to docs; images go straight to the vision model.
            if (files.any { !it.mimeType.startsWith("image/") }) {
                put("plugins", listOf(mapOf("id" to "file-parser", "pdf" to mapOf("engine" to "native"))))
            }
        }
        return send(request)
    }

    private fun send(request: Map<String, Any>): String {
        logger.info("Sending LLM request [model=$model]")
        try {
            val response = client.post()
                .uri("/chat/completions")
                .header("Content-Type", "application/json")
                .apply { if (apiKey.isNotBlank()) header("Authorization", "Bearer $apiKey") }
                .body(request)
                .retrieve()
                .body(Map::class.java)

            @Suppress("UNCHECKED_CAST")
            val choices = response?.get("choices") as? List<Map<String, Any>>
            val message = choices?.firstOrNull()?.get("message") as? Map<String, Any>
            val content = message?.get("content") as? String ?: ""
            logger.info("LLM response received [${content.length} chars]")
            return content
        } catch (e: Exception) {
            logger.error("LLM request failed [model=$model]: ${e.message}", e)
            throw Errors.LLM_FAILED
        }
    }
}

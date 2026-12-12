package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GroqChatRequest(
    val model: String = "openai/gpt-oss-20b",
    val messages: List<GroqMessageDto>,
    val temperature: Double = 0.4,
    @Json(name = "max_tokens") val maxTokens: Int = 900
)

@JsonClass(generateAdapter = true)
data class GroqMessageDto(
    val role: String,
    val content: String
)

@JsonClass(generateAdapter = true)
data class GroqChatResponse(
    val id: String? = null,
    val choices: List<GroqChoiceDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GroqChoiceDto(
    val index: Int = 0,
    val message: GroqMessageDto? = null
)

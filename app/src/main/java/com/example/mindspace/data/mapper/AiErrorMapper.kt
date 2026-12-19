package com.example.mindspace.data.mapper

import com.example.mindspace.domain.AiError

fun AiError.toMessage(): String {
    return when (this) {
        AiError.Network ->
            "Check your internet connection"

        AiError.RateLimit ->
            "Request limit exceeded"

        AiError.Timeout ->
            "Request timed out"

        AiError.ContentBlocked ->
            "Content was blocked"

        AiError.Configuration ->
            "AI service configuration error"

        AiError.EmptyResponse ->
            "The model returned an empty response"

        is AiError.Unknown ->
            "Something went wrong"
    }
}
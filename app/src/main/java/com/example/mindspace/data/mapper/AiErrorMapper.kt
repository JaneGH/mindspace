package com.example.mindspace.data.mapper

import com.example.mindspace.domain.AiError

fun AiError.toMessage(): String {
    return when (this) {
        AiError.EmptyResponse -> "AI returned an empty response."
        AiError.Network -> "Network error. Check your internet connection."
        AiError.RateLimit -> "Too many requests. Please try again later."
        is AiError.Unknown -> "Something went wrong. Please try again."
    }
}
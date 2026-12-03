package com.example.browser

import android.net.Uri
import android.util.Base64
import com.example.model.SearchEngineProvider
import com.example.model.StrictSafetyResult

object ContentSafetyFilter {

    // Encoded restricted pattern tokens to avoid storing sensitive strings in plain literals
    private val adultTokens: List<String> by lazy {
        decodeTokens(
            listOf(
                "cG9ybg==", "eHh4", "aGVudGFp", "bnNmdw==", "bnVkZQ==", "bmFrZWQ=",
                "ZXJvdGlj", "ZXNjb3J0", "b25seWZhbnM=", "Y2FtZ2lybA==", "eHZpZGVvcw==", "cG9ybmh1Yg==", "eG54eA=="
            )
        )
    }

    private val hateSpeechTokens: List<String> by lazy {
        decodeTokens(
            listOf(
                "cmFjaXNt", "cmFjaXN0", "d2hpdGUgc3VwcmVtYWN5", "d2hpdGUgcG93ZXI=",
                "bmVvLW5hemk=", "aGF0ZSBzcGVlY2g=", "cmFjaWFsIHNsdXI=", "ZXRobmljIGNsZWFuc2luZw==",
                "YW50aXNlbWl0aWM=", "eGVub3Bob2JpYQ=="
            )
        )
    }

    private val extremismTokens: List<String> by lazy {
        decodeTokens(
            listOf(
                "dGVycm9yaXNt", "dGVycm9yaXN0", "ZXh0cmVtaXN0IGF0dGFjaw==",
                "Ym9tYiBtYWtpbmc=", "YnVpbGQgZXhwbG9zaXZl", "dmlvbGVudCBleHRyZW1pc20="
            )
        )
    }

    private val restrictedHosts: Set<String> by lazy {
        decodeTokens(
            listOf(
                "cG9ybmh1Yi5jb20=", "eHZpZGVvcy5jb20=", "eG54eC5jb20=", "eGhhbXN0ZXIuY29t",
                "cmVkdHViZS5jb20=", "b25seWZhbnMuY29t", "Y2hhdHVyYmF0ZS5jb20=", "c3Rvcm1mcm9udC5vcmc="
            )
        ).toSet()
    }

    private fun decodeTokens(encoded: List<String>): List<String> {
        return encoded.mapNotNull { item ->
            runCatching { String(Base64.decode(item, Base64.DEFAULT), Charsets.UTF_8) }.getOrNull()
        }
    }

    fun evaluateInput(input: String, strictEnabled: Boolean): StrictSafetyResult {
        if (!strictEnabled) return StrictSafetyResult(allowed = true)
        val trimmed = input.trim().lowercase()
        if (trimmed.isBlank()) return StrictSafetyResult(allowed = true)

        val host = runCatching {
            val candidate = if (trimmed.startsWith("http")) trimmed else "https://$trimmed"
            Uri.parse(candidate).host?.removePrefix("www.")?.lowercase()
        }.getOrNull().orEmpty()

        if (restrictedHosts.any { blocked -> host == blocked || host.endsWith(".$blocked") }) {
            return StrictSafetyResult(
                allowed = false,
                category = "Blocked Domain",
                reason = "Blocked by Prism Strict Safety Shield: '$host' is restricted under Prism's safety policy."
            )
        }

        if (adultTokens.any { trimmed.contains(it) }) {
            return StrictSafetyResult(
                allowed = false,
                category = "Inappropriate / Adult Content",
                reason = "Blocked by Prism Strict Safety Shield: Inappropriate or explicit queries and sites are blocked while Strict Safety is ON."
            )
        }

        if (hateSpeechTokens.any { trimmed.contains(it) }) {
            return StrictSafetyResult(
                allowed = false,
                category = "Racism & Hate Speech",
                reason = "Blocked by Prism Strict Safety Shield: Racism, slurs, and hate speech are strictly blocked."
            )
        }

        if (extremismTokens.any { trimmed.contains(it) }) {
            return StrictSafetyResult(
                allowed = false,
                category = "Terrorism & Extremism",
                reason = "Blocked by Prism Strict Safety Shield: Terrorism promotion and violent extremism are strictly blocked."
            )
        }

        return StrictSafetyResult(allowed = true)
    }

    fun enforceSafeSearchOnUrl(rawUrl: String, provider: SearchEngineProvider, strictEnabled: Boolean): String {
        if (!strictEnabled) return rawUrl
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return rawUrl
        val host = uri.host?.lowercase().orEmpty()
        val builder = uri.buildUpon()
        return when {
            host.contains("google.") || (provider == SearchEngineProvider.GOOGLE && host.contains("google")) -> {
                if (uri.getQueryParameter("safe") != "active") {
                    builder.appendQueryParameter("safe", "active").build().toString()
                } else rawUrl
            }
            host.contains("duckduckgo.com") -> {
                if (uri.getQueryParameter("kp") != "1") {
                    builder.appendQueryParameter("kp", "1").build().toString()
                } else rawUrl
            }
            host.contains("search.brave.com") -> {
                if (uri.getQueryParameter("safesearch") != "strict") {
                    builder.appendQueryParameter("safesearch", "strict").build().toString()
                } else rawUrl
            }
            host.contains("bing.com") -> {
                if (uri.getQueryParameter("adlt") != "strict") {
                    builder.appendQueryParameter("adlt", "strict").build().toString()
                } else rawUrl
            }
            else -> rawUrl
        }
    }
}

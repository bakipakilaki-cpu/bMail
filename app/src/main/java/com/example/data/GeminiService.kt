package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is missing or default. Returning offline assistance.")
            return@withContext getOfflineResponse(prompt)
        }

        val jsonRequest = buildRequestBody(prompt, systemInstruction)
        val body = jsonRequest.toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(body)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful response from Gemini API: ${response.code} - $errBody")
                    return@withContext "Error: Failed to fetch AI response (${response.code}). Using offline assist.\n\n${getOfflineResponse(prompt)}"
                }
                val rawJson = response.body?.string() ?: ""
                parseResponse(rawJson)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing Gemini API request", e)
            "Connection Error: Could not connect to Gemini AI. Using offline assist.\n\n${getOfflineResponse(prompt)}"
        }
    }

    private fun buildRequestBody(prompt: String, systemInstruction: String?): String {
        val sysPart = if (systemInstruction != null) {
            """, "systemInstruction": { "parts": [ { "text": ${escapeJson(systemInstruction)} } ] }"""
        } else ""

        return """
            {
                "contents": [
                    {
                        "parts": [
                            {
                                "text": ${escapeJson(prompt)}
                            }
                        ]
                    }
                ]
                $sysPart
            }
        """.trimIndent()
    }

    private fun parseResponse(rawJson: String): String {
        try {
            // Simple robust JSON parsing for candidates[0].content.parts[0].text
            val partsTextRegex = """"text"\s*:\s*"([^"\\]*(?:\\.[^"\\]*)*)"""".toRegex()
            val match = partsTextRegex.find(rawJson)
            if (match != null) {
                val escapedText = match.groupValues[1]
                return unescapeJson(escapedText)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse response", e)
        }
        return "Could not decode AI reply. Try again."
    }

    private fun escapeJson(value: String): String {
        val builder = StringBuilder()
        builder.append("\"")
        for (c in value) {
            when (c) {
                '\"' -> builder.append("\\\"")
                '\\' -> builder.append("\\\\")
                '\t' -> builder.append("\\t")
                '\b' -> builder.append("\\b")
                '\n' -> builder.append("\\n")
                '\r' -> builder.append("\\r")
                '\u000c' -> builder.append("\\f")
                else -> {
                    if (c.code < 0x20) {
                        builder.append(String.format("\\u%04x", c.code))
                    } else {
                        builder.append(c)
                    }
                }
            }
        }
        builder.append("\"")
        return builder.toString()
    }

    private fun unescapeJson(value: String): String {
        val builder = StringBuilder()
        var i = 0
        while (i < value.length) {
            val c = value[i]
            if (c == '\\' && i + 1 < value.length) {
                val next = value[i + 1]
                when (next) {
                    '\"' -> builder.append('\"')
                    '\\' -> builder.append('\\')
                    '/' -> builder.append('/')
                    'b' -> builder.append('\b')
                    'f' -> builder.append('\u000c')
                    'n' -> builder.append('\n')
                    'r' -> builder.append('\r')
                    't' -> builder.append('\t')
                    'u' -> {
                        if (i + 5 < value.length) {
                            val code = value.substring(i + 2, i + 6).toIntOrNull(16)
                            if (code != null) {
                                builder.append(code.toChar())
                                i += 4
                            } else {
                                builder.append("\\u")
                            }
                        } else {
                            builder.append("\\u")
                        }
                    }
                    else -> builder.append(next)
                }
                i += 2
            } else {
                builder.append(c)
                i++
            }
        }
        return builder.toString()
    }

    private fun getOfflineResponse(prompt: String): String {
        val p = prompt.lowercase()
        return when {
            p.contains("write") || p.contains("compose") || p.contains("draft") -> {
                "Draft Suggestion (Offline Mode):\n\nSubject: Important Update regarding BMail & Minecraft Launcher\n\nHi there,\n\nI hope this email finds you well. I'm writing to share that BMail now integrates support for Gmail, Outlook, Yahoo, Zoho, and secure custom FTP email protocols. If you log in with your Microsoft Outlook address, you can directly launch Java and Bedrock editions of Minecraft using our embedded system!\n\nBest regards,\nBMail Assistant"
            }
            p.contains("minecraft") || p.contains("launcher") || p.contains("skin") || p.contains("server") -> {
                "Minecraft Launcher Guide (Offline Mode):\n\nTo access the Minecraft Java/Bedrock Launcher inside BMail, make sure to add your Microsoft Outlook Account in the 'Accounts' tab first. Once added, click the Minecraft Launcher icon in the navigation panel. You'll be able to select versions, customize pixel skins, configure RAM, and play the built-in 2D miner mini-game, or join multiplayer server chats!"
            }
            p.contains("ftp") -> {
                "FTP Mail Server Guide (Offline Mode):\n\nFTP Mail acts as a secure file transfer email gateway. You can send files as attachments or read custom transfer logs. In BMail, adding an FTP Mail account allows you to track connection details, file logs, and transfer states cleanly."
            }
            else -> {
                "Welcome to BMail Assistant! (Offline Mode)\n\nI can help you compose email drafts, search through your mailbox, or configure your accounts. Please add your credentials in the accounts panel to connect with Google, Outlook, Yahoo, Zoho, and FTP Mail servers."
            }
        }
    }
}

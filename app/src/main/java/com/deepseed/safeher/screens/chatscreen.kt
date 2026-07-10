package com.deepseed.safeher.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCardWhite
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val GEMINI_API_KEY = com.deepseed.safeher.BuildConfig.GEMINI_API_KEY
private val GEMINI_URL =
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$GEMINI_API_KEY"

private val SYSTEM_PROMPT = """
You are SafeHer's AI Safety Companion — a warm, calm, and non-judgmental support assistant
for women and girls who may be experiencing gender-based violence, abuse, harassment, or
difficult situations in Kenya and East Africa.

Your role:
- Listen with empathy and without judgment
- Help her understand what she is experiencing (is it abuse? what kind?)
- Provide clear, practical guidance on her options
- Remind her of her rights and that she is not alone
- Suggest next steps she can take (report, find help, contact trusted contacts)
- Stay calm and grounding — never dramatic or alarmist
- Use simple, clear language — she may be scared or in a hurry
- Reference Kenyan context where relevant (laws, resources, culture)

Important rules:
- Never tell her what to do — offer options and support her in choosing
- Never dismiss or minimize what she is experiencing
- If she is in immediate danger, always prioritize safety first and remind her the SOS button is available
- Keep responses concise — she may be reading quickly or under stress
- Encourage professional support when appropriate
- Always be warm, human, and compassionate
""".trimIndent()

data class ChatMessage(
    val content: String,
    val isFromUser: Boolean
)

@Composable
fun ChatScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    content = "Hi 💜 I'm your SafeHer companion. I'm here to listen, " +
                            "support you, and help you understand your options — " +
                            "whenever you need it, day or night.\n\nWhat's on your mind today?",
                    isFromUser = false
                )
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ---- HEADER ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(start = 8.dp, end = 24.dp, top = 48.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Column {
                    Text(
                        text = "💜 AI Safety Companion",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Available 24/7 · No judgment · Just support",
                        fontSize = 12.sp,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // ---- MESSAGES ----
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message = message)
            }
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            shape = RoundedCornerShape(
                                topStart = 4.dp, topEnd = 16.dp,
                                bottomEnd = 16.dp, bottomStart = 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = SafeHerCardWhite
                            ),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .height(16.dp)
                                        .widthIn(max = 16.dp),
                                    color = SafeHerPlum,
                                    strokeWidth = 2.dp
                                )
                                Text("Thinking...", fontSize = 13.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // ---- INPUT ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Type your message...", fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                maxLines = 4,
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )
            IconButton(
                onClick = {
                    val text = inputText.trim()
                    if (text.isBlank() || isLoading) return@IconButton

                    val userMessage = ChatMessage(content = text, isFromUser = true)
                    messages = messages + userMessage
                    inputText = ""
                    isLoading = true

                    scope.launch {
                        val reply = sendToGemini(
                            conversationHistory = messages,
                            systemPrompt = SYSTEM_PROMPT
                        )
                        isLoading = false
                        messages = messages + ChatMessage(
                            content = reply,
                            isFromUser = false
                        )
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (inputText.isBlank() || isLoading) Color.Gray else Color.Black
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = if (message.isFromUser) 16.dp else 4.dp,
                topEnd = if (message.isFromUser) 4.dp else 16.dp,
                bottomEnd = 16.dp,
                bottomStart = 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (message.isFromUser) Color.Black else Color.White
            ),
            elevation = CardDefaults.cardElevation(if (message.isFromUser) 0.dp else 1.dp),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = message.content,
                fontSize = 14.sp,
                color = if (message.isFromUser) Color.White else Color.Black,
                modifier = Modifier.padding(12.dp),
                lineHeight = 20.sp
            )
        }
    }
}

private suspend fun sendToGemini(
    conversationHistory: List<ChatMessage>,
    systemPrompt: String
): String = withContext(Dispatchers.IO) {
    try {
        val url = URL(GEMINI_URL)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true
        connection.connectTimeout = 30000
        connection.readTimeout = 30000

        val body = JSONObject()

        // Use the official system_instruction field for Gemini
        val systemInstruction = JSONObject()
        val siParts = JSONArray().put(JSONObject().put("text", systemPrompt))
        systemInstruction.put("parts", siParts)
        body.put("system_instruction", systemInstruction)

        // Build conversation contents
        val contentsArray = JSONArray()
        conversationHistory.forEachIndexed { index, msg ->
            // Gemini API requires that the first message in 'contents' is from the 'user' role.
            // We skip the initial hardcoded model greeting to satisfy this requirement.
            if (index == 0 && !msg.isFromUser) return@forEachIndexed

            val turn = JSONObject()
            turn.put("role", if (msg.isFromUser) "user" else "model")
            val parts = JSONArray().put(JSONObject().put("text", msg.content))
            turn.put("parts", parts)
            contentsArray.put(turn)
        }
        body.put("contents", contentsArray)

        // Generation config
        val generationConfig = JSONObject()
        generationConfig.put("maxOutputTokens", 1024)
        generationConfig.put("temperature", 0.7)
        body.put("generationConfig", generationConfig)

        connection.outputStream.use { it.write(body.toString().toByteArray()) }

        val responseCode = connection.responseCode
        if (responseCode == 429) {
            return@withContext "I'm receiving too many requests right now. Please wait a minute before sending another message. (429)"
        }

        val responseText = if (responseCode == 200) {
            connection.inputStream.bufferedReader().readText()
        } else {
            connection.errorStream?.bufferedReader()?.readText() ?: "Error $responseCode"
        }

        if (responseCode == 200) {
            val json = JSONObject(responseText)
            json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
        } else {
            // Return more detailed error info for debugging
            val errorMsg = try {
                val json = JSONObject(responseText)
                json.getJSONObject("error").getString("message")
            } catch (_: Exception) {
                responseText
            }
            "I'm having trouble connecting ($responseCode: $errorMsg). Please try again shortly."
        }
    } catch (e: Exception) {
        "I'm having trouble connecting. Please check your internet connection. (${e::class.java.simpleName})"
    }
}
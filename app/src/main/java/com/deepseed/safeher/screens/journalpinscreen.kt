package com.deepseed.safeher.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.incident.UserRepository
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerPlum
import kotlinx.coroutines.launch

@Composable
fun JournalPinScreen(
    onPinVerified: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var savedPin by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var isSettingPin by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val pin = UserRepository.getJournalPin()
        savedPin = pin
        isSettingPin = (pin == null)
        isLoading = false
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        // Back Button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = SafeHerPlum
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = SafeHerPlum, strokeWidth = 3.dp)
            } else {
                // Icon Header
                Surface(
                    modifier = Modifier.size(80.dp),
                    color = SafeHerPlum.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSettingPin) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = SafeHerPlum,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = if (isSettingPin) {
                        if (pinInput.length < 4) "Secure Your Journal" else "Confirm PIN"
                    } else {
                        "Private Access"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SafeHerPlum,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = if (isSettingPin) "Create a 4-digit PIN to keep your thoughts private and secure." 
                           else "Please enter your PIN to view your journal entries.",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))
                
                if (isSettingPin && pinInput.length == 4) {
                    // Confirming new PIN
                    PinEntryField(
                        value = confirmPinInput,
                        onValueChange = { 
                            if (it.length <= 4) confirmPinInput = it 
                            if (it.length == 4) {
                                if (it == pinInput) {
                                    scope.launch {
                                        UserRepository.saveJournalPin(it)
                                        onPinVerified()
                                    }
                                } else {
                                    error = "PINs do not match"
                                    confirmPinInput = ""
                                }
                            }
                        },
                        isError = error.isNotEmpty()
                    )
                } else {
                    // Entering PIN (to set or to unlock)
                    PinEntryField(
                        value = pinInput,
                        onValueChange = { 
                            if (it.length <= 4) pinInput = it 
                            if (it.length == 4) {
                                if (isSettingPin) {
                                    error = ""
                                } else {
                                    if (it == savedPin) {
                                        onPinVerified()
                                    } else {
                                        error = "Incorrect PIN. Please try again."
                                        pinInput = ""
                                    }
                                }
                            }
                        },
                        isError = error.isNotEmpty()
                    )
                }
                
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 16.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (isSettingPin && pinInput.length == 4) {
                    TextButton(
                        onClick = {
                            pinInput = ""
                            confirmPinInput = ""
                            error = ""
                        },
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        Text("Start Over", color = SafeHerPlum, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PinEntryField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .width(220.dp)
            .height(64.dp),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineMedium.copy(
            textAlign = TextAlign.Center,
            letterSpacing = 8.sp,
            color = SafeHerPlum
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SafeHerPlum,
            unfocusedBorderColor = Color(0xFFF0F0F0),
            focusedContainerColor = Color(0xFFF9F9F9),
            unfocusedContainerColor = Color(0xFFF9F9F9),
            errorContainerColor = Color(0xFFFFFBFA)
        ),
        isError = isError
    )
}

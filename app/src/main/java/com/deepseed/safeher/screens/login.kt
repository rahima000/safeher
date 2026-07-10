package com.deepseed.safeher.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onAdminLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            isLoading = true
            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    isLoading = false
                    if (doc.getBoolean("isAdmin") == true) {
                        onAdminLoginSuccess()
                    } else {
                        onLoginSuccess()
                    }
                }
                .addOnFailureListener {
                    isLoading = false
                    onLoginSuccess()
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🌸",
            fontSize = 48.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "SafeHer",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "You are not alone.",
            fontSize = 14.sp,
            color = Color.Black.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        )

        TextButton(
            onClick = {
                if (email.isBlank()) {
                    errorMessage = "Please enter your email to reset password"
                } else {
                    isLoading = true
                    auth.sendPasswordResetEmail(email)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                errorMessage = "Password reset email sent to $email"
                            } else {
                                errorMessage = task.exception?.localizedMessage
                            }
                        }
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Forgot Password?", fontSize = 12.sp, color = SafeHerPlum)
        }

        errorMessage?.let {
            Text(
                text = it,
                color = Color(0xFFD32F2F),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = SafeHerPlum),
            onClick = {
                errorMessage = null
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "Please enter both email and password"
                    return@Button
                }
                isLoading = true
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val uid = auth.currentUser?.uid ?: ""
                            // Check if admin
                            db.collection("users").document(uid).get()
                                .addOnSuccessListener { doc ->
                                    isLoading = false
                                    val isAdmin = doc.getBoolean("isAdmin") ?: false
                                    if (isAdmin) {
                                        onAdminLoginSuccess()
                                    } else {
                                        onLoginSuccess()
                                    }
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    onLoginSuccess()
                                }
                        } else {
                            isLoading = false
                            errorMessage = task.exception?.localizedMessage
                                ?: "Login failed. Please try again."
                        }
                    }
            }
        ) {
            Text(
                text = if (isLoading) "Signing in..." else "Log In",
                color = Color.White
            )
        }

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Don't have an account? Register", color = Color.Black)
        }
    }
}

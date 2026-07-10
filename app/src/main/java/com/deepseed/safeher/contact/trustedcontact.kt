package com.deepseed.safeher.contact

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

data class TrustedContact(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
)

object TrustedContactsRepository {

    private val firestore get() = FirebaseFirestore.getInstance()

    private fun contactsCollection() = run {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("User must be logged in")
        firestore.collection("users").document(uid).collection("trustedContacts")
    }

    suspend fun addContact(name: String, phoneNumber: String) {
        val newDoc = contactsCollection().document()
        val contact = TrustedContact(id = newDoc.id, name = name, phoneNumber = phoneNumber)
        newDoc.set(contact).await()
    }

    fun getContactsFlow(): Flow<List<TrustedContact>> = callbackFlow {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            close(IllegalStateException("User must be logged in"))
            return@callbackFlow
        }

        val subscription = firestore.collection("users").document(uid).collection("trustedContacts")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(TrustedContact::class.java) }
                    trySend(list)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getContactsOnce(): List<TrustedContact> {
        return try {
            val snapshot = withTimeoutOrNull(3000) {
                contactsCollection().get().await()
            } ?: contactsCollection().get(Source.CACHE).await()
            
            snapshot.documents.mapNotNull { it.toObject(TrustedContact::class.java) }
        } catch (_: Exception) {
            try {
                val snapshot = contactsCollection().get(Source.CACHE).await()
                snapshot.documents.mapNotNull { it.toObject(TrustedContact::class.java) }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    suspend fun deleteContact(contactId: String) {
        contactsCollection().document(contactId).delete().await()
    }
}

@Composable
fun TrustedContactsScreen(
    onBack: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    val contacts by TrustedContactsRepository.getContactsFlow().collectAsState(initial = emptyList())
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(value = false) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(3000)
            successMessage = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SafeHerPlum
                )
            }
            Column(modifier = Modifier.padding(start = 8.dp)) {
                Text(
                    text = "Trusted Contacts",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Who to alert in an emergency.",
                    fontSize = 14.sp,
                    color = Color.Black.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ADD NEW CONTACT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Contact Name") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = SafeHerPlum, modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafeHerPlum,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    placeholder = { Text("Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, null, tint = SafeHerPlum, modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafeHerPlum,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )

                if (errorMessage != null || successMessage != null) {
                    Text(
                        text = errorMessage ?: successMessage ?: "",
                        color = if (errorMessage != null) Color.Red else Color(0xFF4CAF50),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                    )
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerPlum),
                    onClick = {
                        errorMessage = null
                        successMessage = null
                        if (name.isBlank() || phoneNumber.isBlank()) {
                            errorMessage = "Please enter both name and phone number"
                            return@Button
                        }
                        if (contacts.size >= 5) {
                            errorMessage = "You can add up to 5 trusted contacts"
                            return@Button
                        }
                        isLoading = true
                        scope.launch {
                            try {
                                val n = name
                                val p = phoneNumber
                                name = ""
                                phoneNumber = ""
                                successMessage = "Contact added successfully."
                                TrustedContactsRepository.addContact(n, p)
                            } catch (e: Exception) {
                                successMessage = null
                                errorMessage = e.localizedMessage ?: "Failed to add contact"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                ) {
                    Text(
                        text = if (isLoading) "Saving..." else "Add Contact",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Your Trusted Circle (${contacts.size}/5)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp, start = 4.dp),
        )

        if (contacts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No contacts added yet. Add someone you trust to receive your SOS alerts.",
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(contacts) { contact ->
                    TrustedContactCard(
                        contact = contact,
                        onDelete = {
                            successMessage = null
                            errorMessage = null
                            scope.launch {
                                try {
                                    TrustedContactsRepository.deleteContact(contact.id)
                                    successMessage = "Contact deleted successfully."
                                } catch (e: Exception) {
                                    errorMessage = "Failed to delete: ${e.localizedMessage}"
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrustedContactCard(
    contact: TrustedContact,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SafeHerPlum.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contact.name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = SafeHerPlum,
                        fontSize = 18.sp
                    )
                }
                
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = contact.name,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = contact.phoneNumber,
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

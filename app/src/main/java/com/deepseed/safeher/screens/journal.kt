package com.deepseed.safeher.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.incident.Incident
import com.deepseed.safeher.incident.IncidentRepository
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerEmergencyRed
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun JournalScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var noteTitle by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    val incidents by IncidentRepository.getIncidentsFlow().collectAsState(initial = emptyList())
    var isSaving by remember { mutableStateOf(false) }
    var isWriting by remember { mutableStateOf(false) }
    var editingIncidentId by remember { mutableStateOf<String?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = SafeHerBlush,
        floatingActionButton = {
            if (!isWriting) {
                FloatingActionButton(
                    onClick = { 
                        isWriting = true
                        editingIncidentId = null
                        noteTitle = ""
                        noteText = ""
                    },
                    containerColor = SafeHerPlum,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Entry")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SafeHerPlum,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = "My Journal",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SafeHerPlum
                    )
                    Text(
                        text = "Your private sanctuary",
                        fontSize = 14.sp,
                        color = SafeHerPlum.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Inspirational Quote / Tip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                color = SafeHerPlum.copy(alpha = 0.08f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SafeHerPlum.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(SafeHerPlum, SafeHerRose)),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✨", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Your voice matters. This is your safe space to express yourself freely.",
                        fontSize = 13.sp,
                        color = SafeHerPlum,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp
                    )
                }
            }

            if (isWriting) {
                // New/Edit Entry Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SafeHerRose.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (editingIncidentId != null) Icons.Default.Edit else Icons.Default.Notes,
                                    contentDescription = null,
                                    tint = SafeHerPlum,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (editingIncidentId != null) "Edit Reflection" else "New Reflection",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = SafeHerPlum
                                )
                            }
                            IconButton(onClick = { isWriting = false; editingIncidentId = null; noteTitle = ""; noteText = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                            }
                        }

                        OutlinedTextField(
                            value = noteTitle,
                            onValueChange = { noteTitle = it },
                            placeholder = { Text("Heading (e.g. A New Day)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafeHerPlum,
                                unfocusedBorderColor = SafeHerRose.copy(alpha = 0.2f),
                                focusedContainerColor = SafeHerBlush.copy(alpha = 0.3f),
                                unfocusedContainerColor = SafeHerBlush.copy(alpha = 0.1f)
                            )
                        )

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("What's on your mind?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafeHerPlum,
                                unfocusedBorderColor = SafeHerRose.copy(alpha = 0.2f),
                                focusedContainerColor = SafeHerBlush.copy(alpha = 0.3f),
                                unfocusedContainerColor = SafeHerBlush.copy(alpha = 0.1f)
                            )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { isWriting = false; noteText = ""; noteTitle = ""; editingIncidentId = null }) {
                                Text("Cancel", color = Color.Gray)
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Button(
                                onClick = {
                                    if (noteText.isBlank()) return@Button
                                    isSaving = true
                                    scope.launch {
                                        try {
                                            val finalTitle = if(noteTitle.isBlank()) "Reflection" else noteTitle
                                            if (editingIncidentId != null) {
                                                IncidentRepository.updateJournalEntry(editingIncidentId!!, finalTitle, noteText)
                                                snackbarHostState.showSnackbar("Entry updated securely")
                                            } else {
                                                IncidentRepository.addJournalEntry(finalTitle, noteText)
                                                snackbarHostState.showSnackbar("Entry saved securely")
                                            }
                                            noteText = ""
                                            noteTitle = ""
                                            isWriting = false
                                            editingIncidentId = null
                                        } catch (e: Exception) {
                                            snackbarHostState.showSnackbar("Error saving entry")
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                },
                                enabled = !isSaving && noteText.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SafeHerPlum,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(if (isSaving) "Saving..." else "Save Entry", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // History Label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = SafeHerPlum, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Past Entries",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    color = SafeHerRose.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "${incidents.size} items", 
                        fontSize = 11.sp, 
                        color = SafeHerPlum,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (incidents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = SafeHerRose.copy(alpha = 0.1f),
                            modifier = Modifier.size(100.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Notes, contentDescription = null, tint = SafeHerRose, modifier = Modifier.size(48.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No entries yet",
                            fontWeight = FontWeight.Bold,
                            color = SafeHerPlum,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Tap the + button to start writing your journey.",
                            color = SafeHerPlum.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 40.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)
                ) {
                    items(incidents) { incident ->
                        JournalEntryCard(
                            incident = incident,
                            onEdit = {
                                editingIncidentId = incident.id
                                noteTitle = incident.title
                                noteText = incident.note
                                isWriting = true
                            },
                            onDelete = {
                                scope.launch {
                                    IncidentRepository.deleteIncident(incident.id)
                                    snackbarHostState.showSnackbar("Entry deleted")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalEntryCard(
    incident: Incident,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("EEEE, MMM d • h:mm a", Locale.getDefault()) }
    val dateText = dateFormat.format(incident.timestamp.toDate())
    val isSos = incident.source == "sos"
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (!isSos) isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (isSos) SafeHerEmergencyRed.copy(alpha = 0.2f) else SafeHerRose.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type Badge
                Surface(
                    color = if (isSos) SafeHerEmergencyRed.copy(alpha = 0.1f) else SafeHerPlum.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSos) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = SafeHerEmergencyRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isSos) "EMERGENCY SOS" else "REFLECTION",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSos) SafeHerEmergencyRed else SafeHerPlum,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Row {
                    if (!isSos) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = SafeHerPlum.copy(alpha = 0.3f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = SafeHerPlum.copy(alpha = 0.2f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display Title as Heading
            Text(
                text = if (isSos) "SOS Emergency Alert" else (if (incident.title.isBlank()) "Untitled Reflection" else incident.title),
                fontSize = 17.sp,
                color = if (isSos) SafeHerEmergencyRed else SafeHerPlum,
                fontWeight = FontWeight.Bold,
                lineHeight = 24.sp
            )

            AnimatedVisibility(
                visible = isExpanded || isSos,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!isSos && incident.note.isNotBlank()) {
                        Text(
                            text = incident.note,
                            fontSize = 15.sp,
                            color = SafeHerCharcoal,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    if (isSos) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SafeHerEmergencyRed.copy(alpha = 0.03f), RoundedCornerShape(12.dp))
                                .border(1.dp, SafeHerEmergencyRed.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = if (incident.smsSent) "✓ SMS alerts sent to contacts"
                                else "⚠️ SMS alerts delivery failed",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (incident.smsSent) Color(0xFF2E7D32) else SafeHerEmergencyRed,
                            )
                            if (incident.latitude != null && incident.longitude != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Recorded at ${String.format("%.4f", incident.latitude)}, ${String.format("%.4f", incident.longitude)}",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            if (!isExpanded && !isSos) {
                Text(
                    text = "Tap to read more...",
                    fontSize = 12.sp,
                    color = SafeHerPlum.copy(alpha = 0.4f),
                    modifier = Modifier.padding(top = 8.dp),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            HorizontalDivider(thickness = 0.8.dp, color = SafeHerBlush)
            
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = SafeHerPlum.copy(alpha = 0.3f),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dateText,
                    fontSize = 11.sp,
                    color = SafeHerPlum.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

package com.deepseed.safeher.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.deepseed.safeher.incident.EvidenceRepository
import com.deepseed.safeher.incident.IncidentType
import com.deepseed.safeher.incident.ReportRepository
import com.deepseed.safeher.incident.getFileName
import com.deepseed.safeher.incident.uploadWithProgress
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCardWhite
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import kotlinx.coroutines.launch

@Composable
fun ReportScreen(
    onSubmitted: () -> Unit,
    onBack: () -> Unit,
    onNavigateToFindHelp: () -> Unit = {},
    onNavigateToTrustedContacts: () -> Unit = {},
    onNavigateToEducation: () -> Unit = {},
    onNavigateToVault: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var description by remember { mutableStateOf("") }
    var locationDescription by remember { mutableStateOf("") }
    var isAnonymous by remember { mutableStateOf(false) }
    var isSubmitted by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf(IncidentType.OTHER) }

    // Photo Upload State
    var photoUrl by remember { mutableStateOf("") }
    var photoPublicId by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableStateOf(0) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        isUploading = true
        uploadError = null
        
        scope.launch {
            try {
                val fileName = getFileName(context, uri)
                val result = uploadWithProgress(context, uri) { progress ->
                    uploadProgress = progress
                }

                if (result != null && result["url"] != "ERROR") {
                    photoUrl = result["url"] as String
                    photoPublicId = result["publicId"] as String
                    
                    // Also save to general evidence vault
                    EvidenceRepository.saveEvidence(
                        url = photoUrl,
                        publicId = photoPublicId,
                        fileName = fileName
                    )
                } else {
                    uploadError = result?.get("error") as? String ?: "Upload failed"
                }
            } catch (e: Exception) {
                uploadError = e.message ?: "Unknown error"
            } finally {
                isUploading = false
                uploadProgress = 0
            }
        }
    }

    if (isSubmitted) {
        ReportSuccessScreen(
            onFindHelp = onNavigateToFindHelp,
            onReportAgain = { 
                description = ""
                locationDescription = ""
                isAnonymous = false
                isSubmitted = false 
                selectedType = IncidentType.OTHER
                photoUrl = ""
                photoPublicId = ""
            },
            onTrustedContacts = onNavigateToTrustedContacts,
            onLearn = onNavigateToEducation,
            onBackToHome = onSubmitted,
            onViewVault = onNavigateToVault
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SafeHerBlush)
                .verticalScroll(rememberScrollState()),
        ) {
            // ---- HEADER ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SafeHerPlum, Color(0xFF8B3A7E))
                        )
                    )
                    .safeDrawingPadding()
                    .padding(start = 12.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = "Safe Reporting",
                            fontSize = 13.sp,
                            color = SafeHerRose.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Document Incident",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "INCIDENT TYPE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IncidentType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedType = type },
                            label = { 
                                Text(
                                    text = type.name.replace("_", " ").lowercase()
                                        .replaceFirstChar { it.uppercase() },
                                    fontSize = 12.sp
                                ) 
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SafeHerPlum,
                                selectedLabelColor = Color.White,
                                containerColor = SafeHerCardWhite,
                                labelColor = SafeHerCharcoal
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) SafeHerPlum else Color.LightGray.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "DESCRIPTION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    placeholder = { Text("What happened? (Time, date, details...)", fontSize = 14.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafeHerPlum,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = SafeHerCardWhite,
                        unfocusedContainerColor = SafeHerCardWhite,
                        focusedTextColor = SafeHerCharcoal,
                        unfocusedTextColor = SafeHerCharcoal
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ---- PHOTO UPLOAD SECTION ----
                Text(
                    text = "PHOTO EVIDENCE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                if (photoUrl.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Evidence Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { photoUrl = ""; photoPublicId = "" },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                } else {
                    Card(
                        onClick = { if (!isUploading) filePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SafeHerCardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (isUploading) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        progress = { uploadProgress / 100f },
                                        color = SafeHerPlum,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text("Uploading $uploadProgress%", fontSize = 12.sp, color = SafeHerPlum, modifier = Modifier.padding(top = 8.dp))
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = SafeHerPlum.copy(alpha = 0.5f))
                                    Text("Add Photo Evidence", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }
                }
                
                if (uploadError != null) {
                    Text(text = uploadError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "LOCATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = locationDescription,
                    onValueChange = { locationDescription = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Where did this take place?", fontSize = 14.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SafeHerPlum,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = SafeHerCardWhite,
                        unfocusedContainerColor = SafeHerCardWhite,
                        focusedTextColor = SafeHerCharcoal,
                        unfocusedTextColor = SafeHerCharcoal
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = SafeHerCardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.border(1.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Report Anonymously",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SafeHerCharcoal
                            )
                            Text(
                                text = "Your identity will be hidden",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = isAnonymous,
                            onCheckedChange = { isAnonymous = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SafeHerRose
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        scope.launch {
                            try {
                                ReportRepository.submitReport(
                                    incidentType = selectedType,
                                    description = description,
                                    locationDescription = locationDescription,
                                    location = null, 
                                    isAnonymous = isAnonymous,
                                    photoUrl = photoUrl
                                )
                                isSubmitted = true
                            } catch (e: Exception) {
                                // Show error
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerPlum),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(text = "Submit Report", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun ReportSuccessScreen(
    onFindHelp: () -> Unit,
    onReportAgain: () -> Unit,
    onTrustedContacts: () -> Unit,
    onLearn: () -> Unit,
    onBackToHome: () -> Unit,
    onViewVault: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeHerBlush)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ---- HEADER ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SafeHerPlum)
                .safeDrawingPadding()
                .padding(start = 12.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        text = "Success",
                        fontSize = 13.sp,
                        color = SafeHerRose.copy(alpha = 0.9f)
                    )
                    Text(
                        text = "Report Received",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Thank you for your courage",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SafeHerCharcoal,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Your information has been stored securely and helps us build a safer community.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "Next Steps",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SafeHerPlum,
                letterSpacing = 1.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReportFeatureCard(
                    title = "Find Help",
                    subtitle = "Shelters, clinics\nand police nearby",
                    accentColor = Color(0xFFFDA4AF),
                    modifier = Modifier.weight(1f),
                    onClick = onFindHelp
                )
                ReportFeatureCard(
                    title = "New Report",
                    subtitle = "Document another\nincident safely",
                    accentColor = SafeHerRose,
                    modifier = Modifier.weight(1f),
                    onClick = onReportAgain
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReportFeatureCard(
                    title = "Trusted Contacts",
                    subtitle = "Manage who gets\nyour SOS alerts",
                    accentColor = SafeHerRose,
                    modifier = Modifier.weight(1f),
                    onClick = onTrustedContacts
                )
                ReportFeatureCard(
                    title = "Learn & Grow",
                    subtitle = "Myths, rights and\nsurvivor stories",
                    accentColor = Color(0xFFFDA4AF),
                    modifier = Modifier.weight(1f),
                    onClick = onLearn
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            ReportFeatureCard(
                title = "View Evidence Vault",
                subtitle = "Manage your uploaded photos securely",
                accentColor = SafeHerPlum,
                modifier = Modifier.fillMaxWidth(),
                onClick = onViewVault
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Button(
                onClick = onBackToHome,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = "Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ReportFeatureCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SafeHerCardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SafeHerCharcoal
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp),
                lineHeight = 16.sp
            )
            Text(
                text = "→",
                fontSize = 16.sp,
                color = accentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

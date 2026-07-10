package com.deepseed.safeher.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.deepseed.safeher.contact.HelpCenter
import com.deepseed.safeher.contact.HelpCenterRepository
import com.deepseed.safeher.education.EducationItem
import com.deepseed.safeher.education.EducationRepository
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCardWhite
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminDashboardScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Reports" to Icons.Default.Description,
        "Centers" to Icons.Default.LocationOn,
        "Education" to Icons.Default.School,
        "Stats" to Icons.Default.BarChart
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeHerBlush)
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
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp)
        ) {
            Column {
                Text(text = "SafeHer", fontSize = 13.sp, color = SafeHerRose.copy(alpha = 0.9f))
                Text(
                    text = "Admin Management",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            IconButton(
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                    onLogout()
                },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log Out", tint = Color.White)
            }
        }

        // ---- TABS ----
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = SafeHerPlum,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = SafeHerPlum,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEachIndexed { index, (title, icon) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { 
                        Text(
                            text = title, 
                            fontSize = 12.sp, 
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) SafeHerPlum else Color.Gray
                        ) 
                    },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (selectedTab == index) SafeHerPlum else Color.Gray
                        )
                    }
                )
            }
        }

        // ---- TAB CONTENT ----
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AdminReportsTab()
                1 -> AdminHelpCentersTab()
                2 -> AdminEducationTab()
                3 -> AdminStatsTab()
            }
        }
    }
}

// ==============================
// TAB 0: REPORTS
// ==============================
@Composable
fun AdminReportsTab() {
    var reports by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val snapshot = FirebaseFirestore.getInstance()
                .collectionGroup("reports")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get().await()
            reports = snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            errorMessage = e.message
        } finally {
            isLoading = false
        }
    }

    when {
        isLoading -> LoadingBox()
        errorMessage != null -> ErrorText(errorMessage!!)
        reports.isEmpty() -> EmptyText("No reports submitted yet.")
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(reports) { AdminReportCard(it) }
        }
    }
}

@Composable
fun AdminReportCard(report: Map<String, Any>) {
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }
    val timestamp = report["timestamp"]
    val dateText = try {
        if (timestamp is com.google.firebase.Timestamp) dateFormat.format(timestamp.toDate())
        else "Unknown date"
    } catch (_: Exception) { "Unknown date" }

    val isAnonymous = report["isAnonymous"] as? Boolean ?: false
    val reporterEmail = report["reporterEmail"] as? String ?: ""
    val reporterText = if (isAnonymous) "Anonymous Reporter" else reporterEmail.ifBlank { "Unknown User" }

    val typeLabels = mapOf(
        "PHYSICAL_ABUSE" to "Physical Abuse", "SEXUAL_ABUSE" to "Sexual Abuse",
        "EMOTIONAL_ABUSE" to "Emotional Abuse", "HARASSMENT" to "Harassment",
        "STALKING" to "Stalking", "OTHER" to "Other"
    )

    AdminCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = typeLabels[report["incidentType"]] ?: "Unknown Incident",
                fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SafeHerPlum
            )
            Box(
                modifier = Modifier
                    .background(SafeHerRose.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(text = dateText, fontSize = 10.sp, color = SafeHerPlum, fontWeight = FontWeight.Medium)
            }
        }
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))

        Text(
            text = reporterText, 
            fontSize = 13.sp, 
            fontWeight = FontWeight.SemiBold,
            color = SafeHerCharcoal
        )
        
        val locationDesc = report["locationDescription"] as? String ?: ""
        if (locationDesc.isNotBlank()) {
            Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = locationDesc, fontSize = 12.sp, color = Color.Gray)
            }
        }
        
        val lat = report["latitude"] as? Double
        val lng = report["longitude"] as? Double
        if (lat != null && lng != null) {
            Text(
                text = "GPS: ${"%.4f".format(lat)}, ${"%.4f".format(lng)}",
                fontSize = 11.sp, 
                color = Color.Gray.copy(alpha = 0.7f), 
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        val description = report["description"] as? String ?: ""
        if (description.isNotBlank()) {
            Card(
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SafeHerBlush.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = description, 
                    fontSize = 13.sp, 
                    color = SafeHerCharcoal,
                    modifier = Modifier.padding(12.dp),
                    lineHeight = 18.sp
                )
            }
        }

        val photoUrl = report["photoUrl"] as? String ?: ""
        if (photoUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Attached Evidence:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SafeHerPlum)
            Spacer(modifier = Modifier.height(4.dp))
            AsyncImage(
                model = photoUrl,
                contentDescription = "Report Evidence",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

// ==============================
// TAB 1: HELP CENTERS
// ==============================
@Composable
fun AdminHelpCentersTab() {
    var centers by remember { mutableStateOf<List<HelpCenter>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        centers = HelpCenterRepository.getHelpCenters()
        isLoading = false
    }

    LaunchedEffect(Unit) { refresh() }

    if (isLoading) { LoadingBox(); return }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminCard {
                Text("Add New Help Center", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    color = SafeHerPlum, modifier = Modifier.padding(bottom = 16.dp))
                
                AdminTextField(value = name, onValueChange = { name = it }, label = "Organization Name")
                Spacer(modifier = Modifier.height(8.dp))
                AdminTextField(value = address, onValueChange = { address = it }, label = "Full Address")
                Spacer(modifier = Modifier.height(8.dp))
                AdminTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(value = lat, onValueChange = { lat = it }, label = "Latitude", modifier = Modifier.weight(1f))
                    AdminTextField(value = lng, onValueChange = { lng = it }, label = "Longitude", modifier = Modifier.weight(1f))
                }
                
                if (statusMessage.isNotBlank()) {
                    Text(text = statusMessage, fontSize = 12.sp,
                        color = if (statusMessage.startsWith("Error")) MaterialTheme.colorScheme.error
                        else Color(0xFF2E7D32),
                        modifier = Modifier.padding(top = 12.dp))
                }
                
                Button(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerPlum),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        if (name.isBlank() || address.isBlank() || phone.isBlank() || lat.isBlank() || lng.isBlank()) {
                            statusMessage = "Please fill in all fields"; return@Button
                        }
                        scope.launch {
                            try {
                                val latVal = lat.toDoubleOrNull()
                                val lngVal = lng.toDoubleOrNull()
                                if (latVal == null || lngVal == null) {
                                    statusMessage = "Invalid latitude or longitude"
                                    return@launch
                                }
                                FirebaseFirestore.getInstance().collection("help_centers").add(
                                    mapOf("name" to name, "type" to "SUPPORT_ORG",
                                        "address" to address, "phoneNumber" to phone,
                                        "latitude" to latVal,
                                        "longitude" to lngVal)
                                ).await()
                                name = ""; address = ""; phone = ""; lat = ""; lng = ""
                                statusMessage = "Help center added successfully"
                                refresh()
                            } catch (e: Exception) {
                                statusMessage = "Error: ${e.message}"
                            }
                        }
                    }
                ) { 
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Organization", color = Color.White, fontWeight = FontWeight.Bold) 
                }
            }
        }

        items(centers) { center ->
            AdminCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(center.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SafeHerCharcoal)
                        Text(center.address, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                        Text(center.phoneNumber, fontSize = 12.sp, color = SafeHerPlum, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 2.dp))
                    }
                    IconButton(onClick = {
                        scope.launch {
                            FirebaseFirestore.getInstance().collection("help_centers").document(center.id).delete().await()
                            refresh()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F).copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

// ==============================
// TAB 2: EDUCATION
// ==============================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEducationTab() {
    val categories = listOf(
        "MYTHS_FACTS" to "Myths & Facts",
        "KNOW_YOUR_RIGHTS" to "Know Your Rights",
        "SURVIVOR_STORIES" to "Survivor Stories",
        "HEALTHY_RELATIONSHIPS" to "Healthy Relationships"
    )

    var selectedCategory by remember { mutableStateOf("MYTHS_FACTS") }
    var items by remember { mutableStateOf<List<EducationItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Form fields
    var myth by remember { mutableStateOf("") }
    var fact by remember { mutableStateOf("") }
    var rightText by remember { mutableStateOf("") }
    var storyTitle by remember { mutableStateOf("") }
    var storyText by remember { mutableStateOf("") }
    var relText by remember { mutableStateOf("") }
    var relIsHealthy by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        isLoading = true
        items = try { EducationRepository.getByCategory(selectedCategory) }
        catch (_: Exception) { emptyList() }
        isLoading = false
    }

    LaunchedEffect(selectedCategory) { refresh() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "CONTENT CATEGORY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SafeHerPlum,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (key, label) ->
                    val isSelected = selectedCategory == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = key },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SafeHerPlum,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color.Gray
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
        }

        item {
            AdminCard {
                Text("Add Educational Content", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    color = SafeHerPlum, modifier = Modifier.padding(bottom = 16.dp))

                when (selectedCategory) {
                    "MYTHS_FACTS" -> {
                        AdminTextField(value = myth, onValueChange = { myth = it }, label = "Common Myth")
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminTextField(value = fact, onValueChange = { fact = it }, label = "The Fact")
                    }
                    "KNOW_YOUR_RIGHTS" -> {
                        AdminTextField(value = rightText, onValueChange = { rightText = it }, label = "Legal Right Statement", minLines = 2)
                    }
                    "SURVIVOR_STORIES" -> {
                        AdminTextField(value = storyTitle, onValueChange = { storyTitle = it }, label = "Title (e.g. Amani's Story)")
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminTextField(value = storyText, onValueChange = { storyText = it }, label = "Full Narrative", minLines = 4)
                    }
                    "HEALTHY_RELATIONSHIPS" -> {
                        AdminTextField(value = relText, onValueChange = { relText = it }, label = "Relationship Sign/Behavior")
                        Row(
                            modifier = Modifier.padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { relIsHealthy = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (relIsHealthy) Color(0xFF2E7D32) else Color.Gray.copy(alpha = 0.1f),
                                    contentColor = if (relIsHealthy) Color.White else Color.Gray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) { Text("Healthy") }
                            Button(
                                onClick = { relIsHealthy = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!relIsHealthy) Color(0xFFD32F2F) else Color.Gray.copy(alpha = 0.1f),
                                    contentColor = if (!relIsHealthy) Color.White else Color.Gray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) { Text("Unhealthy") }
                        }
                    }
                }

                if (statusMessage.isNotBlank()) {
                    Text(text = statusMessage, fontSize = 12.sp,
                        color = if (statusMessage.startsWith("Error")) MaterialTheme.colorScheme.error
                        else Color(0xFF2E7D32),
                        modifier = Modifier.padding(top = 12.dp))
                }

                Button(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerPlum),
                    shape = RoundedCornerShape(12.dp),
                    onClick = {
                        scope.launch {
                            try {
                                val data = mutableMapOf<String, Any>("category" to selectedCategory)
                                when (selectedCategory) {
                                    "MYTHS_FACTS" -> {
                                        if (myth.isBlank() || fact.isBlank()) { statusMessage = "Fill in both fields"; return@launch }
                                        data["myth"] = myth; data["fact"] = fact
                                    }
                                    "KNOW_YOUR_RIGHTS" -> {
                                        if (rightText.isBlank()) { statusMessage = "Enter statement"; return@launch }
                                        data["text"] = rightText
                                    }
                                    "SURVIVOR_STORIES" -> {
                                        if (storyTitle.isBlank() || storyText.isBlank()) { statusMessage = "Fill in all fields"; return@launch }
                                        data["title"] = storyTitle; data["text"] = storyText
                                    }
                                    "HEALTHY_RELATIONSHIPS" -> {
                                        if (relText.isBlank()) { statusMessage = "Enter sign"; return@launch }
                                        data["text"] = relText; data["isHealthy"] = relIsHealthy
                                    }
                                }
                                FirebaseFirestore.getInstance().collection("education_content").add(data).await()
                                myth = ""; fact = ""; rightText = ""; storyTitle = ""; storyText = ""; relText = ""
                                statusMessage = "Added successfully"; refresh()
                            } catch (e: Exception) { statusMessage = "Error: ${e.message}" }
                        }
                    }
                ) { 
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish Content", color = Color.White, fontWeight = FontWeight.Bold) 
                }
            }
        }

        if (isLoading) {
            item { LoadingBox() }
        } else if (items.isEmpty()) {
            item { EmptyText("No items in this category yet.") }
        } else {
            items(items) { item ->
                AdminCard {
                    when (selectedCategory) {
                        "MYTHS_FACTS" -> {
                            Text("MYTH", fontSize = 10.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                            Text(item.myth, fontSize = 13.sp, color = SafeHerCharcoal, modifier = Modifier.padding(bottom = 8.dp))
                            Text("FACT", fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            Text(item.fact, fontSize = 13.sp, color = SafeHerCharcoal)
                        }
                        "KNOW_YOUR_RIGHTS" -> {
                            Text(item.text, fontSize = 13.sp, color = SafeHerCharcoal, lineHeight = 18.sp)
                        }
                        "SURVIVOR_STORIES" -> {
                            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SafeHerCharcoal)
                            Text(item.text, fontSize = 13.sp, color = SafeHerCharcoal, modifier = Modifier.padding(top = 4.dp), lineHeight = 18.sp)
                        }
                        "HEALTHY_RELATIONSHIPS" -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(if (item.isHealthy) Color(0xFF2E7D32) else Color(0xFFD32F2F), CircleShape))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (item.isHealthy) "HEALTHY" else "UNHEALTHY",
                                    fontSize = 11.sp,
                                    color = if (item.isHealthy) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(item.text, fontSize = 13.sp, color = SafeHerCharcoal, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                    TextButton(
                        modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                        onClick = {
                            scope.launch {
                                FirebaseFirestore.getInstance().collection("education_content").document(item.id).delete().await()
                                refresh()
                            }
                        }
                    ) { 
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFD32F2F).copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove", color = Color(0xFFD32F2F).copy(alpha = 0.7f), fontSize = 12.sp) 
                    }
                }
            }
        }
    }
}

// ==============================
// TAB 3: STATS
// ==============================
@Composable
fun AdminStatsTab() {
    var totalReports by remember { mutableIntStateOf(0) }
    var anonymousReports by remember { mutableIntStateOf(0) }
    var sosAlerts by remember { mutableIntStateOf(0) }
    var journalEntries by remember { mutableIntStateOf(0) }
    var typeCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val reportsSnap = FirebaseFirestore.getInstance()
                .collectionGroup("reports").get().await()
            val incidentsSnap = FirebaseFirestore.getInstance()
                .collectionGroup("incidents").get().await()

            totalReports = reportsSnap.size()
            anonymousReports = reportsSnap.documents.count { it.getBoolean("isAnonymous") == true }
            sosAlerts = incidentsSnap.documents.count { it.getString("source") == "sos" }
            journalEntries = incidentsSnap.documents.count { it.getString("source") == "journal" }

            val counts = mutableMapOf<String, Int>()
            reportsSnap.documents.forEach { doc ->
                val type = doc.getString("incidentType") ?: "OTHER"
                counts[type] = (counts[type] ?: 0) + 1
            }
            typeCounts = counts
        } catch (_: Exception) {
        } finally {
            isLoading = false
        }
    }

    if (isLoading) { LoadingBox(); return }

    val typeLabels = mapOf(
        "PHYSICAL_ABUSE" to "Physical Abuse", "SEXUAL_ABUSE" to "Sexual Abuse",
        "EMOTIONAL_ABUSE" to "Emotional Abuse", "HARASSMENT" to "Harassment",
        "STALKING" to "Stalking", "OTHER" to "Other"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Activity Overview", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = SafeHerCharcoal, modifier = Modifier.padding(bottom = 12.dp))

            listOf(
                Triple("Total Reports", totalReports, SafeHerPlum),
                Triple("SOS Alerts", sosAlerts, Color(0xFFD32F2F)),
                Triple("Journal Entries", journalEntries, SafeHerCharcoal),
                Triple("Anonymous %", if (totalReports > 0) (anonymousReports * 100 / totalReports) else 0, SafeHerRose)
            ).forEach { (label, count, color) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = label, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (label.contains("%")) "$count%" else count.toString(), 
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold, 
                            color = color
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (typeCounts.isNotEmpty()) {
                Text("Incident Distribution", fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = SafeHerCharcoal,
                    modifier = Modifier.padding(top = 12.dp, bottom = 12.dp))

                val maxCount = typeCounts.values.maxOrNull() ?: 1
                typeCounts.entries.sortedByDescending { it.value }.forEach { (type, count) ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(typeLabels[type] ?: type, fontSize = 13.sp, color = SafeHerCharcoal, fontWeight = FontWeight.Medium)
                                Text(count.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SafeHerPlum)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .background(Color(0xFFF5F5F5), RoundedCornerShape(3.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(count.toFloat() / maxCount.toFloat())
                                        .height(6.dp)
                                        .background(SafeHerPlum, RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==============================
// SHARED COMPOSABLES
// ==============================
@Composable
fun AdminCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), content = content)
    }
}

@Composable
fun AdminTextField(
    value: String, 
    onValueChange: (String) -> Unit, 
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 13.sp) },
        modifier = modifier.fillMaxWidth(),
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SafeHerPlum,
            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
            focusedLabelColor = SafeHerPlum,
            cursorColor = SafeHerPlum
        )
    )
}

@Composable
fun LoadingBox() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SafeHerPlum)
    }
}

@Composable
fun EmptyText(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, color = Color.Gray, fontSize = 14.sp)
        }
    }
}

@Composable
fun ErrorText(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text = "Error: $message", color = MaterialTheme.colorScheme.error, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

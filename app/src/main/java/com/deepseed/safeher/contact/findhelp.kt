package com.deepseed.safeher.contact

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.location.getCurrentLocation
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCardWhite
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@SuppressLint("MissingPermission")
@Composable
fun FindHelpScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mombasaCenter = LatLng(-4.0435, 39.6682)

    var helpCenters by remember { mutableStateOf<List<HelpCenter>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(mombasaCenter, 12f)
    }

    LaunchedEffect(Unit) {
        try {
            helpCenters = HelpCenterRepository.getHelpCenters()
            
            // Try to get user's real location and center map there
            val userLoc = getCurrentLocation(context)
            if (userLoc != null) {
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(userLoc.latitude, userLoc.longitude), 
                        14f
                    )
                )
            }
        } catch (e: Exception) {
            errorMessage = "Could not load help centers. Check your connection."
        } finally {
            isLoading = false
        }
    }

    val filteredCenters = remember(searchQuery, helpCenters) {
        if (searchQuery.isBlank()) {
            helpCenters
        } else {
            helpCenters.filter { 
                it.name.contains(searchQuery, ignoreCase = true) || 
                it.address.contains(searchQuery, ignoreCase = true) ||
                typeLabel(it.type).contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SafeHerBlush)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SafeHerPlum)
                .padding(start = 16.dp, end = 16.dp, top = 48.dp, bottom = 16.dp)
        ) {
            Text(
                text = "Find Help Near You",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search by name, address, or type...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = SafeHerPlum,
                unfocusedBorderColor = Color.LightGray
            )
        )

        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = true)
        ) {
            filteredCenters.forEach { center ->
                Marker(
                    state = MarkerState(position = LatLng(center.latitude, center.longitude)),
                    title = center.name,
                    snippet = center.address
                )
            }
        }

        when {
            isLoading -> {
                Text(
                    text = "Loading help centers...",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            filteredCenters.isEmpty() && searchQuery.isNotEmpty() -> {
                Text(
                    text = "No help centers found matching '$searchQuery'",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(filteredCenters) { center ->
                        HelpCenterCard(
                            center = center,
                            onGetDirections = {
                                val gmmIntentUri = Uri.parse(
                                    "google.navigation:q=${center.latitude},${center.longitude}"
                                )
                                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                mapIntent.setPackage("com.google.android.apps.maps")
                                context.startActivity(mapIntent)
                            },
                            onCall = {
                                val dialIntent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:${center.phoneNumber}")
                                )
                                context.startActivity(dialIntent)
                            }
                        )
                    }
                }
            }
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
        ) {
            Text("Back to Home", color = SafeHerPlum)
        }
    }
}

@Composable
private fun HelpCenterCard(
    center: HelpCenter,
    onGetDirections: () -> Unit,
    onCall: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = SafeHerCardWhite
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = center.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SafeHerCharcoal
            )
            Text(
                text = typeLabel(center.type),
                fontSize = 13.sp,
                color = SafeHerPlum,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = center.address,
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onGetDirections,
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerRose),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Get Directions", color = Color.White)
                }
                Button(
                    onClick = onCall,
                    colors = ButtonDefaults.buttonColors(containerColor = SafeHerRose.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Call", color = SafeHerPlum)
                }
            }
        }
    }
}

private fun typeLabel(type: String): String {
    return when (type) {
        "SUPPORT_ORG" -> "Support Organization"
        "POLICE" -> "Police Station"
        "HOSPITAL" -> "Hospital / Clinic"
        else -> type
    }
}

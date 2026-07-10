package com.deepseed.safeher.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepseed.safeher.ui.theme.SafeHerBlush
import com.deepseed.safeher.ui.theme.SafeHerCardWhite
import com.deepseed.safeher.ui.theme.SafeHerCharcoal
import com.deepseed.safeher.ui.theme.SafeHerEmergencyRed
import com.deepseed.safeher.ui.theme.SafeHerPlum
import com.deepseed.safeher.ui.theme.SafeHerRose
import com.google.firebase.auth.FirebaseAuth

@Composable
fun HomeScreen(
    onSosClick: () -> Unit,
    onFindHelpClick: () -> Unit,
    onReportClick: () -> Unit,
    onTrustedContactsClick: () -> Unit,
    onEducationClick: () -> Unit,
    onQuickExit: () -> Unit,
    onLogout: () -> Unit,
    trustedContactCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val currentUser = remember { FirebaseAuth.getInstance().currentUser }
    val displayName = currentUser?.email
        ?.substringBefore("@")
        ?.replaceFirstChar { it.uppercase() } ?: "there"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SafeHerBlush)
            .verticalScroll(rememberScrollState())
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
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 16.dp)
        ) {
            Column {
                Text(
                    text = "Welcome back 🌸",
                    fontSize = 13.sp,
                    color = SafeHerRose.copy(alpha = 0.9f)
                )
                Text(
                    text = displayName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "How can we help you today?",
                    fontSize = 12.sp,
                    color = SafeHerRose.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.size(8.dp))
                
                // Profile button
                IconButton(
                    onClick = onQuickExit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // ---- SAFETY STATUS ----
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SafeHerCardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "SAFETY STATUS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SafeHerPlum,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "👥 Contacts: $trustedContactCount",
                        fontSize = 11.sp,
                        color = SafeHerCharcoal
                    )
                    Text(
                        text = "📍 Location: Active",
                        fontSize = 11.sp,
                        color = SafeHerCharcoal
                    )
                    Text(
                        text = "⏱ Last seen: now",
                        fontSize = 11.sp,
                        color = SafeHerCharcoal
                    )
                }
            }
        }

        // ---- SOS BUTTON ----
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SafeHerCardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SosButton(onClick = onSosClick)
                Text(
                    text = "Hold for emergency alert",
                    fontSize = 12.sp,
                    color = SafeHerPlum.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        // ---- FEATURE CARDS ROW 1 ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                title = "Find Help",
                subtitle = "Shelters, clinics\nand police nearby",
                accentColor = Color(0xFFFDA4AF),
                modifier = Modifier.weight(1f),
                onClick = onFindHelpClick
            )
            FeatureCard(
                title = "Report Incident",
                subtitle = "Document safely,\nanonymously",
                accentColor = Color(0xFF9C6B98),
                modifier = Modifier.weight(1f),
                onClick = onReportClick
            )
        }

        // ---- FEATURE CARDS ROW 2 ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeatureCard(
                title = "Trusted Contacts",
                subtitle = "Manage who gets\nyour SOS alerts",
                accentColor = SafeHerPlum,
                modifier = Modifier.weight(1f),
                onClick = onTrustedContactsClick
            )
            FeatureCard(
                title = "Learn & Grow",
                subtitle = "Myths, rights and\nsurvivor stories",
                accentColor = SafeHerRose,
                modifier = Modifier.weight(1f),
                onClick = onEducationClick
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SosButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(SafeHerEmergencyRed)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SOS",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )
    }
}

@Composable
fun FeatureCard(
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
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accentColor)
            )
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
}

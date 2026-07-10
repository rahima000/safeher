package com.deepseed.safeher.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.deepseed.safeher.contact.SmsResult
import com.deepseed.safeher.contact.TrustedContactsRepository
import com.deepseed.safeher.contact.sendEmergencySms
import com.deepseed.safeher.incident.IncidentRepository
import com.deepseed.safeher.location.getCurrentLocation
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private enum class SosStage {
    COUNTDOWN,
    SENDING,
    RESULT
}

@Composable
fun SosScreen(
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var stage by remember { mutableStateOf(SosStage.COUNTDOWN) }
    var secondsLeft by remember { mutableIntStateOf(5) }
    var isCounting by remember { mutableStateOf(value = true) }
    var smsResults by remember { mutableStateOf<List<SmsResult>>(emptyList()) }
    var resultMessage by remember { mutableStateOf("") }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasSmsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.SEND_SMS,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> hasLocationPermission = granted }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> hasSmsPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (!hasSmsPermission) {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    LaunchedEffect(isCounting) {
        if (isCounting) {
            while (isActive && (secondsLeft > 0)) {
                delay(1000)
                secondsLeft -= 1
            }
            if (secondsLeft == 0) {
                stage = SosStage.SENDING
            }
        }
    }

    LaunchedEffect(stage) {
        if (stage == SosStage.SENDING) {
            // Start fetching location and contacts in parallel
            val locationDeferred = async {
                if (hasLocationPermission) getCurrentLocation(context) else null
            }
            val contactsDeferred = async {
                try {
                    TrustedContactsRepository.getContactsOnce()
                } catch (_: Exception) {
                    emptyList()
                }
            }

            val contacts = contactsDeferred.await()
            val location = locationDeferred.await()

            if (contacts.isEmpty()) {
                resultMessage = "No trusted contacts saved. Please add at least one contact " +
                        "before using SOS."
                stage = SosStage.RESULT
                return@LaunchedEffect
            }

            if (!hasSmsPermission) {
                resultMessage = "SMS permission was not granted, so contacts could not be alerted. " +
                        "Your incident was still logged."
                // Log in background
                scope.launch { IncidentRepository.logIncident(location = location, smsSent = false) }
                stage = SosStage.RESULT
                return@LaunchedEffect
            }

            smsResults = sendEmergencySms(context, contacts, location)
            val successCount = smsResults.count { it.success }

            // Log in background
            scope.launch {
                IncidentRepository.logIncident(
                    location = location,
                    smsSent = successCount > 0,
                )
            }

            resultMessage = if (successCount == contacts.size) {
                "Alert sent to all $successCount trusted contact(s)."
            } else {
                "Alert sent to $successCount of ${contacts.size} contact(s). " +
                        "Some messages may have failed."
            }

            stage = SosStage.RESULT
        }
    }

    when (stage) {
        SosStage.COUNTDOWN -> CountdownContent(
            secondsLeft = secondsLeft,
            hasLocationPermission = hasLocationPermission,
            hasSmsPermission = hasSmsPermission,
        ) {
            isCounting = false
            onCancel()
        }

        SosStage.SENDING -> SendingContent()

        SosStage.RESULT -> ResultContent(
            message = resultMessage,
            onDone = onDone,
        )
    }
}

@Composable
private fun CountdownContent(
    secondsLeft: Int,
    hasLocationPermission: Boolean,
    hasSmsPermission: Boolean,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Sending alert in", fontSize = 20.sp, color = Color.Black)

        Box(
            modifier = Modifier
                .padding(top = 24.dp, bottom = 24.dp)
                .size(140.dp)
                .background(color = Color(0xFFD32F2F), shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = secondsLeft.toString(), fontSize = 56.sp, color = Color.White)
        }

        if (!hasLocationPermission || !hasSmsPermission) {
            Text(
                text = "Some permissions were not granted. The alert may not include full " +
                        "location or may not send.",
                fontSize = 13.sp,
                color = Color(0xFFD32F2F),
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        Text(
            text = "Your location will be sent to your trusted contacts",
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 32.dp),
        )

        Button(
            onClick = onCancel,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
            ),
        ) {
            Text(text = "CANCEL", fontSize = 18.sp, color = Color.White)
        }
    }
}

@Composable
private fun SendingContent() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = Color.Black)
        Text(
            text = "Sending alert to your trusted contacts...",
            color = Color.Black,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
private fun ResultContent(
    message: String,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = message, fontSize = 16.sp, color = Color.Black)

        Button(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("Continue", color = Color.White)
        }
    }
}

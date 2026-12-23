package com.smch.patientmitra.ui.main

import androidx.compose.foundation.clickable

import android.Manifest
import android.app.Activity
import android.content.Context
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.smch.patientmitra.PatientLanguage
import com.smch.patientmitra.VoiceAssistant
import com.smch.patientmitra.VoiceOutput

import com.smch.patientmitra.PatientRegistration
import com.smch.patientmitra.OPDAppointment
import com.smch.patientmitra.FindDoctors
import com.smch.patientmitra.HospitalFees
import com.smch.patientmitra.MedicalReports
import com.smch.patientmitra.HospitalInformation
import com.smch.patientmitra.HospitalNavigation
@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val blue = Color(0xFF00506E)
    val backgroundColor = Color(0xFFF3F7FB)

    // Save mute preference permanently
    val preferences = remember {
        context.getSharedPreferences(
            "SMCH_VOICE_SETTINGS",
            Context.MODE_PRIVATE
        )
    }

    var voiceMuted by remember {
        mutableStateOf(
            preferences.getBoolean("voice_muted", false)
        )
    }

    var recognizedText by remember {
        mutableStateOf("")
    }

    var voiceStatus by remember {
        mutableStateOf("Tap the microphone and speak")
    }

    var recognizedLanguage by remember {
        mutableStateOf(PatientLanguage.ENGLISH)
    }

    val voiceOutput = remember {
        VoiceOutput(context)
    }

    LaunchedEffect(voiceOutput, voiceMuted) {
        voiceOutput.setMuted(voiceMuted)
    }

    DisposableEffect(voiceOutput) {
        onDispose {
            voiceOutput.shutdown()
        }
    }

    // Speech recognition result
    val speechLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val data = result.data

                val matches =
                    data?.getStringArrayListExtra(
                        RecognizerIntent.EXTRA_RESULTS
                    )

                recognizedText = matches?.firstOrNull() ?: ""

                val detectedLocale =
                    data?.getStringExtra(
                        RecognizerIntent.EXTRA_LANGUAGE
                    )

                recognizedLanguage =
                    VoiceAssistant.detectLanguage(
                        recognizedText,
                        detectedLocale
                    )

                if (recognizedText.isNotBlank()) {

                    voiceStatus =
                        "Speech recognized: ${recognizedLanguage.label}"

                    voiceOutput.speak(
                        recognizedText,
                        recognizedLanguage
                    )

                } else {
                    voiceStatus = "Please try speaking again"
                }

            } else {
                voiceStatus =
                    "Speech recognition cancelled or unavailable"
            }
        }

    // Microphone permission
    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {

                if (VoiceAssistant.isAvailable(context)) {
                    speechLauncher.launch(
                        VoiceAssistant.createAutoIntent()
                    )
                } else {
                    voiceStatus =
                        "Speech recognition is unavailable on this device"
                }

            } else {
                voiceStatus =
                    "Microphone permission is required"
            }
        }

   val options: List<Pair<String, NavKey>> = listOf(
    "👤 Patient Registration" to PatientRegistration,
    "📅 OPD Counter & Appointment" to OPDAppointment,
    "🩺 Find Doctors" to FindDoctors,
    "💰 Hospital Fees & Test Prices" to HospitalFees,
    "📄 Medical Reports" to MedicalReports,
    "🏥 Hospital Information" to HospitalInformation,
    "🧭 Hospital Navigation" to HospitalNavigation
)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // Hospital heading
        Text(
            text = "SMCH Patient Mitra",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = blue
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Silchar Medical College & Hospital",
            fontSize = 15.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Voice assistant card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = blue
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {

                // Mute / Unmute
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    IconButton(
                        onClick = {
                            voiceMuted = !voiceMuted

                            preferences.edit()
                                .putBoolean("voice_muted", voiceMuted)
                                .apply()

                            voiceOutput.setMuted(voiceMuted)
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (voiceMuted)
                                    Icons.Default.VolumeOff
                                else
                                    Icons.Default.VolumeUp,

                            contentDescription =
                                if (voiceMuted)
                                    "Unmute voice"
                                else
                                    "Mute voice",

                            tint = Color.White
                        )
                    }
                }

                Button(
                    onClick = {
                        permissionLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🎙 Speak Now")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Speak in Assamese, Bengali, Hindi or English",
                    fontSize = 14.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = voiceStatus,
                    color = Color.White,
                    fontSize = 13.sp
                )

                // Recognized speech
                if (recognizedText.isNotBlank()) {

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "You said: $recognizedText",
                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Listen Again button
                    OutlinedButton(
                        onClick = {
                            voiceOutput.replay(
                                recognizedText
                            )
                        },
                        enabled = !voiceMuted,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔊 Listen Again")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "How can we help you?",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = blue
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Hospital services
        options.forEach { (item, destination) ->

            Card(
                modifier = Modifier
    .fillMaxWidth()
    .padding(vertical = 6.dp)
    .clickable {
        onItemClick(destination)
    },

                shape = RoundedCornerShape(15.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),

                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {

                Text(
                    text = item,
                    modifier = Modifier.padding(20.dp),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = blue
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your hospital, your language, your companion.",
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            ),
            fontSize = 13.sp,
            color = Color.Gray
        )
    }
}

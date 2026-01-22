package com.example.parentsafekid

import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.*

data class SafetyAlert(val appName: String = "", val message: String = "", val imageBuffer: String = "")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val parentID = "PARENT_" + Build.MODEL.replace(" ", "_")
        val codeRef = FirebaseDatabase.getInstance().getReference("pairing_codes")
        val database = FirebaseDatabase.getInstance().getReference("alerts").child(parentID)

        setContent {
            val context = LocalContext.current
            var pairingCode by remember { mutableStateOf("Checking...") }
            var alertsList by remember { mutableStateOf(listOf<SafetyAlert>()) }
            val bgGradient = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))

            // --- FIXED GENERATE LOGIC ---
            fun generateNewCode() {
                pairingCode = "Generating..."
                // Pehle is device ka koi bhi purana code delete karo
                codeRef.orderByValue().equalTo(parentID).get().addOnSuccessListener { snapshot ->
                    snapshot.children.forEach { it.ref.removeValue() }

                    // Ab naya 6-digit code banao
                    val newCode = (100000..999999).random().toString()
                    codeRef.child(newCode).setValue(parentID).addOnSuccessListener {
                        pairingCode = newCode
                        Toast.makeText(context, "New Code Generated!", Toast.LENGTH_SHORT).show()
                    }
                }.addOnFailureListener {
                    pairingCode = "Error!"
                }
            }

            LaunchedEffect(Unit) {
                codeRef.orderByValue().equalTo(parentID).addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        pairingCode = if (snapshot.exists()) snapshot.children.first().key ?: "" else "Unlinked"
                    }
                    override fun onCancelled(e: DatabaseError) {}
                })

                database.addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val list = mutableListOf<SafetyAlert>()
                        snapshot.children.forEach { it.getValue(SafetyAlert::class.java)?.let { a -> list.add(a) } }
                        alertsList = list.asReversed()
                    }
                    override fun onCancelled(e: DatabaseError) {}
                })
            }

            Box(modifier = Modifier.fillMaxSize().background(bgGradient).padding(16.dp)) {
                Column {
                    Text("SafeKid Parent Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {

                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Pairing Code", color = Color.Gray, fontSize = 12.sp)
                                    Text(
                                        pairingCode,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF818CF8)
                                    )
                                }

                                Button(
                                    onClick = { generateNewCode() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(
                                            0xFF6366F1
                                        )
                                    )
                                ) {
                                    Text("Link New")
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- BUTTON 1: CLEAR HISTORY ---
                            Button(
                                onClick = {
                                    if (pairingCode != "Unlinked" && pairingCode != "Checking...") {
                                        // Sirf Alerts delete karega, Pairing bani rahegi
                                        database.removeValue().addOnSuccessListener {
                                            Toast.makeText(
                                                context,
                                                "Alert History Cleared",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF4B5563
                                    )
                                ) // Grey color for history
                            ) {
                                Text("Clear Alert History")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // --- BUTTON 2: DISCONNECT DEVICE ---
                            Button(
                                onClick = {
                                    if (pairingCode.length == 6) {
                                        // Pairing code delete karega, device unpair ho jayegi
                                        codeRef.child(pairingCode).removeValue()
                                            .addOnSuccessListener {
                                                Toast.makeText(
                                                    context,
                                                    "Device Disconnected",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFFEF4444
                                    )
                                ) // Red color for disconnect
                            ) {
                                Text("Disconnect & Remove Device")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Live Alerts Feed", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)

                    if (alertsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🛰️", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Waiting for child alerts...", color = Color.Gray)
                            }
                        }
                    } else {
                        LazyColumn {
                            items(alertsList) { alert -> ProfessionalAlertCard(alert) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalAlertCard(alert: SafetyAlert) {
    // 1. Decryption logic ko UI se pehle handle karein
    val decryptedMessage = remember(alert.message) {
        SecurityUtils.decrypt(alert.message)
    }

    // 2. Image bitmap ko pehle hi decode kar lein taaki try-catch ki zaroorat na pade
    val bitmap = remember(alert.imageBuffer) {
        if (alert.imageBuffer.isNotEmpty()) {
            try {
                val decoded = Base64.decode(alert.imageBuffer, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
            } catch (e: Exception) {
                null
            }
        } else null
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // App Name display
            Text(text = alert.appName, color = Color(0xFFF87171), fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            // Ab user ko "EaY/uvk..." ki jagah real message dikhega
            Text(text = "Message: $decryptedMessage", color = Color.White)

            // 3. Screenshot display logic bina try-catch ke
            bitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(top = 10.dp)
                        .background(Color.Black, RoundedCornerShape(12.dp))
                )
            }
        }
    }
}
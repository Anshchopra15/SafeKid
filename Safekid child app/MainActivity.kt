package com.example.safekidchildapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("SafeKid", Context.MODE_PRIVATE)
        val savedCode = prefs.getString("pairing_code", "") ?: ""

        // Redirect logic (Wahi purana stable logic)
        if (savedCode.isNotEmpty()) {
            FirebaseDatabase.getInstance().getReference("pairing_codes").child(savedCode)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) {
                            prefs.edit().clear().apply()
                            val intent = Intent(this@MainActivity, PairingActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }
                    }
                    override fun onCancelled(e: DatabaseError) {}
                })
        }

        setContent {
            // Cyber Dark Gradient
            val bgGradient = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))

            Box(modifier = Modifier.fillMaxSize().background(bgGradient).padding(24.dp)) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Shield Icon (Emoji based)
                    Surface(
                        modifier = Modifier.size(100.dp),
                        shape = RoundedCornerShape(25.dp),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🛡️", fontSize = 50.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "Protection is Ready",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Click below to enable the protective layer and start monitoring threats.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    // --- ENABLE PROTECTIVE LAYER BUTTON ---
                    Button(
                        onClick = {
                            // Seedha Accessibility Settings kholne ka logic
                            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                            startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Text(
                            "ENABLE PROTECTIVE LAYER",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
                
                Text(
                    "Powered by Safe-Tech",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                    color = Color.Gray.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
        }
    }
}
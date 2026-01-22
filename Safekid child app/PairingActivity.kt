package com.example.safekidchildapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import com.google.firebase.database.FirebaseDatabase

class PairingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("SafeKid", Context.MODE_PRIVATE)
        if (prefs.contains("parent_id")) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        setContent {
            var codeInput by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(false) }

            // Professional Gradient Background
            val mainGradient = Brush.verticalGradient(
                colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
            )
            val buttonGradient = Brush.horizontalGradient(
                colors = listOf(Color(0xFF6366F1), Color(0xFFA855F7))
            )

            Box(modifier = Modifier.fillMaxSize().background(mainGradient).padding(24.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.Center).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo or Icon Placeholder
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🛡️", fontSize = 40.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "SafeKid Link",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Secure your child's digital world",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    // Input Field with Custom Design
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { if (it.length <= 6) codeInput = it },
                        label = { Text("6-Digit Pairing Code", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                            focusedContainerColor = Color.White.copy(alpha = 0.05f)
                        )
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Gradient Link Button
                    Button(
                        onClick = {
                            isLoading = true
                            FirebaseDatabase.getInstance().getReference("pairing_codes")
                                .child(codeInput).get().addOnSuccessListener { snapshot ->
                                    if (snapshot.exists()) {
                                        val pID = snapshot.value.toString()
                                        prefs.edit().putString("parent_id", pID)
                                            .putString("pairing_code", codeInput).apply()
                                        startActivity(Intent(this@PairingActivity, MainActivity::class.java))
                                        finish()
                                    } else {
                                        isLoading = false
                                        Toast.makeText(this@PairingActivity, "Invalid Code!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        enabled = codeInput.length == 6 && !isLoading
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(buttonGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("CONNECT DEVICE", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                            }
                        }
                    }
                }

                Text(
                    text = "Powered by Safe-Tech",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                    fontSize = 12.sp,
                    color = Color.Gray.copy(alpha = 0.6f)
                )
            }
        }
    }
}
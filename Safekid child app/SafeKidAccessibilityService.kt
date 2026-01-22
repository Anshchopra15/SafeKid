package com.example.safekidchildapp

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.Base64
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.RequiresApi
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class SafeKidAccessibilityService : AccessibilityService() {

    private var lastDetectedText = ""

    // Chrome ko block rakha gaya hai jaisa aapne chaha tha
    private val blockedPackages = listOf(
        "com.android.chrome",
        "com.google.android.googlequicksearchbox",
        "com.android.settings",
        "com.google.android.apps.photos",
        "com.android.gallery3d"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val currentPackage = event?.packageName?.toString() ?: ""

        if (blockedPackages.any { currentPackage.contains(it) }) return

        val prefs = getSharedPreferences("SafeKid", Context.MODE_PRIVATE)
        val pCode = prefs.getString("pairing_code", null) ?: return
        val pID = prefs.getString("parent_id", null) ?: return

        val rootNode = rootInActiveWindow ?: return
        val appName = getAppName(currentPackage)

        checkNodes(rootNode, appName, pID, pCode)
    }

    private fun checkNodes(node: AccessibilityNodeInfo, appName: String, pID: String, pCode: String) {
        if (node.isPassword) return

        val text = node.text?.toString() ?: ""
        // Stranger threat keywords list
        val keywords = listOf("sexy", "blackmail", "secret", "meet me", "alone")

        if (keywords.any { text.contains(it, ignoreCase = true) } && text != lastDetectedText) {
            lastDetectedText = text
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                takeScreenshotAndUpload(text, appName, pID, pCode)
            }
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) checkNodes(child, appName, pID, pCode)
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun takeScreenshotAndUpload(msg: String, app: String, pID: String, pCode: String) {
        takeScreenshot(0, mainExecutor, object : TakeScreenshotCallback {
            override fun onSuccess(res: ScreenshotResult) {
                val bitmap = Bitmap.wrapHardwareBuffer(res.hardwareBuffer, res.colorSpace) ?: return
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 25, baos)
                val base64 = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT)

                // --- AES ENCRYPTION INJECTION ---
                // Firebase Console mein developer ko sirf encrypted text dikhega
                val encryptedMsg = SecurityUtils.encrypt(msg)

                val codeCheckRef = FirebaseDatabase.getInstance().getReference("pairing_codes").child(pCode)

                codeCheckRef.get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val db = FirebaseDatabase.getInstance().getReference("alerts").child(pID)
                        val data = mapOf(
                            "appName" to app,
                            "message" to encryptedMsg, // Ab yeh field safe hai
                            "imageBuffer" to base64,
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.push().setValue(data)
                    }
                }
            }
            override fun onFailure(err: Int) {}
        })
    }

    private fun getAppName(packageName: String): String {
        return try {
            val pm = packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    override fun onInterrupt() {}
}
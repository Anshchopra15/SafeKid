package com.example.safekidchildapp // Parent app mein uska package name use karein

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object SecurityUtils {
    // Ye 16-character key hai. Ise hamesha secret rakhein.
    private const val AES_KEY = "SafeTech_SecretX"

    fun encrypt(strToEncrypt: String): String {
        return try {
            val secretKey = SecretKeySpec(AES_KEY.toByteArray(), "AES")
            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            Base64.encodeToString(cipher.doFinal(strToEncrypt.toByteArray()), Base64.DEFAULT)
        } catch (e: Exception) {
            "EncryptionError"
        }
    }

    fun decrypt(strToDecrypt: String): String {
        return try {
            val secretKey = SecretKeySpec(AES_KEY.toByteArray(), "AES")
            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.DECRYPT_MODE, secretKey)
            String(cipher.doFinal(Base64.decode(strToDecrypt, Base64.DEFAULT)))
        } catch (e: Exception) {
            "DecryptionError"
        }
    }
}
package com.ka17aan.youstudy.data

import java.security.MessageDigest
import java.security.SecureRandom

object SecurityUtils {
    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        val hexArray = "0123456789abcdef".toCharArray()
        for (j in bytes.indices) {
            val v = bytes[j].toInt() and 0xFF
            hexChars[j * 2] = hexArray[v ushr 4]
            hexChars[j * 2 + 1] = hexArray[v and 0x0F]
        }
        return String(hexChars)
    }

    fun generateSaltHex(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return bytesToHex(salt)
    }

    fun hashPin(pin: String, saltHex: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$pin:apexstudy_ka17aan".toByteArray(Charsets.UTF_8)
        return bytesToHex(md.digest(input))
    }

    fun sha256(content: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return bytesToHex(md.digest(content.toByteArray(Charsets.UTF_8)))
    }

    fun verifyPin(candidatePin: String, saltHex: String, expectedHash: String): Boolean {
        if (saltHex.isBlank() || expectedHash.isBlank()) return false
        val actual = hashPin(candidatePin, saltHex)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

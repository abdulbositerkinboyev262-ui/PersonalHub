package com.abdulbosit.personalhub

import android.content.Context
import java.security.MessageDigest

object SecurityHelper {
    private const val PREFS_NAME = "personalhub_security"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_QUESTION = "recovery_question"
    private const val KEY_ANSWER_HASH = "recovery_answer_hash"
    private const val KEY_LOCK_ENABLED = "lock_enabled"

    fun isPinSet(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank()
    }

    fun isLockEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return isPinSet(context) && prefs.getBoolean(KEY_LOCK_ENABLED, true)
    }

    fun setLockEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    fun setupPinAndRecovery(
        context: Context,
        pin: String,
        question: String,
        answer: String
    ) {
        val cleanPin = pin.trim()
        val normalizedAnswer = normalizeAnswer(answer)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PIN_HASH, sha256(cleanPin))
            .putString(KEY_QUESTION, question.trim())
            .putString(KEY_ANSWER_HASH, sha256(normalizedAnswer))
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }

    fun verifyPin(context: Context, pin: String): Boolean {
        val savedHash = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PIN_HASH, null) ?: return false
        return savedHash == sha256(pin.trim())
    }

    fun getRecoveryQuestion(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_QUESTION, "") ?: ""
    }

    fun verifyRecoveryAnswer(context: Context, answer: String): Boolean {
        val savedHash = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ANSWER_HASH, null) ?: return false
        return savedHash == sha256(normalizeAnswer(answer))
    }

    fun resetPin(context: Context, newPin: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PIN_HASH, sha256(newPin.trim()))
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }

    private fun normalizeAnswer(text: String): String {
        return text.trim().lowercase().replace(Regex("\\s+"), " ")
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

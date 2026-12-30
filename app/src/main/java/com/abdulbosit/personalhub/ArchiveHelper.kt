package com.abdulbosit.personalhub

import android.content.Context

data class ArchiveItem(
    val id: String,
    val sourcePrefs: String,
    val sourceKey: String,
    val label: String,
    val rawPayload: String,
    val deletedAt: Long
)

object ArchiveHelper {
    private const val PREFS_NAME = "personalhub_archive"
    private const val KEY_LIST = "archive_list"
    private const val ROW_SEP = "\u001E"
    private const val COL_SEP = "\u001D"
    private const val THIRTY_DAYS_MS = 30L * 24 * 60 * 60 * 1000

    fun moveToArchive(
        context: Context,
        sourcePrefs: String,
        sourceKey: String,
        label: String,
        rawPayload: String
    ) {
        val current = loadAll(context).toMutableList()
        val item = ArchiveItem(
            id = "${System.currentTimeMillis()}_${(100..999).random()}",
            sourcePrefs = sourcePrefs,
            sourceKey = sourceKey,
            label = label,
            rawPayload = rawPayload,
            deletedAt = System.currentTimeMillis()
        )
        current.add(0, item)
        saveAll(context, current)
    }

    fun loadAll(context: Context): List<ArchiveItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_LIST, "") ?: ""
        if (raw.isBlank()) return emptyList()

        val now = System.currentTimeMillis()
        val items = raw.split(ROW_SEP)
            .filter { it.isNotBlank() }
            .mapNotNull { row ->
                val parts = row.split(COL_SEP)
                if (parts.size < 6) return@mapNotNull null
                ArchiveItem(
                    id = parts[0],
                    sourcePrefs = parts[1],
                    sourceKey = parts[2],
                    label = parts[3],
                    rawPayload = parts[4],
                    deletedAt = parts[5].toLongOrNull() ?: now
                )
            }

        val valid = items.filter { now - it.deletedAt < THIRTY_DAYS_MS }
        if (valid.size != items.size) {
            saveAll(context, valid)
        }
        return valid
    }

    fun restore(context: Context, item: ArchiveItem) {
        val targetPrefs = context.getSharedPreferences(item.sourcePrefs, Context.MODE_PRIVATE)
        val existing = targetPrefs.getString(item.sourceKey, "") ?: ""
        val updated = if (existing.isBlank()) item.rawPayload else "${item.rawPayload}$ROW_SEP$existing"
        targetPrefs.edit().putString(item.sourceKey, updated).apply()
        deletePermanently(context, item.id)
    }

    fun deletePermanently(context: Context, id: String) {
        val updated = loadAll(context).filterNot { it.id == id }
        saveAll(context, updated)
    }

    fun emptyArchive(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().remove(KEY_LIST).apply()
    }

    fun daysLeft(deletedAt: Long): Int {
        val remaining = THIRTY_DAYS_MS - (System.currentTimeMillis() - deletedAt)
        val days = (remaining / (24 * 60 * 60 * 1000)).toInt()
        return if (days < 0) 0 else days + 1
    }

    private fun saveAll(context: Context, items: List<ArchiveItem>) {
        val serialized = items.joinToString(ROW_SEP) { item ->
            listOf(
                item.id,
                item.sourcePrefs,
                item.sourceKey,
                item.label,
                item.rawPayload,
                item.deletedAt.toString()
            ).joinToString(COL_SEP)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_LIST, serialized).apply()
    }
}

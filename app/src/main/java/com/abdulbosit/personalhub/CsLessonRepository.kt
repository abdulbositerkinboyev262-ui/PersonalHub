package com.abdulbosit.personalhub

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object CsLessonRepository {

    private const val CACHE_FILE_NAME = "cs_lessons_cache.json"

    suspend fun loadCachedJson(context: Context): String? = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, CACHE_FILE_NAME)
        if (!file.exists()) return@withContext null
        runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
    }

    suspend fun fetchAndCacheJson(context: Context, remoteUrl: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    requestMethod = "GET"
                }
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                connection.disconnect()

                // Faqat massiv JSON ekanini tekshirib, keyin keshga yozamiz
                JSONArray(body)
                File(context.filesDir, CACHE_FILE_NAME).writeText(body, Charsets.UTF_8)
                body
            }.getOrNull()
        }

    fun mergeById(
        offlineLessons: List<CsLesson>,
        remoteLessons: List<CsLesson>,
        getId: (CsLesson) -> String
    ): List<CsLesson> {
        val map = LinkedHashMap<String, CsLesson>()
        for (lesson in offlineLessons) {
            map[getId(lesson)] = lesson
        }
        for (lesson in remoteLessons) {
            map[getId(lesson)] = lesson
        }
        return map.values.toList()
    }
}

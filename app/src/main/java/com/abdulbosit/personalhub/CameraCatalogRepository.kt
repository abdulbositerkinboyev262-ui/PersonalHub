package com.abdulbosit.personalhub

import android.content.Context
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class PublicCamera(
    val id: String,
    val city: String,
    val title: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val streamUrl: String
)

data class CameraPrefs(
    val pin: Set<String> = emptySet(),
    val fav: Set<String> = emptySet(),
    val bookmark: Set<String> = emptySet()
)

object CameraCatalogRepository {
    private const val PREFS_NAME = "personalhub_camera_catalog"
    private const val CATALOG_KEY = "remote_catalog"

    fun loadCatalog(context: Context): List<PublicCamera> {
        val appContext = context.applicationContext
        val cachedCatalog = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(CATALOG_KEY, null)
        val catalogJson = cachedCatalog ?: appContext.assets.open("cameras.json")
            .bufferedReader()
            .use { it.readText() }
        return parseCatalog(catalogJson)
    }

    fun fetchAndCacheRemote(context: Context, remoteUrl: String): List<PublicCamera> {
        require(remoteUrl.startsWith("https://", ignoreCase = true)) {
            "Camera catalog URL must use HTTPS"
        }
        val connection = URL(remoteUrl).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val catalog = parseCatalog(response)
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(CATALOG_KEY, response)
                .apply()
            return catalog
        } finally {
            connection.disconnect()
        }
    }

    fun searchCameras(cameras: List<PublicCamera>, query: String): List<PublicCamera> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) return cameras
        return cameras.filter { camera ->
            camera.city.contains(normalizedQuery, ignoreCase = true) ||
                camera.title.contains(normalizedQuery, ignoreCase = true) ||
                camera.address.contains(normalizedQuery, ignoreCase = true)
        }
    }

    fun loadPrefs(context: Context): CameraPrefs {
        val preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return CameraPrefs(
            pin = preferences.getStringSet("pin", emptySet())?.toSet().orEmpty(),
            fav = preferences.getStringSet("fav", emptySet())?.toSet().orEmpty(),
            bookmark = preferences.getStringSet("bookmark", emptySet())?.toSet().orEmpty()
        )
    }

    fun toggleFlag(context: Context, cameraId: String, flag: String): CameraPrefs {
        require(flag == "pin" || flag == "fav" || flag == "bookmark") {
            "Unsupported camera flag: $flag"
        }
        val preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = (preferences.getStringSet(flag, emptySet())?.toMutableSet() ?: mutableSetOf())
        if (!updated.add(cameraId)) updated.remove(cameraId)
        preferences.edit().putStringSet(flag, updated).apply()
        return loadPrefs(context)
    }

    private fun parseCatalog(raw: String): List<PublicCamera> {
        val array = JSONArray(raw)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            PublicCamera(
                id = item.getString("id"),
                city = item.getString("city"),
                title = item.getString("title"),
                address = item.getString("address"),
                lat = item.getDouble("lat"),
                lng = item.getDouble("lng"),
                streamUrl = item.getString("streamUrl")
            )
        }
    }
}

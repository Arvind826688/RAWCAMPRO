package com.raw.camera.settings

import org.json.JSONObject
import java.io.File

/**
 * Manages saving and restoring App Profiles (JSON).
 */
class SettingsProfileManager(
    private val profilesDir: File
) {

    data class Profile(
        val name: String,
        val iso: Int,
        val shutterSpeed: Long,
        val fps: Int,
        val resolution: String
    )

    fun saveProfile(profile: Profile) {
        if (!profilesDir.exists()) profilesDir.mkdirs()
        
        val json = JSONObject().apply {
            put("name", profile.name)
            put("iso", profile.iso)
            put("shutter", profile.shutterSpeed)
            put("fps", profile.fps)
            put("res", profile.resolution)
        }
        
        val file = File(profilesDir, "${profile.name}.json")
        file.writeText(json.toString(2))
    }

    fun loadProfile(name: String): Profile? {
        val file = File(profilesDir, "$name.json")
        if (!file.exists()) return null
        
        return try {
            val json = JSONObject(file.readText())
            Profile(
                name = json.getString("name"),
                iso = json.getInt("iso"),
                shutterSpeed = json.getLong("shutter"),
                fps = json.getInt("fps"),
                resolution = json.getString("res")
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun listProfiles(): List<String> {
        return profilesDir.listFiles()
            ?.filter { it.name.endsWith(".json") }
            ?.map { it.nameWithoutExtension }
            ?: emptyList()
    }
}

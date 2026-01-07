package com.raw.camera.storage

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NamingTemplateManager {
    
    private val dateFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
    private val timeFmt = SimpleDateFormat("HHmmss", Locale.US)

    enum class Template {
        SIMPLE, // C0001.mp4
        DATE_TIME, // 20250101_120000.mp4
        SCENE_TAKE // Scene1_Take1.mp4
    }

    var currentTemplate = Template.SIMPLE
    var sceneName = "Scene1"
    var takeNumber = 1
    var clipCounter = 1

    fun generateName(): String {
        return when (currentTemplate) {
            Template.SIMPLE -> "C%04d".format(clipCounter++)
            Template.DATE_TIME -> {
                val now = Date()
                "${dateFmt.format(now)}_${timeFmt.format(now)}"
            }
            Template.SCENE_TAKE -> "${sceneName}_Take$takeNumber"
        }.also {
            if (currentTemplate == Template.SCENE_TAKE) takeNumber++
        }
    }
}

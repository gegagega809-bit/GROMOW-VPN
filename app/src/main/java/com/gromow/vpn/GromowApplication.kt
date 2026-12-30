package com.gromow.vpn

import android.app.Application
import android.os.Build
import io.nekohasekai.libbox.SetupOptions
import io.nekohasekai.libbox.setup
import org.json.JSONObject

class GromowApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        val workingDirectory = getExternalFilesDir(null) ?: filesDir

        workingDirectory.mkdirs()
        filesDir.mkdirs()
        cacheDir.mkdirs()

        val options = SetupOptions(
            basePath = filesDir.absolutePath,
            workingPath = workingDirectory.absolutePath,
            tempPath = cacheDir.absolutePath,
            fixAndroidStack = false,
            commandServerListenPort = 0,
            commandServerSecret = "",
            logMaxLines = 3000,
            debug = BuildConfig.DEBUG,
            crashReportSource = "GROMOW VPN",
            appVersion = BuildConfig.VERSION_CODE.toString(),
            appMarketingVersion = BuildConfig.VERSION_NAME,
            oomKillerEnabled = false,
            oomKillerDisabled = false,
            oomMemoryLimit = 0L,
            powerReportEnabled = false,
            platformMetadata = JSONObject().apply {
                put("os", "Android ${Build.VERSION.RELEASE}")
                put("sdk", Build.VERSION.SDK_INT)
                put("manufacturer", Build.MANUFACTURER)
                put("model", Build.MODEL)
            }.toString()
        )

        setup(options)
    }
}

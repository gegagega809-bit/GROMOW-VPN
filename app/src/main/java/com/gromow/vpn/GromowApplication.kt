
package com.gromow.vpn

import android.app.Application

class GromowApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        filesDir.mkdirs()
        cacheDir.mkdirs()

        (getExternalFilesDir(null) ?: filesDir).mkdirs()
    }
}

package com.netflow.bandwidth

import android.app.Application
import android.content.Context

class NetFlowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    companion object {
        lateinit var instance: NetFlowApp
            private set
        val context: Context get() = instance.applicationContext
    }
}

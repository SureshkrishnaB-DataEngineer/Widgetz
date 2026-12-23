package com.widgetz.app

import android.app.Application
import com.widgetz.core.data.AppContainer
import com.widgetz.feature.widgets.glance.WidgetRefreshScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WidgetzApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.ensureSeeded()
            WidgetRefreshScheduler.schedule(this@WidgetzApp)
        }
    }
}

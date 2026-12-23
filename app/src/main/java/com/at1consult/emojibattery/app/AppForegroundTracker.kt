package com.at1consult.emojibattery.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Reports returns from the background, and whether the app itself sent the user to another app. */
class AppForegroundTracker : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private val _returns = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when the app returns from the background; not on a cold start or a rotation. */
    val returns: SharedFlow<Unit> = _returns.asSharedFlow()

    /** True from [markExternalLaunch] until an Activity of the app resumes, so still true in a process onStart. */
    var isExternalLaunch = false
        private set

    private var wasInBackground = false

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    /** Call right after opening another app, e.g. the system settings, so the return is not welcomed back. */
    fun markExternalLaunch() {
        isExternalLaunch = true
    }

    override fun onStop(owner: LifecycleOwner) {
        wasInBackground = true
    }

    override fun onStart(owner: LifecycleOwner) {
        if (!wasInBackground) return
        wasInBackground = false
        _returns.tryEmit(Unit)
    }

    override fun onActivityResumed(activity: Activity) {
        isExternalLaunch = false
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}

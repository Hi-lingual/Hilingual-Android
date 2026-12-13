package com.hilingual.devtools.inspector

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import androidx.compose.ui.platform.isDebugInspectorInfoEnabled
import com.hilingual.devtools.DevToolsActivity

internal object ComposableNameOverlay : Application.ActivityLifecycleCallbacks {

    private const val APP_PACKAGE_PREFIX = "com.hilingual."

    fun install(application: Application) {
        isDebugInspectorInfoEnabled = true
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (activity is DevToolsActivity || !activity.javaClass.name.startsWith(APP_PACKAGE_PREFIX)) return

        val contentView = activity.findViewById<ViewGroup>(android.R.id.content)
        val nameView = ComposableNameView(activity, contentView)
        activity.addContentView(
            nameView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START,
            ),
        )
        activity.window.callback = TouchObserver(activity.window.callback, nameView)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

    override fun onActivityStarted(activity: Activity) = Unit

    override fun onActivityResumed(activity: Activity) = Unit

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit

    private class TouchObserver(
        private val delegate: Window.Callback,
        private val nameView: ComposableNameView,
    ) : Window.Callback by delegate {
        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) nameView.onTouchDown(event.x, event.y)
            return delegate.dispatchTouchEvent(event)
        }
    }
}

package com.trozovka.pocketmobalert.play

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.trozovka.pocketmobalert.core.entitlement.EntitlementManager
import com.trozovka.pocketmobalert.core.entitlement.EntitlementManagerHolder

/**
 * Play Billing's launchBillingFlow needs a live Activity, but EntitlementManagerHolder only
 * hands PlayEntitlementManager an Application context. Tracking the current resumed Activity
 * via ActivityLifecycleCallbacks here (rather than modifying shared :core, which the
 * direct-download build also depends on) keeps this Play-specific concern inside this module.
 */
class PlayApplication : Application(), EntitlementManagerHolder {
    private var resumedActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                resumedActivity = activity
            }

            override fun onActivityPaused(activity: Activity) {
                if (resumedActivity === activity) resumedActivity = null
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    override val entitlementManager: EntitlementManager by lazy {
        PlayEntitlementManager(this) { resumedActivity }
    }
}

package com.powerscreen.wd

import android.content.Context
import com.powerscreen.wd.session.SessionSettings
import com.powerscreen.wd.session.SessionSettingsModule
import com.powerscreen.wd.session.SettingsIntent

/** Android-test access to the single settings seam; never writes preferences directly. */
internal object TestSettingsProbe {
    fun persisted(context: Context): SessionSettings =
        SessionSettingsModule.load(SessionPreferences(context)).projection()

    fun applyAndCommit(context: Context, intent: SettingsIntent) {
        val session = MiraxApp.instance.session
        session.handle(intent)
        session.commitSettings(SessionPreferences(context))
    }
}

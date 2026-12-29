package com.powerscreen.wd.host

import android.content.Context
import com.powerscreen.wd.BuildConfig
import com.powerscreen.wd.AdvertisingKeepAliveService
import com.powerscreen.wd.FloatingBallService
import com.powerscreen.wd.session.OverlayPermissionReport
import com.powerscreen.wd.session.PrivilegeReport
import com.powerscreen.wd.session.SessionSnapshot
import com.powerscreen.wd.session.WfdAdvertiseCommand
import com.powerscreen.wd.session.WfdOwner
import com.powerscreen.wd.session.WifiReport
import com.powerscreen.wd.tile.BroadcastTileService
import com.powerscreen.wd.wfd.SinkConnectionController
import com.powerscreen.wd.wfd.SinkProvisioningFence
import com.powerscreen.wd.wfd.SinkWmReadCoordinator
import com.powerscreen.wd.wfd.SinkWmReadScope
import com.powerscreen.wd.wfd.SinkWmSizeReader
import com.powerscreen.wd.wfd.WfdOwnerBridge
import com.powerscreen.wd.widget.BroadcastStatusWidget
import com.powerscreen.wd.wifi.WifiRadio

/** Production platform delegation; hardware objects are accessed only by method calls. */
/**
 Whether privileged helper socket and cached root observation stay enabled.
 Trial Shizuku-only builds opt out; production default keeps them enabled.
 */
internal fun helperPathsAllowed(trialShizukuOnly: Boolean = BuildConfig.TRIAL_SHIZUKU_ONLY): Boolean =
    !trialShizukuOnly

internal class AndroidSessionPlatform : SessionPlatform {
    override fun reportWifi(context: Context): WifiReport = WifiRadio.report(context)

    override fun syncWifi(context: Context, watch: Boolean) = WifiRadio.sync(context, watch)

    override fun promptWifi(context: Context) = WifiRadio.prompt(context)

    override fun probePrivilege(context: Context): PrivilegeReport = PrivilegeProbe.probe(context)

    override fun probePrivilegeFresh(context: Context): PrivilegeReport = PrivilegeProbe.probeFresh(context)

    override fun refreshHelper(onChanged: () -> Unit) = PrivilegeProbe.refreshHelperAsync(onChanged)

    override fun refreshRoot(context: Context, onChanged: () -> Unit) {
        //Trial must never start or replace the shared helper socket.
        if (!helperPathsAllowed()) return
        RootHelper.refreshAsync(context, onChanged)
    }

    override fun requestShizukuPermission(context: Context) = PrivilegeProbe.requestShizukuPermission(context)

    override fun syncOwner(context: Context, owner: WfdOwner) = WfdOwnerBridge.syncOwner(context, owner)

    override fun ownerRevision(owner: WfdOwner): Long? = WfdOwnerBridge.ownerRevision(owner)

    override fun syncAdvertise(context: Context, command: WfdAdvertiseCommand?): Boolean =
        WfdOwnerBridge.sync(context, command)

    override fun bringProjectionToFront(shouldLaunch: () -> Boolean) =
        WfdOwnerBridge.bringProjectionToFront(shouldLaunch)

    override fun provisioningFence(): SinkProvisioningFence = SinkConnectionController.provisioningFence()

    override fun requestWmReading(
        scope: SinkWmReadScope,
        deadlineMs: Long,
        displayId: Int?,
    ): SinkWmReadCoordinator.Request? = SinkWmSizeReader.request(scope, deadlineMs, displayId)

    override fun activeWmRequest(): SinkWmReadCoordinator.Request? = SinkWmSizeReader.activeRequest()

    override fun syncSink(context: Context, command: WfdAdvertiseCommand?) =
        SinkConnectionController.sync(context, command)

    override fun dropActiveConnection() = SinkConnectionController.dropActiveConnection()

    override fun reportOverlay(context: Context): OverlayPermissionReport = OverlayPermission.report(context)

    override fun requestOverlay(context: Context) = OverlayPermission.request(context)

    override fun openOverlaySettings(context: Context) = OverlayPermission.openSettings(context)

    override fun syncKeepAlive(context: Context, snapshot: SessionSnapshot) =
        AdvertisingKeepAliveService.sync(context, snapshot)

    override fun updateWidgets(context: Context, snapshot: SessionSnapshot) =
        BroadcastStatusWidget.updateAll(context, snapshot)

    override fun requestTileListening(context: Context) = BroadcastTileService.requestListening(context)

    override fun syncFloatingBall(context: Context, snapshot: SessionSnapshot) =
        FloatingBallService.sync(context, snapshot)
}

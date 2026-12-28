package com.routingapp.phonetest

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import android.provider.Settings

/** Follows the drive while Google Maps is on screen, then brings the app back on arrival. */
class RouteService : Service(), LocationListener {
    private lateinit var store: RouteStore
    private lateinit var notifications: NotificationManager
    private val detector = ArrivalDetector()
    private var target = -1
    private var fixes = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        store = RouteStore(this)
        notifications = getSystemService(NotificationManager::class.java)
        notifications.createNotificationChannel(
            NotificationChannel(DRIVING, "Driving", NotificationManager.IMPORTANCE_LOW))
        notifications.createNotificationChannel(
            NotificationChannel(ARRIVED, "Arrived at a stop", NotificationManager.IMPORTANCE_HIGH))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        target = store.nextIndex
        if (target < 0 || !hasLocation(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            startForeground(1, drivingNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } catch (e: Exception) {
            store.addLog("Tracking could not start: ${e.javaClass.simpleName}")
            stopSelf()
            return START_NOT_STICKY
        }
        if (intent == null) store.addLog("Android restarted tracking")
        notifications.cancel(2)
        detector.reset()
        fixes = 0
        listen()
        return START_STICKY
    }

    private fun listen() {
        val lm = getSystemService(LocationManager::class.java)
        lm.removeUpdates(this)
        val fused = Build.VERSION.SDK_INT >= 31 && lm.hasProvider(LocationManager.FUSED_PROVIDER)
        val provider = if (fused) LocationManager.FUSED_PROVIDER else LocationManager.GPS_PROVIDER
        try {
            lm.requestLocationUpdates(provider, 1_000L, 0f, this, Looper.getMainLooper())
            store.addLog("Tracking stop ${target + 1} ($provider)")
        } catch (e: Exception) {
            store.addLog("GPS failed: ${e.javaClass.simpleName}")
        }
    }

    override fun onLocationChanged(l: Location) {
        val stop = store.stops.getOrNull(target) ?: return
        val d = FloatArray(1)
        Location.distanceBetween(l.latitude, l.longitude, stop.lat, stop.lng, d)
        if (fixes++ % 30 == 0) {
            store.addLog("GPS: %.0f m away, %.1f m/s, +/-%.0f m".format(d[0], l.speed, l.accuracy))
        }
        if (detector.onFix(d[0], l.speed, l.accuracy, l.elapsedRealtimeNanos / 1_000_000)) {
            getSystemService(LocationManager::class.java).removeUpdates(this)
            arrive(stop)
        }
    }

    private fun arrive(stop: Stop) {
        store.arrived = true
        store.addLog("ARRIVED at stop ${target + 1}")
        // The backup in case Android refuses to let the app open itself.
        notifications.notify(2, Notification.Builder(this, ARRIVED)
            .setSmallIcon(R.drawable.ic_pin)
            .setContentTitle("Arrived: fill out report")
            .setContentText(stop.name)
            .setContentIntent(openApp(this, false))
            .setAutoCancel(true)
            .build())
        if (!Settings.canDrawOverlays(this)) {
            store.addLog("Cannot reopen: 'Display over other apps' is off")
            return
        }
        try {
            startActivity(Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra(MainActivity.AUTO, true))
            store.addLog("Asked Android to reopen the app")
        } catch (e: Exception) {
            store.addLog("Reopen failed: ${e.javaClass.simpleName}")
        }
    }

    private fun drivingNotification(): Notification =
        Notification.Builder(this, DRIVING)
            .setSmallIcon(R.drawable.ic_pin)
            .setContentTitle("Driving to stop ${target + 1}")
            .setContentText(store.stops[target].name)
            .setContentIntent(openApp(this, false))
            .addAction(Notification.Action.Builder(null, "I'm here", openApp(this, true)).build())
            .setOngoing(true)
            .build()

    override fun onProviderDisabled(provider: String) = store.addLog("Location was turned off")
    override fun onProviderEnabled(provider: String) = store.addLog("Location was turned on")
    @Deprecated("Called by Android 10") override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}

    override fun onDestroy() {
        getSystemService(LocationManager::class.java).removeUpdates(this)
        super.onDestroy()
    }

    companion object {
        private const val DRIVING = "driving"
        private const val ARRIVED = "arrived"

        fun hasLocation(c: Context) =
            c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        private fun openApp(c: Context, here: Boolean): PendingIntent =
            PendingIntent.getActivity(c, if (here) 1 else 0,
                Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra(MainActivity.HERE, here),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

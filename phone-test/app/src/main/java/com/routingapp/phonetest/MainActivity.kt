package com.routingapp.phonetest

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Typeface
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import kotlin.concurrent.thread

/** One screen that shows setup, the current drive, or the report, depending on saved state. */
class MainActivity : Activity() {
    private lateinit var store: RouteStore
    private lateinit var page: LinearLayout
    private var draftAddress = ""
    private var draftNote = ""

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        store = RouteStore(this)
        draftAddress = state?.getString("address") ?: ""
        draftNote = state?.getString("note") ?: ""
        val pad = (20 * resources.displayMetrics.density).toInt()
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        val scroll = ScrollView(this).apply { addView(page) }
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            scroll.setOnApplyWindowInsetsListener { v, insets ->
                val i = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                v.setPadding(i.left, i.top, i.right, i.bottom)
                WindowInsets.CONSUMED
            }
        }
        setContentView(scroll)
        if (state == null) handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putString("address", draftAddress)
        out.putString("note", draftNote)
    }

    override fun onResume() {
        super.onResume()
        if (store.arrived && intent.getBooleanExtra(AUTO, false)) {
            store.addLog("REOPENED: app is on screen")
            intent.removeExtra(AUTO)
        }
        draw()
    }

    private fun handle(i: Intent) {
        setIntent(i)
        if (i.getBooleanExtra(HERE, false) && store.driving) {
            i.removeExtra(HERE)
            markHere()
        }
    }

    private fun markHere() {
        if (store.arrived) return
        store.addLog("'I'm here' was tapped")
        store.arrived = true
        stopService(Intent(this, RouteService::class.java))
    }

    private fun draw() {
        page.removeAllViews()
        when {
            store.driving && store.arrived -> drawReport()
            store.driving -> drawDriving()
            else -> drawSetup()
        }
        if (store.log.isNotEmpty()) {
            title("Test log", 16f)
            button("Share log") {
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "${Build.MANUFACTURER} ${Build.MODEL}, " +
                        "Android ${Build.VERSION.RELEASE}\n${store.log}"), "Share log"))
            }
            text(store.log)
        }
    }

    private fun drawSetup() {
        val stops = store.stops
        title("Route Phone Test")
        title("1. Allow these", 18f)
        permission("Location (choose 'While using' and 'Precise')", RouteService.hasLocation(this)) {
            askOrSettings(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
        permission("Notifications", getSystemService(NotificationManager::class.java).areNotificationsEnabled()) {
            if (Build.VERSION.SDK_INT >= 33) askOrSettings(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            else appSettings()
        }
        permission("Display over other apps", Settings.canDrawOverlays(this)) {
            open(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        val battery = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)
        permission("Battery: Unrestricted (optional; try without it first)", battery) { appSettings() }

        title("2. Add 2 or 3 nearby stops", 18f)
        stops.forEachIndexed { i, s ->
            text("${i + 1}. ${s.name}${if (s.note != null) "\n    Report saved: ${s.note.ifBlank { "(no note)" }}" else ""}")
        }
        val address = EditText(this).apply {
            hint = "Street address, city, state"
            setText(draftAddress)
        }
        address.onChange { draftAddress = it }
        page.addView(address)
        button("Add stop") { addStop(address.text.toString().trim()) }

        title("3. Drive", 18f)
        if (store.nextIndex >= 0) button("Start route") { startRoute() }
        else text(if (stops.isEmpty()) "Add a stop first." else "All stops done. Tap Share log below.")
        if (stops.isNotEmpty() || store.log.isNotEmpty()) button("Clear everything") {
            store.clear()
            draw()
        }
    }

    private fun drawDriving() {
        val i = store.nextIndex
        title("Driving to stop ${i + 1}")
        text(store.stops[i].name)
        text("Drive there and park. This app should open by itself about 10 seconds after you stop.")
        button("Open Google Maps") { goToNext() }
        button("I'm here") {
            markHere()
            draw()
        }
        button("End route") { endRoute() }
    }

    private fun drawReport() {
        val i = store.nextIndex
        val stops = store.stops
        title("Report for stop ${i + 1}")
        text(stops[i].name)
        val note = EditText(this).apply {
            hint = "What did you do here?"
            minLines = 3
            setText(draftNote)
        }
        note.onChange { draftNote = it }
        page.addView(note)
        button(if (i < stops.lastIndex) "Save & go to next stop" else "Save & finish") {
            store.stops = stops.mapIndexed { n, s -> if (n == i) s.copy(note = note.text.toString().trim()) else s }
            store.arrived = false
            draftNote = ""
            store.addLog("Report ${i + 1} saved")
            getSystemService(NotificationManager::class.java).cancel(2)
            if (store.nextIndex >= 0) goToNext() else endRoute()
        }
    }

    private fun startRoute() {
        if (!RouteService.hasLocation(this)) return toast("Allow precise location first")
        store.driving = true
        store.arrived = false
        store.addLog("Route started; open-over-apps=${Settings.canDrawOverlays(this)}")
        goToNext()
    }

    /** Tracking has to start while this app is on screen, so it goes before opening Maps. */
    private fun goToNext() {
        val stop = store.stops[store.nextIndex]
        startForegroundService(Intent(this, RouteService::class.java))
        val uri = Uri.parse("google.navigation:q=${stop.lat},${stop.lng}&mode=d")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.apps.maps"))
            store.addLog("Opened Google Maps for stop ${store.nextIndex + 1}")
        } catch (e: ActivityNotFoundException) {
            store.addLog("Google Maps is not installed")
            toast("Google Maps is not installed")
        }
        draw()
    }

    private fun endRoute() {
        stopService(Intent(this, RouteService::class.java))
        store.driving = false
        store.arrived = false
        store.addLog("Route ended")
        draw()
    }

    private fun addStop(query: String) {
        if (query.isEmpty()) return
        // "lat,lng" also works, which helps when an address is not found.
        val nums = query.split(",").map { it.trim().toDoubleOrNull() }
        if (nums.size == 2 && nums[0] != null && nums[1] != null) {
            if (nums[0]!! in -90.0..90.0 && nums[1]!! in -180.0..180.0) saveStop(Stop(query, nums[0]!!, nums[1]!!))
            else toast("Those coordinates are not valid")
            return
        }
        if (!Geocoder.isPresent()) return toast("This phone can't look up addresses. Enter lat,lng instead.")
        toast("Looking up address...")
        thread {
            val result = runCatching {
                @Suppress("DEPRECATION") Geocoder(this, Locale.getDefault()).getFromLocationName(query, 1)
            }
            runOnUiThread {
                val hit = result.getOrNull()?.firstOrNull()
                when {
                    result.isFailure -> toast("Lookup failed. Check your signal and try again.")
                    hit == null -> toast("Address not found")
                    // Show what the phone actually found, so a wrong match is visible.
                    else -> saveStop(Stop(hit.getAddressLine(0) ?: query, hit.latitude, hit.longitude))
                }
            }
        }
    }

    private fun saveStop(s: Stop) {
        store.stops = store.stops + s
        draftAddress = ""
        if (!isDestroyed) draw()
    }

    // --- small view and settings helpers ---

    private fun askOrSettings(permissions: Array<String>) {
        val asked = getPreferences(MODE_PRIVATE)
        val key = permissions[0]
        // After a refusal Android stops showing the prompt, so send the user to Settings instead.
        if (asked.getBoolean(key, false) && !shouldShowRequestPermissionRationale(key)) return appSettings()
        asked.edit().putBoolean(key, true).apply()
        requestPermissions(permissions, 1)
    }

    override fun onRequestPermissionsResult(code: Int, p: Array<out String>, r: IntArray) = draw()

    private fun appSettings() =
        open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))

    private fun open(i: Intent) = try {
        startActivity(i)
    } catch (e: ActivityNotFoundException) {
        toast("Open this in your phone's Settings app")
    }

    private fun permission(name: String, ok: Boolean, onClick: () -> Unit) {
        if (ok) text("\u2713 $name") else button("Allow: $name", onClick)
    }

    private fun title(s: String, size: Float = 24f) = page.addView(TextView(this).apply {
        text = s
        textSize = size
        typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 28, 0, 8)
    })

    private fun text(s: String) = page.addView(TextView(this).apply {
        text = s
        textSize = 16f
        setPadding(0, 8, 0, 8)
    })

    private fun button(s: String, onClick: () -> Unit) = page.addView(Button(this).apply {
        text = s
        isAllCaps = false
        setOnClickListener { onClick() }
    })

    private fun EditText.onChange(f: (String) -> Unit) = addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) = f(s.toString())
    })

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()

    companion object {
        const val AUTO = "auto"
        const val HERE = "here"
    }
}

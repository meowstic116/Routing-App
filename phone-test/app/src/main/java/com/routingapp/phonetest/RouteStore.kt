package com.routingapp.phonetest

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Stop(val name: String, val lat: Double, val lng: Double, val note: String? = null)

/** Saved on the phone so the route survives the app being closed. */
class RouteStore(context: Context) {
    private val prefs = context.getSharedPreferences("route", Context.MODE_PRIVATE)

    var stops: List<Stop>
        get() {
            val a = JSONArray(prefs.getString("stops", "[]"))
            return (0 until a.length()).map {
                val o = a.getJSONObject(it)
                Stop(o.getString("name"), o.getDouble("lat"), o.getDouble("lng"),
                    if (o.has("note")) o.getString("note") else null)
            }
        }
        set(value) {
            val a = JSONArray()
            value.forEach { s ->
                a.put(JSONObject().put("name", s.name).put("lat", s.lat).put("lng", s.lng)
                    .apply { s.note?.let { put("note", it) } })
            }
            prefs.edit().putString("stops", a.toString()).apply()
        }

    /** First stop without a report, or -1 when all are done. */
    val nextIndex: Int get() = stops.indexOfFirst { it.note == null }

    var driving: Boolean
        get() = prefs.getBoolean("driving", false)
        set(v) = prefs.edit().putBoolean("driving", v).apply()

    /** True from arrival until the report is saved. */
    var arrived: Boolean
        get() = prefs.getBoolean("arrived", false)
        set(v) = prefs.edit().putBoolean("arrived", v).apply()

    val log: String get() = prefs.getString("log", "") ?: ""

    @Synchronized
    fun addLog(line: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        prefs.edit().putString("log", (log + "$time  $line\n").takeLast(20_000)).apply()
    }

    fun clear() = prefs.edit().clear().apply()
}

package com.nhom9.dtdd

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * ============================================================================
 * BỘ ĐỒNG BỘ DỮ LIỆU CLIENT - SERVER (REST API HTTP/JSON) - NHÀ TRỌ XANH
 * ============================================================================
 * Hỗ trợ đồng bộ 2 chiều theo thời gian thực giữa:
 *   - Nhiều điện thoại Android (Chủ trọ / Khách thuê / Mobile Admin)
 *   - Cổng quản trị Web Admin (admin/index.html)
 *
 * Kết nối với:
 *   1. Server Java tại chỗ (server/start_server.bat):
 *        - Android Emulator : http://10.0.2.2:8080/api/state
 *        - Điện thoại Wi-Fi : http://<IP-Laptop>:8080/api/state
 *   2. Hoặc Firebase Realtime Database REST URL:
 *        - https://<project-id>.firebaseio.com/nhatroxanh.json
 *
 * Cơ chế an toàn Offline-First: nếu chưa bật Server, App vẫn chạy bình thường
 * bằng dữ liệu cục bộ (SharedPreferences) mà không báo lỗi hay crash.
 * ============================================================================
 */
object CloudSyncManager {

    private const val PREF_SYNC = "nha_tro_xanh_sync_prefs"
    private const val KEY_SYNC_URL = "sync_url"
    private const val KEY_UPDATED_AT = "last_updated_at"
    private const val DEFAULT_SYNC_URL = "http://10.0.2.2:8080/api/state"
    private const val POLL_INTERVAL_MS = 3000L

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var isConnected: Boolean = false
        private set

    @Volatile
    private var lastParcelsJson: JSONArray? = null

    private var pollRunnable: Runnable? = null

    fun getSyncUrl(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREF_SYNC, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SYNC_URL, DEFAULT_SYNC_URL)?.trim().orEmpty().ifEmpty { DEFAULT_SYNC_URL }
    }

    fun setSyncUrl(context: Context, url: String) {
        val clean = url.trim().ifEmpty { DEFAULT_SYNC_URL }
        val prefs = context.applicationContext.getSharedPreferences(PREF_SYNC, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SYNC_URL, clean).apply()
    }

    private fun getLocalUpdatedAt(context: Context): Long {
        val prefs = context.applicationContext.getSharedPreferences(PREF_SYNC, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_UPDATED_AT, 0L)
    }

    private fun setLocalUpdatedAt(context: Context, ts: Long) {
        val prefs = context.applicationContext.getSharedPreferences(PREF_SYNC, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_UPDATED_AT, ts).apply()
    }

    /**
     * Đẩy toàn bộ trạng thái hiện tại lên Server (HTTP PUT JSON)
     */
    fun pushNow(context: Context, onComplete: ((Boolean) -> Unit)? = null) {
        val appCtx = context.applicationContext
        val now = System.currentTimeMillis()
        setLocalUpdatedAt(appCtx, now)
        val payload = buildFullStateJson(appCtx, now).toString()
        val urlStr = getSyncUrl(appCtx)

        executor.execute {
            val ok = httpPut(urlStr, payload)
            isConnected = ok
            if (onComplete != null) {
                mainHandler.post { onComplete(ok) }
            }
        }
    }

    /**
     * Kéo dữ liệu mới nhất từ Server về máy (HTTP GET JSON).
     * Nếu bản trên Server mới hơn (updatedAt lớn hơn), tự động cập nhật bộ nhớ App.
     */
    fun pullNow(
        context: Context,
        forceApply: Boolean = false,
        onFinished: ((changed: Boolean, connected: Boolean) -> Unit)? = null
    ) {
        val appCtx = context.applicationContext
        val urlStr = getSyncUrl(appCtx)

        executor.execute {
            val raw = httpGet(urlStr)
            if (raw == null) {
                isConnected = false
                if (onFinished != null) {
                    mainHandler.post { onFinished(false, false) }
                }
                return@execute
            }

            isConnected = true
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed == "null") {
                // Server mới bật chưa có dữ liệu -> đẩy bản gốc từ App lên
                val now = System.currentTimeMillis()
                setLocalUpdatedAt(appCtx, now)
                httpPut(urlStr, buildFullStateJson(appCtx, now).toString())
                if (onFinished != null) {
                    mainHandler.post { onFinished(false, true) }
                }
                return@execute
            }

            try {
                val remote = JSONObject(trimmed)
                val remoteUpdatedAt = remote.optLong("updatedAt", 0L)
                val localUpdatedAt = getLocalUpdatedAt(appCtx)

                if (forceApply || remoteUpdatedAt > localUpdatedAt) {
                    mainHandler.post {
                        applyFullStateJson(appCtx, remote)
                        setLocalUpdatedAt(appCtx, if (remoteUpdatedAt > 0L) remoteUpdatedAt else System.currentTimeMillis())
                        onFinished?.invoke(true, true)
                    }
                } else {
                    if (onFinished != null) {
                        mainHandler.post { onFinished(false, true) }
                    }
                }
            } catch (_: Exception) {
                if (onFinished != null) {
                    mainHandler.post { onFinished(false, true) }
                }
            }
        }
    }

    /**
     * Bật đồng bộ tự động mỗi 3 giây khi Activity đang hiển thị (gọi trong onResume)
     */
    fun startAutoSync(context: Context, onDataChanged: () -> Unit) {
        stopAutoSync()
        val appCtx = context.applicationContext
        val task = object : Runnable {
            override fun run() {
                pullNow(appCtx, forceApply = false) { changed, _ ->
                    if (changed) {
                        onDataChanged()
                    }
                }
                mainHandler.postDelayed(this, POLL_INTERVAL_MS)
            }
        }
        pollRunnable = task
        mainHandler.post(task)
    }

    /**
     * Dừng đồng bộ tự động khi rời màn hình (gọi trong onPause)
     */
    fun stopAutoSync() {
        pollRunnable?.let { mainHandler.removeCallbacks(it) }
        pollRunnable = null
    }

    /**
     * Hộp thoại cấu hình địa chỉ Server đồng bộ ngay trên App (dùng khi demo trên điện thoại thật)
     */
    fun showConfigDialog(activity: Activity, onSynced: (() -> Unit)? = null) {
        val density = activity.resources.displayMetrics.density
        fun dp(n: Int) = (n * density + 0.5f).toInt()

        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(14), dp(20), dp(6))
        }

        val statusTv = TextView(activity).apply {
            text = if (isConnected) {
                "Trạng thái: ● Đã kết nối Server (đồng bộ mỗi 3 giây)"
            } else {
                "Trạng thái: ○ Chưa kết nối (đang chạy chế độ Offline)"
            }
            textSize = 13f
            setPadding(0, 0, 0, dp(10))
        }
        container.addView(statusTv)

        val hintTv = TextView(activity).apply {
            text = "Chạy file server/start_server.bat trên máy tính:\n• Máy ảo Emulator: http://10.0.2.2:8080/api/state\n• Điện thoại cùng Wi-Fi: http://<IP-May-Tinh>:8080/api/state"
            textSize = 12f
            setPadding(0, 0, 0, dp(10))
        }
        container.addView(hintTv)

        val edtUrl = EditText(activity).apply {
            setText(getSyncUrl(activity))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            hint = "http://192.168.1.10:8080/api/state"
            textSize = 14f
        }
        container.addView(edtUrl)

        AlertDialog.Builder(activity)
            .setTitle("Cấu hình Server đồng bộ")
            .setView(container)
            .setPositiveButton("Lưu & Đồng bộ") { _, _ ->
                setSyncUrl(activity, edtUrl.text.toString())
                pullNow(activity, forceApply = true) { _, connected ->
                    val msg = if (connected) {
                        "✓ Đã kết nối & đồng bộ dữ liệu thành công!"
                    } else {
                        "Không kết nối được Server. Kiểm tra đã bật start_server.bat & chung Wi-Fi chưa."
                    }
                    Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
                    onSynced?.invoke()
                }
            }
            .setNeutralButton("Đẩy dữ liệu lên") { _, _ ->
                setSyncUrl(activity, edtUrl.text.toString())
                pushNow(activity) { ok ->
                    val msg = if (ok) "✓ Đã đẩy dữ liệu lên Server!" else "Không kết nối được Server."
                    Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                    onSynced?.invoke()
                }
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun buildFullStateJson(context: Context, timestamp: Long): JSONObject {
        MotelRepository.init(context)

        val settings = JSONObject().apply {
            put("electricPrice", MotelRepository.electricPrice)
            put("waterPrice", MotelRepository.waterPrice)
            put("serviceFee", MotelRepository.serviceFee)
            put("meterRecordedCount", MotelRepository.meterRecordedCount)
            put("bankName", "Vietcombank")
            put("bankAccount", "0123 456 789")
            put("bankHolder", "TRAN VAN MINH")
        }

        val root = JSONObject().apply {
            put("updatedAt", timestamp)
            put("settings", settings)
            put("rooms", MotelRepository.exportRoomsJson())
            put("maintenance", MotelRepository.exportMaintenanceJson())
        }
        lastParcelsJson?.let { root.put("parcels", it) }
        return root
    }

    private fun applyFullStateJson(context: Context, remote: JSONObject) {
        remote.optJSONArray("parcels")?.let { lastParcelsJson = it }

        val settings = remote.optJSONObject("settings")
        if (settings != null) {
            MotelRepository.electricPrice = settings.optLong("electricPrice", MotelRepository.electricPrice)
            MotelRepository.waterPrice = settings.optLong("waterPrice", MotelRepository.waterPrice)
            MotelRepository.serviceFee = settings.optLong("serviceFee", MotelRepository.serviceFee)
            MotelRepository.meterRecordedCount = settings.optInt("meterRecordedCount", MotelRepository.meterRecordedCount)
        }

        remote.optJSONArray("rooms")?.let { roomsArr ->
            MotelRepository.importRoomsJson(roomsArr)
        }
        remote.optJSONArray("maintenance")?.let { maintArr ->
            MotelRepository.importMaintenanceJson(maintArr)
        }
        MotelRepository.saveLocalOnly(context)
    }

    private fun httpGet(urlStr: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2500
                readTimeout = 2500
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun httpPut(urlStr: String, body: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "PUT"
                connectTimeout = 2500
                readTimeout = 2500
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body)
                writer.flush()
            }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }
}

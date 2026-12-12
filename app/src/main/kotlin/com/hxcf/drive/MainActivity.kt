package com.hxcf.drive

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.content.ContentValues
import android.content.Intent
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.Executors as JavaExecutors
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.RadioButton
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material3.Checkbox
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

data class Node(val name: String, val kind: String, val size: Long, val updatedAt: Long,
                val path: String = "", val id: String = "", val expiresAt: Long = 0L,
                val deletedAt: Long = 0L, val createdAt: Long = 0L)
data class ServerProfile(val id: String, var name: String, var url: String, var password: String)
data class Transfer(val id: Long, val name: String, val kind: String,
                    val done: Long, val total: Long, val state: String,
                    val localUri: String = "", val speed: Long = 0L,
                    val remotePath: String = "")
data class ShareItem(val id: String, val name: String, val hasPassword: Boolean,
                     val expiresAt: Long, val disabled: Boolean, val downloads: Long,
                     val createdAt: Long = 0L, val path: String = "",
                     val maxDownloads: Long = 0L, val remark: String = "")
private data class TextPrompt(val title: String, val initial: String, val action: (String) -> Unit)

@Composable
private fun TGpanTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(
        colorScheme = scheme,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp)
        ),
        content = content
    )
}

class MainActivity : ComponentActivity() {

    private val executor = Executors.newFixedThreadPool(4)
    @Volatile private var base = ""
    @Volatile private var token = ""
    @Volatile private var busyFlag = false
    private var pendingDownload: Node? = null

    private val servers = mutableStateListOf<ServerProfile>()
    private var activeId by mutableStateOf("")
    private var tab by mutableStateOf(0) // 0 files, 1 settings
    private var curPath by mutableStateOf("/")
    private var items by mutableStateOf<List<Node>>(emptyList())
    private var statusText by mutableStateOf("")
    private var progress by mutableStateOf<Float?>(null)
    private var loading by mutableStateOf(false)
    private val transfers = mutableStateListOf<Transfer>()
    private var transferTab by mutableStateOf(0)
    private var nextTransferId = 1L
    private var dlEngine by mutableStateOf("builtin") // builtin | gopeed
    private var dlMultiThread by mutableStateOf(true)
    private var dlThreads by mutableStateOf(16)
    private var keepAlive by mutableStateOf(false)
    private var starredPaths by mutableStateOf<Set<String>>(emptySet())
    private var favorites by mutableStateOf<List<Node>>(emptyList())
    private var shares by mutableStateOf<List<ShareItem>>(emptyList())
    private var usedBytes by mutableStateOf<Long?>(null)
    private var usedFiles by mutableStateOf(0)
    private var usedDirs by mutableStateOf(0)
    private var countingTree by mutableStateOf(false)
    private var usageSnapshotAt by mutableStateOf(0L)
    private var showTrash by mutableStateOf(false)
    private var trashItems by mutableStateOf<List<Node>>(emptyList())
    private var trashLoading by mutableStateOf(false)
    private var searchOpen by mutableStateOf(false)
    private var searchQuery by mutableStateOf("")
    private var searchResults by mutableStateOf<List<Node>?>(null)
    private var searching by mutableStateOf(false)
    private var favRefreshing by mutableStateOf(false)
    private var shareRefreshing by mutableStateOf(false)
    private val pausedTasks = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>()
    private val cancelledTasks = java.util.concurrent.ConcurrentHashMap.newKeySet<Long>()
    private var fileSelection by mutableStateOf<Set<String>>(emptySet())
    private var batchDeleteTargets by mutableStateOf<List<Node>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        loadServers()
        val dlPrefs = getSharedPreferences("tgpan", Context.MODE_PRIVATE)
        dlEngine = dlPrefs.getString("dl_engine", "builtin") ?: "builtin"
        dlMultiThread = dlPrefs.getBoolean("dl_multithread", true)
        dlThreads = dlPrefs.getInt("dl_threads", 16).coerceIn(1, 512)
        keepAlive = dlPrefs.getBoolean("keep_alive", false)
        if (keepAlive) startKeepAlive()
        if (token.isEmpty()) tab = 4
        setContent { TGpanTheme { App() } }
        if (token.isNotEmpty()) connect()
    }

    // ---------- server profiles (same storage keys as v2) ----------
    private fun newId(): String = System.currentTimeMillis().toString() + "-" + (0..9999).random()

    private fun loadServers() {
        val prefs = getSharedPreferences("tgpan", Context.MODE_PRIVATE)
        val raw = prefs.getString("servers", null)
        servers.clear()
        if (raw != null) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    servers.add(ServerProfile(o.optString("id"), o.optString("name"),
                        o.optString("url"), o.optString("password")))
                }
            } catch (e: Exception) { servers.clear() }
        }
        activeId = prefs.getString("active_id", "") ?: ""
        if (servers.isEmpty()) {
            // 只迁移老版本遗留下来的配置，新装用户保持空白，不预置任何服务端
            val legacyUrl = prefs.getString("server", null)
            val legacyPass = prefs.getString("token", "") ?: ""
            if (!legacyUrl.isNullOrBlank()) {
                val p = ServerProfile(newId(), "我的网盘", legacyUrl, legacyPass)
                servers.add(p)
                activeId = p.id
                saveServers()
            }
        }
        if (servers.isNotEmpty() && servers.none { it.id == activeId }) activeId = servers.first().id
        applyActive()
    }

    private fun startKeepAlive(text: String = "后台运行中，上传下载不会被系统杀掉") {
        val intent = Intent(this, TransferService::class.java).putExtra("text", text)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent)
        else startService(intent)
    }
    private fun stopKeepAlive() {
        stopService(Intent(this, TransferService::class.java))
    }
    private fun saveDlSettings() {
        getSharedPreferences("tgpan", Context.MODE_PRIVATE).edit()
            .putString("dl_engine", dlEngine)
            .putBoolean("dl_multithread", dlMultiThread)
            .putInt("dl_threads", dlThreads)
            .putBoolean("keep_alive", keepAlive)
            .apply()
    }
    private fun saveServers() {
        val arr = JSONArray()
        for (s in servers) arr.put(JSONObject()
            .put("id", s.id).put("name", s.name).put("url", s.url).put("password", s.password))
        getSharedPreferences("tgpan", Context.MODE_PRIVATE).edit()
            .putString("servers", arr.toString())
            .putString("active_id", activeId)
            .apply()
    }

    private fun active(): ServerProfile? = servers.firstOrNull { it.id == activeId }

    private fun applyActive() {
        val a = active()
        base = a?.url?.trimEnd('/') ?: ""
        token = a?.password ?: ""
    }

    // ---------- helpers ----------
    private fun joinPath(dir: String, name: String) = if (dir == "/") "/$name" else "$dir/$name"
    private fun parentPath(p: String): String {
        if (p == "/") return "/"
        val i = p.lastIndexOf('/')
        return if (i <= 0) "/" else p.substring(0, i)
    }
    private fun humanSize(n: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var f = n.toDouble(); var i = 0
        while (f >= 1024 && i < units.size - 1) { f /= 1024; i++ }
        return if (i == 0) "$n B" else String.format(Locale.US, "%.1f %s", f, units[i])
    }
    private fun fmtDate(ts: Long): String =
        if (ts <= 0) "" else SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
    private fun ui(block: () -> Unit) { runOnUiThread(block) }
    private fun toast(s: String) { ui { Toast.makeText(this, s, Toast.LENGTH_LONG).show() } }
    private fun updateStatus(s: String) { ui { statusText = s } }
    private fun addTransfer(name: String, kind: String, total: Long, remotePath: String = ""): Long {
        val id = nextTransferId++
        ui { transfers.add(0, Transfer(id, name, kind, 0, total, "进行中", remotePath = remotePath)) }
        return id
    }
    @Volatile private var lastProgressUi = 0L
    @Volatile private var lastTransferUi = 0L
    private fun updateTransfer(id: Long, done: Long, total: Long, state: String? = null,
                               speed: Long = -1L) {
        val now = System.currentTimeMillis()
        if (state == null && done < total && now - lastTransferUi < 250) return
        lastTransferUi = now
        ui {
            val i = transfers.indexOfFirst { it.id == id }
            if (i >= 0) transfers[i] = transfers[i].copy(
                done = if (state == "失败") transfers[i].done else done,
                total = if (total > 0) total else transfers[i].total,
                state = state ?: transfers[i].state,
                speed = if (state == "已完成" || state == "失败") 0L
                        else if (speed >= 0) speed else transfers[i].speed)
        }
    }
    private fun setProgress(done: Long, total: Long, label: String) {
        val now = System.currentTimeMillis()
        if (done < total && now - lastProgressUi < 250) return
        lastProgressUi = now
        ui {
        progress = if (total > 0) done.toFloat() / total else null
        statusText = "$label ${humanSize(done)} / ${humanSize(total)}"
        } }
    private fun fail(e: Exception) { updateStatus("出错: ${e.message}"); toast("出错: ${e.message}") }
    private fun requireServer(): Boolean {
        if (token.isEmpty() || base.isEmpty()) {
            toast("先在设置里添加服务端并填好密钥"); ui { tab = 4 }; return false
        }
        return true
    }

    // ---------- HTTP ----------
    private fun openConn(method: String, path: String): HttpURLConnection {
        val conn = URL(base + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.setRequestProperty("Authorization", "Bearer $token")
        conn.setRequestProperty("User-Agent", "tgpan-android/3.0")
        conn.connectTimeout = 30_000
        conn.readTimeout = 300_000
        return conn
    }
    private fun readAll(input: InputStream): String {
        val out = ByteArrayOutputStream(); val buf = ByteArray(64 * 1024)
        while (true) { val n = input.read(buf); if (n < 0) break; out.write(buf, 0, n) }
        return out.toString("UTF-8")
    }
    private fun checkResponse(conn: HttpURLConnection): String {
        val code = conn.responseCode
        val body = try {
            readAll(if (code < 400) conn.inputStream else (conn.errorStream ?: conn.inputStream))
        } catch (e: Exception) { "" }
        if (code >= 300) {
            val msg = try { JSONObject(body).optString("error") } catch (e: Exception) { "" }
            throw IOException(if (msg.isNotEmpty()) "$msg (HTTP $code)" else "HTTP $code: ${body.trim().take(200)}")
        }
        return body
    }
    private fun jsonReq(method: String, path: String, body: JSONObject? = null): JSONObject {
        val conn = openConn(method, path)
        if (body != null) {
            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setFixedLengthStreamingMode(bytes.size)
            conn.outputStream.use { it.write(bytes) }
        }
        val text = checkResponse(conn)
        return if (text.isBlank()) JSONObject() else JSONObject(text)
    }
    private fun listDir(path: String): List<Node> {
        val out = jsonReq("GET", "/api/v1/fs/list?path=" + URLEncoder.encode(path, "UTF-8"))
        val children = out.optJSONArray("children") ?: JSONArray()
        val nodes = mutableListOf<Node>()
        for (i in 0 until children.length()) {
            val o = children.getJSONObject(i)
            nodes.add(Node(o.optString("name"), o.optString("kind"), o.optLong("size"),
                o.optLong("updatedAt"), joinPath(path, o.optString("name")),
                o.optString("id"), o.optLong("expiresAt")))
        }
        return nodes.sortedWith(compareBy<Node> { if (it.kind == "dir") 0 else 1 }.thenBy { it.name.lowercase() })
    }

    // ---------- actions ----------
    private fun nodePath(n: Node): String = if (n.path.isNotEmpty()) n.path else joinPath(curPath, n.name)
    private fun fetchStars() {
        executor.execute {
            try {
                val out = jsonReq("GET", "/api/v1/fs/stars")
                val arr = out.optJSONArray("items") ?: JSONArray()
                val list = mutableListOf<Node>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(Node(o.optString("name"), o.optString("kind"),
                        o.optLong("size"), o.optLong("updatedAt"), o.optString("path"),
                        o.optString("id"), o.optLong("expiresAt")))
                }
                ui { favorites = list; starredPaths = list.map { it.path }.toSet(); favRefreshing = false }
            } catch (e: Exception) { ui { favRefreshing = false } }
        }
    }
    private fun toggleStar(n: Node) = setStar(listOf(n), nodePath(n) !in starredPaths)
    private fun setStar(nodes: List<Node>, on: Boolean) {
        if (nodes.isEmpty()) return
        executor.execute {
            try {
                nodes.forEach {
                    jsonReq("POST", "/api/v1/fs/star",
                        JSONObject().put("path", nodePath(it)).put("on", on))
                }
                ui { toast(if (on) "已收藏 ${nodes.size} 项" else "已取消收藏 ${nodes.size} 项") }
                fetchStars()
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun createShare(n: Node, password: String, days: Int, maxDl: Int = 0) {
        executor.execute {
            try {
                val body = JSONObject().put("path", nodePath(n))
                if (password.isNotEmpty()) body.put("password", password)
                if (days > 0) body.put("expiresIn", days * 86400)
            if (maxDl > 0) body.put("maxDownloads", maxDl)
                val out = jsonReq("POST", "/api/v1/shares", body)
                val url = out.getString("url")
                ui {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("分享链接", url))
                    toast("分享链接已复制")
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, url)
                    }
                    startActivity(Intent.createChooser(send, "分享"))
                }
                fetchShares()
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun fetchShares() {
        executor.execute {
            try {
                val out = jsonReq("GET", "/api/v1/shares")
                val arr = out.optJSONArray("items") ?: JSONArray()
                val list = mutableListOf<ShareItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(ShareItem(o.optString("id"), o.optString("name"),
                        o.optInt("has_password") == 1, o.optLong("expires_at"),
                        o.optInt("disabled") == 1, o.optLong("downloads"),
                        o.optLong("created_at"), o.optString("path"),
                        o.optLong("max_downloads"), o.optString("remark")))
                }
                ui { shares = list; shareRefreshing = false }
            } catch (e: Exception) { ui { shareRefreshing = false } }
        }
    }
    private fun deleteShare(item: ShareItem) {
        executor.execute {
            try {
                jsonReq("DELETE", "/api/v1/shares/" + item.id)
                ui { toast("分享已删除") }
                fetchShares()
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun fetchUsage() {
        executor.execute {
            // stats 是每 6 小时维护任务算的快照，先触发一次重算再查
            try { jsonReq("POST", "/api/v1/admin/maintenance", JSONObject()) } catch (e: Exception) { }
            var done = false
            try {
                val out = jsonReq("GET", "/api/v1/admin/stats")
                var f = 0; var d = 0
                val arr = out.optJSONArray("nodes")
                if (arr != null) for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    when (o.optString("kind")) {
                        "file" -> f += o.optInt("n")
                        "dir" -> d += o.optInt("n")
                    }
                }
                val bytes = out.optJSONObject("blobs")?.optLong("bytes") ?: 0L
                val at = out.optLong("snapshotAt", 0L)
                ui {
                    usedBytes = bytes
                    usedFiles = f; usedDirs = d
                    usageSnapshotAt = at
                    countingTree = false
                }
                done = true
            } catch (e: Exception) { }

            if (!done) {
                // 兜底：客户端遍历整棵树
                ui { countingTree = true }
                var files = 0; var dirs = 0; var bytes = 0L
                try {
                    val stack = ArrayDeque<String>()
                    stack.add("/")
                    val deadline = System.currentTimeMillis() + 60_000
                    while (stack.isNotEmpty() &&
                           System.currentTimeMillis() < deadline &&
                           files + dirs < 200_000) {
                        val dir = stack.removeLast()
                        val list = try { listDir(dir) } catch (e: Exception) { continue }
                        for (n in list) {
                            if (n.kind == "dir") { dirs++; stack.add(n.path) }
                            else { files++; if (n.size > 0) bytes += n.size }
                        }
                        ui { usedFiles = files; usedDirs = dirs; usedBytes = bytes }
                    }
                } finally {
                    ui { countingTree = false; usageSnapshotAt = 0L }
                }
            }
        }
    }

    // ---------- 回收站 / 搜索 ----------
    private fun fetchTrash() {
        ui { trashLoading = true }
        executor.execute {
            try {
                val out = jsonReq("GET", "/api/v1/fs/trash")
                val arr = out.optJSONArray("items") ?: JSONArray()
                val list = mutableListOf<Node>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(Node(o.optString("name"), o.optString("kind"), o.optLong("size"),
                        o.optLong("updatedAt"), o.optString("path"), o.optString("id"),
                        o.optLong("expiresAt"), o.optLong("deletedAt")))
                }
                ui { trashItems = list; trashLoading = false }
            } catch (e: Exception) { ui { trashLoading = false }; fail(e) }
        }
    }

    private fun restoreTrash(targets: List<Node>) {
        if (targets.isEmpty()) return
        executor.execute {
            try {
                targets.forEach { n ->
                    val body = JSONObject()
                    if (n.id.isNotEmpty()) body.put("id", n.id) else body.put("path", n.path)
                    jsonReq("POST", "/api/v1/fs/restore", body)
                }
                ui { toast("已恢复 ${targets.size} 项") }
                fetchTrash(); refresh()
            } catch (e: Exception) { fail(e) }
        }
    }

    private fun purgeTrash(targets: List<Node>) {
        if (targets.isEmpty()) return
        executor.execute {
            try {
                targets.forEach { n -> jsonReq("POST", "/api/v1/fs/purge", JSONObject().put("id", n.id)) }
                ui { toast("已彻底删除 ${targets.size} 项") }
                fetchTrash()
            } catch (e: Exception) { fail(e) }
        }
    }

    private fun emptyTrash() {
        executor.execute {
            try {
                jsonReq("POST", "/api/v1/fs/trash/empty", JSONObject())
                ui { toast("回收站已清空") }
                fetchTrash()
            } catch (e: Exception) { fail(e) }
        }
    }

    private fun runSearch(q: String, dir: String) {
        executor.execute {
            try {
                val out = jsonReq("GET", "/api/v1/fs/search?q=" + URLEncoder.encode(q, "UTF-8") +
                    "&dir=" + URLEncoder.encode(dir, "UTF-8") + "&limit=100")
                val arr = out.optJSONArray("items") ?: JSONArray()
                val list = mutableListOf<Node>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(Node(o.optString("name"), o.optString("kind"), o.optLong("size"),
                        o.optLong("updatedAt"), o.optString("path"), o.optString("id"),
                        o.optLong("expiresAt")))
                }
                ui { searchResults = list; searching = false }
            } catch (e: Exception) {
                ui { searching = false; toast("搜索失败: ${e.message}") }
            }
        }
    }

    private fun showNodes(nodes: List<Node>) { ui {
        items = nodes; loading = false; progress = null
        statusText = "共 ${nodes.size} 项"
    } }
    private fun connect() {
        if (!requireServer()) return
        curPath = "/"; loading = true; updateStatus("连接中…")
        fetchStars()
        executor.execute {
            try { showNodes(listDir("/")) }
            catch (e: Exception) { ui { loading = false }; fail(IOException("连接失败: ${e.message}")) }
        }
    }
    private fun refresh() {
        if (!requireServer()) return
        loading = true
        executor.execute {
            try { showNodes(listDir(curPath)) }
            catch (e: Exception) { ui { loading = false }; fail(e) }
        }
    }
    private fun openDir(n: Node) { curPath = nodePath(n); refresh() }
    private fun goUp() { if (curPath != "/") { curPath = parentPath(curPath); refresh() } }

    private fun mkdir(name: String) {
        executor.execute {
            try {
                jsonReq("POST", "/api/v1/fs/mkdir", JSONObject().put("path", joinPath(curPath, name)))
                showNodes(listDir(curPath))
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun rename(n: Node, newName: String) {
        executor.execute {
            try {
                jsonReq("POST", "/api/v1/fs/move", JSONObject()
                    .put("path", nodePath(n)).put("toPath", parentPath(nodePath(n))).put("name", newName))
                showNodes(listDir(curPath))
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun deleteNode(n: Node) {
        executor.execute {
            try {
                jsonReq("POST", "/api/v1/fs/delete", JSONObject().put("path", nodePath(n)))
                showNodes(listDir(curPath))
            } catch (e: Exception) { fail(e) }
        }
    }
    private fun copyLink(n: Node) {
        executor.execute {
            try {
                val out = jsonReq("POST", "/api/v1/fs/link", JSONObject().put("path", nodePath(n)))
                val url = out.getString("url")
                ui {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("直链", url))
                    statusText = "直链已复制到剪贴板"
                }
            } catch (e: Exception) { fail(e) }
        }
    }

    // ---------- upload ----------
    private fun queryNameSize(uri: Uri): Pair<String, Long> {
        var name = "file"; var size = -1L
        contentResolver.query(uri, null, null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val si = c.getColumnIndex(OpenableColumns.SIZE)
                if (ni >= 0 && !c.isNull(ni)) name = c.getString(ni)
                if (si >= 0 && !c.isNull(si)) size = c.getLong(si)
            }
        }
        return name to size
    }

    private fun uploadOne(uri: Uri, remoteDir: String, taskId: Long = -1) {
        var (name, size) = queryNameSize(uri)
        val mime = contentResolver.getType(uri) ?: "application/octet-stream"
        val digest = MessageDigest.getInstance("SHA-256")
        var counted = 0L
        var hashTick = System.currentTimeMillis()
        var hashLast = 0L
        updateTransfer(taskId, 0, if (size > 0) size else 0, "校验中", 0)
        // 只读一次源文件：边算 SHA-256 边缓存到临时文件，分片阶段直接读本地缓存
        val tmp = File.createTempFile("tgpan-up-", ".bin", cacheDir)
        try {
            val input1 = contentResolver.openInputStream(uri) ?: throw IOException("打不开文件 $name")
            input1.use { input ->
                FileOutputStream(tmp).use { out ->
                    val buf = ByteArray(256 * 1024)
                    while (true) {
                        val n = input.read(buf); if (n < 0) break
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                        counted += n
                        val now = System.currentTimeMillis()
                        if (now - hashTick >= 300) {
                            val spd = (counted - hashLast) * 1000L / ((now - hashTick).coerceAtLeast(1))
                            hashLast = counted; hashTick = now
                            val tot = if (size > 0) size else counted
                            setProgress(counted, tot, "校验 $name")
                            updateTransfer(taskId, counted, tot, "校验中", spd)
                        }
                    }
                    out.flush()
                }
            }
            if (size < 0) size = counted
            updateTransfer(taskId, counted, size, "校验中", 0)
            val sha = digest.digest().joinToString("") { "%02x".format(it) }
            val init = jsonReq("POST", "/api/v1/uploads", JSONObject()
                .put("path", remoteDir).put("name", name).put("size", size)
                .put("mime", mime).put("sha256", sha))
            if (init.optBoolean("done")) {
                setProgress(size, size, "秒传 $name"); updateTransfer(taskId, size, size, "已完成"); return
            }
            val ticket = init.getString("ticket")
            val chunkSize = init.getLong("chunkSize")
            val chunkCount = init.getInt("chunkCount")
            val receipts = mutableListOf<String>()
            val folds = mutableListOf<String>()
            fun flushFold() {
                if (receipts.isEmpty()) return
                val out = jsonReq("POST", "/api/v1/uploads/fold", JSONObject()
                    .put("ticket", ticket).put("receipts", JSONArray(receipts)))
                folds.add(out.getString("fold")); receipts.clear()
            }
            FileInputStream(tmp).use { input ->
                var sent = 0L
                for (i in 0 until chunkCount) {
                    while (pausedTasks.contains(taskId)) {
                        if (cancelledTasks.contains(taskId)) throw IOException("已取消")
                        Thread.sleep(300)
                    }
                    if (cancelledTasks.contains(taskId)) throw IOException("已取消")
                    val want = minOf(chunkSize, size - sent).coerceAtLeast(0L).toInt()
                    val chunk = ByteArray(want); var off = 0
                    while (off < want) {
                        val n = input.read(chunk, off, want - off)
                        if (n < 0) throw IOException("文件读取中断: $name")
                        off += n
                    }
                    receipts.add(putChunk(ticket, i, chunk, sent, size, name, taskId))
                    sent += want
                    if (receipts.size >= 256) flushFold()
                }
            }
            val body = JSONObject().put("ticket", ticket).put("receipts", JSONArray(receipts))
            if (folds.isNotEmpty()) body.put("folds", JSONArray(folds))
            jsonReq("POST", "/api/v1/uploads/commit", body)
        } finally {
            try { tmp.delete() } catch (e: Exception) { }
        }
    }

    private fun putChunk(
        ticket: String, index: Int, chunk: ByteArray,
        baseSent: Long, total: Long, fname: String, taskId: Long
    ): String {
        var ioRetries = 0
        while (true) {
            try {
                val path = "/api/v1/uploads/chunk?i=$index&ticket=" + URLEncoder.encode(ticket, "UTF-8")
                val conn = openConn("PUT", path)
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/octet-stream")
                conn.setFixedLengthStreamingMode(chunk.size)
                conn.outputStream.use { os ->
                    var off = 0
                    var tick = System.currentTimeMillis()
                    var lastOff = 0L
                    var spd = 0.0
                    val slice = 64 * 1024
                    while (off < chunk.size) {
                        val n = minOf(slice, chunk.size - off)
                        os.write(chunk, off, n)
                        off += n
                        val now = System.currentTimeMillis()
                        if (now - tick >= 500) {
                            val inst = (off - lastOff) * 1000.0 / (now - tick)
                            spd = if (spd <= 0.0) inst else spd * 0.6 + inst * 0.4
                            lastOff = off.toLong(); tick = now
                            setProgress(baseSent + off, total, "上传 $fname")
                            updateTransfer(taskId, baseSent + off, total, "上传中", spd.toLong())
                        }
                    }
                    os.flush()
                    setProgress(baseSent + chunk.size, total, "上传 $fname")
                    updateTransfer(taskId, baseSent + chunk.size, total, "上传中", spd.toLong())
                }
                val code = conn.responseCode
                if (code == 429 || code == 503) {
                    val wait = conn.getHeaderField("Retry-After")?.toLongOrNull() ?: 3L
                    try { readAll(conn.errorStream ?: conn.inputStream) } catch (e: Exception) {}
                    Thread.sleep(minOf(wait, 60L) * 1000)
                    continue
                }
                return JSONObject(checkResponse(conn)).getString("receipt")
            } catch (e: IOException) {
                if (e.message?.contains("HTTP") == true) throw e
                if (++ioRetries > 3) throw e
                Thread.sleep(2000L * ioRetries)
            }
        }
    }

    // ---------- download ----------
    private fun downloadOne(n: Node, dest: Uri, remoteDir: String, taskId: Long = -1) {
        val out = jsonReq("POST", "/api/v1/fs/link", JSONObject().put("path", joinPath(remoteDir, n.name)))
        val url = out.getString("url")
        val total = n.size
        val output = contentResolver.openOutputStream(dest, "wt") ?: throw IOException("无法写入所选位置")
        output.use { os ->
            var done = 0L; var noProgress = 0
            var dlTick = System.currentTimeMillis(); var dlLast = 0L; var dlSpeed = 0L
            while (done < total || (total == 0L && done == 0L)) {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.setRequestProperty("User-Agent", "tgpan-android/3.0")
                conn.setRequestProperty("Range", "bytes=$done-")
                conn.connectTimeout = 30_000; conn.readTimeout = 300_000
                val code = conn.responseCode
                if (code != 200 && code != 206) throw IOException("下载失败 HTTP $code")
                if (code == 200 && done > 0) throw IOException("服务端不支持续传，下载中断，请重试")
                var got = 0L
                conn.inputStream.use { input ->
                    val buf = ByteArray(256 * 1024)
                    while (true) {
                        val r = input.read(buf); if (r < 0) break
                        os.write(buf, 0, r); got += r
                        val now = System.currentTimeMillis()
                        if (now - dlTick >= 300) {
                            dlSpeed = (got - dlLast) * 1000L / ((now - dlTick).coerceAtLeast(1))
                            dlLast = got; dlTick = now
                        }
                        if (total > 0) {
                            setProgress(done + got, total, "下载 ${n.name}")
                            updateTransfer(taskId, done + got, total, "下载中", dlSpeed)
                        }
                    }
                }
                done += got
                if (total == 0L) break
                if (got == 0L) {
                    if (++noProgress > 3) throw IOException("下载无进展，已中断")
                    Thread.sleep(2000)
                } else noProgress = 0
            }
            if (total > 0 && done < total) throw IOException("下载不完整: $done / $total")
        }
    }


    private fun startDownload(n: Node) = startDownloads(listOf(n))
    private fun startDownloads(nodes: List<Node>) {
        val files = nodes.filter { it.kind != "dir" }
        if (files.isEmpty()) { toast("没有可下载的文件"); return }
        if (busyFlag) { toast("正在传输中，等当前任务完成"); return }
        val taskIds = files.map { addTransfer(it.name, "download", it.size, nodePath(it)) }
        transferTab = 1; tab = 1
        toast("已加入传输列表")
        if (keepAlive) startKeepAlive("正在下载 ${files.first().name}")
        busyFlag = true
        executor.execute {
            try {
                files.forEachIndexed { i, n ->
                    val taskId = taskIds[i]
                    if (taskId in cancelledTasks) {
                        updateTransfer(taskId, 0, 0, "已取消"); return@forEachIndexed
                    }
                    try {
                        val out = jsonReq("POST", "/api/v1/fs/link",
                            JSONObject().put("path", nodePath(n)))
                        val url = out.getString("url")
                        if (dlEngine == "gopeed") {
                            sendToGopeed(n, url)
                            updateTransfer(taskId, 0, n.size, "已发送到 Gopeed")
                            updateStatus("已发送到 Gopeed: ${n.name}")
                        } else {
                            downloadBuiltin(n, url, taskId)
                            updateTransfer(taskId, n.size, n.size, "已完成")
                            updateStatus("下载完成: ${n.name}")
                        }
                    } catch (e: Exception) {
                        if (taskId in cancelledTasks) updateTransfer(taskId, 0, 0, "已取消")
                        else { updateTransfer(taskId, 0, 0, "失败"); fail(e) }
                    }
                }
                if (dlEngine != "gopeed")
                    toast("已保存到 Download/tgpan（${files.size} 个文件）")
            } finally { busyFlag = false; ui { progress = null } }
        }
    }

    private fun sendToGopeed(n: Node, url: String) {
        val params = JSONObject()
            .put("req", JSONObject().put("url", url))
            .put("opt", JSONObject()
                .put("name", n.name)
                .put("path", "/storage/emulated/0/Download/tgpan")
                .put("extra", JSONObject().put("connections", dlThreads)))
        val encoded = Base64.encodeToString(
            params.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("gopeed:///create?params=$encoded"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            throw IOException("未安装 Gopeed，或 Gopeed 版本不支持唤起")
        }
    }

    private fun shareCloudLink(t: Transfer) {
        executor.execute {
            try {
                val body = JSONObject()
                if (t.remotePath.isNotEmpty()) body.put("path", t.remotePath)
                else body.put("path", joinPath(curPath, t.name))
                val url = jsonReq("POST", "/api/v1/fs/link", body).getString("url")
                ui {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, url)
                    }
                    startActivity(Intent.createChooser(intent, "分享链接"))
                }
            } catch (e: Exception) { fail(e) }
        }
    }

    private fun shareFile(uriString: String, name: String) {
        try {
            val uri = Uri.parse(uriString)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = contentResolver.getType(uri) ?: "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "用其他应用打开 $name"))
        } catch (e: Exception) { toast("打开失败: ${e.message}") }
    }

    /** Download into Download/tgpan (auto-created), multi-threaded Range when enabled. */
    private fun downloadBuiltin(n: Node, url: String, taskId: Long) {
        val total = n.size
        var mediaUri: Uri? = null
        val channel: FileChannel
        val closeable: AutoCloseable
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, n.name)
                put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream")
                put(MediaStore.Downloads.RELATIVE_PATH, "Download/tgpan")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            mediaUri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("无法在 Download/tgpan 创建文件")
            ui {
                val i = transfers.indexOfFirst { it.id == taskId }
                if (i >= 0) transfers[i] = transfers[i].copy(localUri = mediaUri.toString())
            }
            val pfd = contentResolver.openFileDescriptor(mediaUri, "rw")
                ?: throw IOException("无法打开下载文件")
            closeable = pfd
            channel = FileOutputStream(pfd.fileDescriptor).channel
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), "tgpan")
            if (!dir.exists()) dir.mkdirs()
            val fos = FileOutputStream(File(dir, n.name))
            closeable = fos
            channel = fos.channel
        }
        val reporterStopped = AtomicBoolean(false)
        try {
            val doneCounter = AtomicLong(0)
            // 固定 200ms 采样上报，避免多线程各自上报造成忽快忽慢
            val reporter = Thread {
                var lastBytes = 0L
                var lastT = System.currentTimeMillis()
                var smooth = 0.0
                while (!reporterStopped.get()) {
                    try { Thread.sleep(200) } catch (e: InterruptedException) { break }
                    if (reporterStopped.get()) break
                    val d = doneCounter.get()
                    val now = System.currentTimeMillis()
                    val pausedNow = pausedTasks.contains(taskId)
                    if (total > 0) setProgress(d, total, "下载 ${n.name}")
                    val dt = now - lastT
                    if (dt >= 1000) {
                        val inst = (d - lastBytes) * 1000.0 / dt
                        smooth = if (smooth <= 0.0) inst else smooth * 0.6 + inst * 0.4
                        lastBytes = d; lastT = now
                        if (total > 0) updateTransfer(taskId, d, total,
                            if (pausedNow) "已暂停" else "下载中",
                            if (pausedNow) 0L else smooth.toLong())
                    }
                }
            }
            reporter.isDaemon = true
            reporter.start()
            fun fetchRange(start: Long, endExclusive: Long) {
                var pos = start
                fun checkPause() {
                    while (pausedTasks.contains(taskId)) {
                        if (cancelledTasks.contains(taskId)) throw IOException("已取消")
                        Thread.sleep(300)
                    }
                    if (cancelledTasks.contains(taskId)) throw IOException("已取消")
                }
                var noProgress = 0
                while (pos < endExclusive) {
                    checkPause()
                    val subEnd = minOf(pos + 16L * 1024 * 1024, endExclusive)
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.setRequestProperty("User-Agent", "tgpan-android/3.3")
                    conn.setRequestProperty("Range", "bytes=$pos-${subEnd - 1}")
                    conn.connectTimeout = 30_000; conn.readTimeout = 300_000
                    val code = conn.responseCode
                    if (code != 200 && code != 206) throw IOException("下载失败 HTTP $code")
                    if (code == 200 && pos > 0) throw IOException("服务端不支持续传，下载中断，请重试")
                    var got = 0L
                    conn.inputStream.use { input ->
                        val buf = ByteArray(256 * 1024)
                        while (true) {
                            val r = input.read(buf); if (r < 0) break
                            val bb = ByteBuffer.wrap(buf, 0, r)
                            var written = 0
                            while (bb.hasRemaining()) {
                                written += channel.write(bb, pos + got + written)
                            }
                            got += r
                            doneCounter.addAndGet(r.toLong())
                        }
                    }
                    if (got == 0L) {
                        if (++noProgress > 3) throw IOException("下载无进展，已中断")
                        Thread.sleep(2000)
                    } else { noProgress = 0; pos += got }
                }
            }
            val threads = if (dlMultiThread) dlThreads.coerceIn(1, 512) else 1
            if (threads > 1 && total > 8L * 1024 * 1024) {
                val pool = JavaExecutors.newFixedThreadPool(threads)
                try {
                    val seg = (total + threads - 1) / threads
                    val futures = (0 until threads).map { i ->
                        val st = i * seg
                        val en = minOf(st + seg, total)
                        pool.submit<Unit> { if (st < en) fetchRange(st, en) }
                    }
                    futures.forEach { it.get() }
                } finally { pool.shutdownNow() }
            } else if (total > 0) {
                fetchRange(0, total)
            } else {
                fetchRange(0, 1)
            }
            if (total > 0 && doneCounter.get() < total)
                throw IOException("下载不完整: ${doneCounter.get()} / $total")
            channel.force(true)
        } finally {
            try { reporterStopped.set(true) } catch (e: Exception) {}
            try { channel.close() } catch (e: Exception) {}
            try { closeable.close() } catch (e: Exception) {}
            if (mediaUri != null && android.os.Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                try { contentResolver.update(mediaUri, values, null, null) } catch (e: Exception) {}
            }
        }
    }

    // ---------- UI ----------
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun App() {
        var menuNode by remember { mutableStateOf<Node?>(null) }
        var textPrompt by remember { mutableStateOf<TextPrompt?>(null) }
        var confirmDelete by remember { mutableStateOf<Node?>(null) }
        var editServer by remember { mutableStateOf<ServerProfile?>(null) }
        var addingServer by remember { mutableStateOf(false) }
        var confirmDeleteServer by remember { mutableStateOf<ServerProfile?>(null) }
        var fabMenu by remember { mutableStateOf(false) }
        var shareNode by remember { mutableStateOf<Node?>(null) }
        var infoNode by remember { mutableStateOf<Node?>(null) }

        if (showTrash) {
            TrashScreen(onClose = { showTrash = false })
            return
        }

        val uploadLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (uris.isEmpty()) return@rememberLauncherForActivityResult
            if (busyFlag) { toast("正在传输中，等当前任务完成"); return@rememberLauncherForActivityResult }
            val remoteDir = curPath
            val taskIds = uris.map { uri ->
                val (n, sz) = queryNameSize(uri)
                addTransfer(n, "upload", if (sz > 0) sz else 0, joinPath(remoteDir, n))
            }
            if (uris.size == 1) { transferTab = 0; tab = 1 }
            toast("已加入传输列表")
            if (keepAlive) startKeepAlive("正在上传…")
            busyFlag = true
            executor.execute {
                try {
                    uris.forEachIndexed { i, uri ->
                        uploadOne(uri, remoteDir, taskIds[i])
                        val t = transfers.firstOrNull { it.id == taskIds[i] }
                        updateTransfer(taskIds[i], t?.total ?: 0, t?.total ?: 0, "已完成")
                    }
                    updateStatus("上传完成"); showNodes(listDir(remoteDir))
                } catch (e: Exception) {
                    taskIds.forEach { updateTransfer(it, 0, 0, "失败") }
                    fail(e)
                }
                finally { busyFlag = false; ui { progress = null } }
            }
        }
        BackHandler(enabled = tab != 0) { tab = 0 }
        BackHandler(enabled = tab == 0 && curPath != "/") { goUp() }

        Scaffold(
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(when (tab) { 0 -> "HX-CF-Drive"; 1 -> "传输"; 2 -> "收藏"; 3 -> "分享"; else -> "设置" },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold)
                            Text(
                                when (tab) {
                                    0 -> (active()?.let { "${it.name} · ${it.url.removePrefix("https://")}" } ?: "未添加服务端")
                                    1 -> "上传与下载任务"
                                    2 -> "收藏的文件"
                                    3 -> "我的分享链接"
                                    else -> "服务端管理"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        if (tab == 0) {
                            IconButton(onClick = { showTrash = true; fetchTrash() }) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = "回收站")
                            }
                        }
                        if (tab == 0 || tab == 2 || tab == 3) {
                            IconButton(onClick = {
                                searchOpen = !searchOpen
                                if (!searchOpen) { searchQuery = ""; searchResults = null }
                            }) {
                                Icon(Icons.Filled.Search, contentDescription = "搜索")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background)
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0; if (items.isEmpty() && token.isNotEmpty()) refresh() },
                        icon = { Icon(Icons.Filled.Folder, contentDescription = "文件") },
                        label = { Text("文件") })
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(Icons.Filled.SwapVert, contentDescription = "传输") },
                        label = { Text("传输") })
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2; fetchStars() },
                        icon = { Icon(Icons.Filled.Star, contentDescription = "收藏") },
                        label = { Text("收藏") })
                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = { tab = 3; fetchShares() },
                        icon = { Icon(Icons.Filled.Share, contentDescription = "分享") },
                        label = { Text("分享") })
                    NavigationBarItem(
                        selected = tab == 4,
                        onClick = { tab = 4; fetchUsage() },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "设置") },
                        label = { Text("设置") })
                }
            },
            floatingActionButton = {
                if (tab == 0) Box {
                    FloatingActionButton(onClick = { fabMenu = true }) { Icon(Icons.Filled.Add, contentDescription = "添加") }
                    DropdownMenu(expanded = fabMenu, onDismissRequest = { fabMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("上传文件") },
                            leadingIcon = { Icon(Icons.Filled.CloudUpload, null) },
                            onClick = {
                                fabMenu = false
                                if (busyFlag) toast("正在传输中，等当前任务完成")
                                else if (requireServer()) uploadLauncher.launch(arrayOf("*/*"))
                            })
                        DropdownMenuItem(
                            text = { Text("新建文件夹") },
                            leadingIcon = { Icon(Icons.Filled.CreateNewFolder, null) },
                            onClick = {
                                fabMenu = false
                                if (requireServer())
                                    textPrompt = TextPrompt("新建文件夹", "") { name -> mkdir(name) }
                            })
                    }
                }
            }
        ) { padding ->
            Surface(modifier = Modifier.fillMaxSize().padding(padding),
                color = MaterialTheme.colorScheme.background) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(tween(260)) { w -> dir * w / 4 } + fadeIn(tween(260)))
                            .togetherWith(
                                slideOutHorizontally(tween(260)) { w -> -dir * w / 4 } + fadeOut(tween(200)))
                    },
                    label = "tab"
                ) { currentTab ->
                    if (currentTab == 1) TransfersTab()
                    else if (currentTab == 2) FavoritesTab(onOpen = { n ->
                        if (n.kind == "dir") { curPath = n.path; tab = 0; refresh() }
                        else menuNode = n
                    })
                    else if (currentTab == 3) SharesTab()
                    else if (currentTab == 0) FilesTab(
                        onOpen = { n -> if (n.kind == "dir") openDir(n) else menuNode = n },
                        onLongPress = { n -> menuNode = n }
                    ) else SettingsTab(
                        onSwitch = { s ->
                            if (busyFlag) toast("正在传输中，等当前任务完成后再切换服务端")
                            else { activeId = s.id; saveServers(); applyActive(); tab = 0; connect() }
                        },
                        onEdit = { s ->
                            if (busyFlag) toast("正在传输中，等当前任务完成") else editServer = s
                        },
                        onDelete = { s ->
                            if (busyFlag) toast("正在传输中，等当前任务完成") else confirmDeleteServer = s
                        },
                        onAdd = { addingServer = true }
                    )
                }
            }
        }

        // file actions bottom sheet
        menuNode?.let { n ->
            val sheetState = rememberModalBottomSheetState()
            ModalBottomSheet(
                onDismissRequest = { menuNode = null },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(modifier = Modifier.padding(bottom = 24.dp)) {
                    Text(n.name, style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (n.kind == "dir") {
                        MenuRow("打开", Icons.Filled.Folder) { menuNode = null; openDir(n) }
                    } else {
                        MenuRow("下载", Icons.Filled.InsertDriveFile) {
                            menuNode = null
                            if (busyFlag) toast("正在传输中，等当前任务完成") else startDownload(n)
                        }
                        MenuRow("复制直链", Icons.Filled.Link) { menuNode = null; copyLink(n) }
                    }
                    MenuRow(
                        if (nodePath(n) in starredPaths) "取消收藏" else "收藏",
                        if (nodePath(n) in starredPaths) Icons.Filled.Star else Icons.Filled.StarBorder
                    ) { menuNode = null; toggleStar(n) }
                    MenuRow("分享", Icons.Filled.Share) { menuNode = null; shareNode = n }
                    MenuRow("信息", Icons.Filled.Info) { menuNode = null; infoNode = n }
                    MenuRow("多选", Icons.Filled.CheckCircle) {
                        menuNode = null
                        fileSelection = setOf(nodePath(n))
                    }
                    MenuRow("重命名", Icons.Filled.Edit) {
                        menuNode = null
                        textPrompt = TextPrompt("重命名", n.name) { newName -> rename(n, newName) }
                    }
                    MenuRow("删除", Icons.Filled.Delete, MaterialTheme.colorScheme.error) {
                        menuNode = null; confirmDelete = n
                    }
                }
            }
        }

        infoNode?.let { n ->
            FileInfoDialog(n, onDismiss = { infoNode = null })
        }

        shareNode?.let { n ->
            var pwd by remember { mutableStateOf("") }
            var days by remember { mutableStateOf("7") }
            var maxDl by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { shareNode = null },
                title = { Text("分享「${n.name}」") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = pwd, onValueChange = { pwd = it },
                            label = { Text("访问密码（可空）") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = days, onValueChange = { days = it },
                            label = { Text("有效天数（0 为永久）") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = maxDl,
                            onValueChange = { t -> maxDl = t.filter { it.isDigit() }.take(6) },
                            label = { Text("下载次数上限（留空不限）") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            supportingText = { Text("超过次数后分享自动失效") },
                            modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        shareNode = null
                        createShare(n, pwd.trim(), days.toIntOrNull() ?: 7,
                            maxDl.toIntOrNull() ?: 0)
                    }) { Text("创建分享") }
                },
                dismissButton = { TextButton(onClick = { shareNode = null }) { Text("取消") } })
        }

        textPrompt?.let { prompt ->
            val title = prompt.title; val action = prompt.action
            var value by remember(prompt) { mutableStateOf(prompt.initial) }
            AlertDialog(
                onDismissRequest = { textPrompt = null },
                title = { Text(title) },
                text = {
                    OutlinedTextField(value = value, onValueChange = { value = it },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                },
                confirmButton = {
                    TextButton(onClick = {
                        val v = value.trim(); textPrompt = null
                        if (v.isNotEmpty()) action(v)
                    }) { Text("确定") }
                },
                dismissButton = { TextButton(onClick = { textPrompt = null }) { Text("取消") } })
        }

        confirmDelete?.let { n ->
            AlertDialog(
                onDismissRequest = { confirmDelete = null },
                title = { Text("确认删除") },
                text = { Text("确定删除「${n.name}」吗？（进回收站）") },
                confirmButton = {
                    TextButton(onClick = { confirmDelete = null; deleteNode(n) }) { Text("删除") }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("取消") } })
        }

        if (batchDeleteTargets.isNotEmpty()) {
            val targets = batchDeleteTargets
            AlertDialog(
                onDismissRequest = { batchDeleteTargets = emptyList() },
                title = { Text("确认删除") },
                text = { Text("确定删除选中的 ${targets.size} 项吗？（进回收站）") },
                confirmButton = {
                    TextButton(onClick = {
                        batchDeleteTargets = emptyList()
                        fileSelection = emptySet()
                        executor.execute {
                            try {
                                targets.forEach {
                                    jsonReq("POST", "/api/v1/fs/delete",
                                        JSONObject().put("path", nodePath(it)))
                                }
                                ui { toast("已删除 ${targets.size} 项") }
                                showNodes(listDir(curPath))
                                fetchStars()
                            } catch (e: Exception) { fail(e) }
                        }
                    }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { batchDeleteTargets = emptyList() }) { Text("取消") }
                })
        }

        if (addingServer || editServer != null) {
            ServerEditDialog(
                existing = editServer,
                onDismiss = { addingServer = false; editServer = null },
                onSave = { name, url, password ->
                    val existing = editServer
                    if (existing != null) {
                        existing.name = name; existing.url = url; existing.password = password
                        val idx = servers.indexOfFirst { it.id == existing.id }
                        if (idx >= 0) servers[idx] = existing.copy()
                    } else {
                        val p = ServerProfile(newId(), name, url, password)
                        servers.add(p)
                        if (servers.size == 1) activeId = p.id
                    }
                    saveServers(); applyActive()
                    addingServer = false; editServer = null
                    toast("已保存")
                })
        }

        confirmDeleteServer?.let { s ->
            AlertDialog(
                onDismissRequest = { confirmDeleteServer = null },
                title = { Text("删除服务端") },
                text = { Text("确定删除服务端「${s.name}」吗？") },
                confirmButton = {
                    TextButton(onClick = {
                        servers.removeAll { it.id == s.id }
                        if (activeId == s.id) activeId = servers.firstOrNull()?.id ?: ""
                        saveServers(); applyActive()
                        confirmDeleteServer = null
                    }) { Text("删除") }
                },
                dismissButton = {
                    TextButton(onClick = { confirmDeleteServer = null }) { Text("取消") }
                })
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    private fun FilesTab(onOpen: (Node) -> Unit, onLongPress: (Node) -> Unit) {
        val querying = searchQuery.isNotBlank()
        val shown: List<Node> = if (querying) (searchResults ?: emptyList()) else items
        LaunchedEffect(searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) { searchResults = null; searching = false; return@LaunchedEffect }
            searching = true
            delay(650)
            runSearch(q, curPath)
        }
        Column(modifier = Modifier.fillMaxSize()) {
            // breadcrumb: full current path, tap a segment to jump there
            val segments = curPath.split("/").filter { it.isNotEmpty() }
            Row(modifier = Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (curPath != "/") {
                    IconButton(onClick = { goUp() }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "上级目录",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                TextButton(onClick = { if (curPath != "/") { curPath = "/"; refresh() } },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("根目录",
                        fontWeight = if (segments.isEmpty()) FontWeight.Bold else FontWeight.Normal,
                        color = if (segments.isEmpty()) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                var acc = ""
                segments.forEachIndexed { i, seg ->
                    acc += "/$seg"
                    val target = acc
                    Text("/", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { if (curPath != target) { curPath = target; refresh() } },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(seg,
                            fontWeight = if (i == segments.lastIndex) FontWeight.Bold else FontWeight.Normal,
                            color = if (i == segments.lastIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.size(8.dp))
                Text(statusText, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            if (searchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    placeholder = { Text("搜索当前目录及子目录", style = MaterialTheme.typography.bodyLarge) },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "清空")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .heightIn(min = 56.dp)
                )
            }
            if (fileSelection.isNotEmpty()) {
                val selected = items.filter { nodePath(it) in fileSelection }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("已选 ${selected.size} 项", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { setStar(selected, true); fileSelection = emptySet() }) {
                        Text("收藏")
                    }
                    TextButton(onClick = {
                        startDownloads(selected)
                        fileSelection = emptySet()
                    }) { Text("下载") }
                    TextButton(onClick = { batchDeleteTargets = selected }) {
                        Text("删除", color = MaterialTheme.colorScheme.error)
                    }
                    IconButton(onClick = { fileSelection = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = "取消多选")
                    }
                }
            }
            progress?.let { p ->
                LinearProgressIndicator(progress = p,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp))
            }
            when {
                searching -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                querying && shown.isEmpty() -> Box(Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Search, null, modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Text("没有找到匹配的文件", style = MaterialTheme.typography.titleMedium)
                    }
                }
                loading && items.isEmpty() -> Box(Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                active() == null -> Box(Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Dns, null, modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Text("还没有添加服务端", style = MaterialTheme.typography.titleMedium)
                        Text("去「设置」里填写你自己的服务端地址和密钥",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { tab = 4 }) { Text("去设置") }
                    }
                }
                !querying && items.isEmpty() -> Box(Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Folder, null, modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Text("这里是空的", style = MaterialTheme.typography.titleMedium)
                        Text("点右下角 + 上传文件", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                else -> PullToRefreshBox(
                    isRefreshing = loading,
                    onRefresh = { refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { (it.id.ifEmpty { it.path }) + it.kind + it.name }) { n ->
                        FileRowCard(
                            name = n.name,
                            subtitle = if (querying) n.path
                                       else if (n.kind == "dir") "文件夹 · ${fmtDate(n.updatedAt)}"
                                            else "${humanSize(n.size)} · ${fmtDate(n.updatedAt)}",
                            icon = fileIcon(n),
                            selectionMode = fileSelection.isNotEmpty(),
                            checked = nodePath(n) in fileSelection,
                            onCheckedChange = { checked ->
                                val path = nodePath(n)
                                fileSelection = if (checked) fileSelection + path
                                                else fileSelection - path
                            },
                            onClick = {
                                if (fileSelection.isNotEmpty()) {
                                    val path = nodePath(n)
                                    fileSelection = if (path in fileSelection) fileSelection - path
                                                    else fileSelection + path
                                } else onOpen(n)
                            },
                            onLongClick = { onLongPress(n) },
                            trailing = {
                                if (nodePath(n) in starredPaths) {
                                    Icon(Icons.Filled.Star, null,
                                        modifier = Modifier.padding(end = 6.dp).size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary)
                                } else {
                                    IconButton(onClick = { onLongPress(n) }) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = "更多",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        )
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }
                }
            }
        }
    }

    private fun fileIcon(n: Node) = when {
        n.kind == "dir" -> Icons.Filled.Folder
        n.name.lowercase().endsWithAny(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp") -> Icons.Filled.Image
        n.name.lowercase().endsWithAny(".mp4", ".mkv", ".mov", ".avi", ".webm") -> Icons.Filled.Movie
        n.name.lowercase().endsWithAny(".mp3", ".flac", ".wav", ".ogg", ".m4a") -> Icons.Filled.MusicNote
        n.name.lowercase().endsWithAny(".zip", ".rar", ".7z", ".tar", ".gz") -> Icons.Filled.Archive
        n.name.lowercase().endsWithAny(".txt", ".md", ".pdf", ".doc", ".docx", ".xls", ".xlsx") -> Icons.Filled.Description
        else -> Icons.Filled.InsertDriveFile
    }
    private fun String.endsWithAny(vararg suffixes: String) = suffixes.any { endsWith(it) }


    @Composable
    private fun MenuRow(
        label: String,
        icon: ImageVector,
        tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        onClick: () -> Unit
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, modifier = Modifier.size(22.dp), tint = tint)
            Spacer(Modifier.width(18.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (tint == MaterialTheme.colorScheme.error)
                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    private fun FileRowCard(
        name: String,
        subtitle: String,
        icon: ImageVector,
        selectionMode: Boolean,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        onClick: () -> Unit,
        onLongClick: () -> Unit,
        showChevron: Boolean = true,
        trailing: (@Composable () -> Unit)? = null
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, modifier = Modifier.size(26.dp),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (selectionMode) {
                    Checkbox(checked = checked, onCheckedChange = onCheckedChange)
                } else {
                    trailing?.invoke()
                    if (showChevron) {
                        Icon(Icons.Filled.ChevronRight, null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
    @Composable
    private fun TransfersTab() {
        var selection by remember { mutableStateOf<Set<Long>>(emptySet()) }
        var deleteTargets by remember { mutableStateOf<List<Transfer>>(emptyList()) }
        var keepFile by remember { mutableStateOf(true) }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = transferTab == 0,
                    onClick = { transferTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Filled.CloudUpload, null, Modifier.size(18.dp)) }
                ) { Text("上传") }
                SegmentedButton(
                    selected = transferTab == 1,
                    onClick = { transferTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Filled.CloudDownload, null, Modifier.size(18.dp)) }
                ) { Text("下载") }
            }
            Spacer(Modifier.height(12.dp))
            if (selection.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("已选 ${selection.size} 个任务", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        selection.forEach { id ->
                            pausedTasks.add(id)
                            val i = transfers.indexOfFirst { it.id == id }
                            if (i >= 0 && transfers[i].state == "进行中")
                                transfers[i] = transfers[i].copy(state = "已暂停")
                        }
                        selection = emptySet()
                    }) { Text("停止") }
                    TextButton(onClick = {
                        deleteTargets = transfers.filter { it.id in selection }
                        selection = emptySet()
                    }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                    IconButton(onClick = { selection = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = "取消多选")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            val kind = if (transferTab == 0) "upload" else "download"
            val list = transfers.filter { it.kind == kind }
            val activeStates = setOf("进行中", "下载中", "上传中", "校验中")
            val activeTasks = list.filter { it.state in activeStates }
            val totalSpeed = activeTasks.sumOf { it.speed }
            if (activeTasks.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (kind == "upload") "上传速度" else "下载速度",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (totalSpeed > 0) "${humanSize(totalSpeed)}/s" else "0 B/s",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            "${activeTasks.size} 个任务进行中",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(if (kind == "upload") Icons.Filled.CloudUpload else Icons.Filled.CloudDownload,
                            null, modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Text(if (kind == "upload") "暂无上传任务" else "暂无下载任务",
                            style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()) {
                    items(list, key = { it.id }) { t ->
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (selection.isNotEmpty())
                                            selection = if (t.id in selection)
                                                selection - t.id else selection + t.id
                                    },
                                    onLongClick = { selection = selection + t.id })
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(52.dp).clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (t.kind == "upload") Icons.Filled.CloudUpload
                                            else Icons.Filled.CloudDownload,
                                            null,
                                            modifier = Modifier.size(26.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(t.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(2.dp))
                                        Text(buildString {
                                            append(t.state); append(" · ")
                                            append(humanSize(t.done)); append(" / "); append(humanSize(t.total))
                                            if (t.speed > 0 && t.state != "已完成" && t.state != "失败")
                                                append(" · ${humanSize(t.speed)}/s")
                                        },
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (t.state == "失败")
                                                MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selection.isNotEmpty()) {
                                        Checkbox(checked = t.id in selection,
                                            onCheckedChange = { checked ->
                                                selection = if (checked) selection + t.id
                                                    else selection - t.id
                                            })
                                    } else {
                                        if (t.state == "进行中" || t.state == "下载中" ||
                                            t.state == "上传中" || t.state == "校验中") {
                                            IconButton(onClick = {
                                                pausedTasks.add(t.id)
                                                val i = transfers.indexOfFirst { it.id == t.id }
                                                if (i >= 0) transfers[i] =
                                                    transfers[i].copy(state = "已暂停")
                                            }) { Icon(Icons.Filled.Pause, contentDescription = "暂停") }
                                        }
                                        if (t.state == "已暂停") {
                                            IconButton(onClick = {
                                                pausedTasks.remove(t.id)
                                                val i = transfers.indexOfFirst { it.id == t.id }
                                                if (i >= 0) transfers[i] =
                                                    transfers[i].copy(state = "进行中")
                                            }) { Icon(Icons.Filled.PlayArrow, contentDescription = "继续") }
                                        }
                                        if (t.state == "已完成") {
                                            IconButton(onClick = {
                                                if (t.kind == "download" && t.localUri.isNotEmpty())
                                                    shareFile(t.localUri, t.name)
                                                else shareCloudLink(t)
                                            }) {
                                                Icon(Icons.Filled.Share, contentDescription = "分享",
                                                    tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        IconButton(onClick = { deleteTargets = listOf(t) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "删除任务")
                                        }
                                    }
                                }
                                if (t.state != "已完成" && t.state != "失败") {
                                    Spacer(Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = if (t.total > 0)
                                            (t.done.toFloat() / t.total).coerceIn(0f, 1f) else 0f,
                                        modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                    item {
                        if (list.any { it.state != "进行中" }) {
                            TextButton(onClick = {
                                transfers.removeAll { it.kind == kind && it.state != "进行中" }
                            }, modifier = Modifier.fillMaxWidth()) { Text("清除已完成记录") }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
        if (deleteTargets.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { deleteTargets = emptyList() },
                title = { Text("删除任务") },
                text = {
                    Column {
                        Text("确定删除 ${deleteTargets.size} 个任务吗？进行中的任务会被停止。")
                        if (deleteTargets.any { it.kind == "download" }) {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = keepFile, onCheckedChange = { keepFile = it })
                                Text("保留已下载的文件")
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val targets = deleteTargets
                        deleteTargets = emptyList()
                        targets.forEach { t ->
                            cancelledTasks.add(t.id)
                            pausedTasks.remove(t.id)
                            if (!keepFile && t.localUri.isNotEmpty()) {
                                try {
                                    contentResolver.delete(Uri.parse(t.localUri), null, null)
                                } catch (e: Exception) { }
                            }
                            transfers.removeAll { it.id == t.id }
                        }
                        toast("任务已删除")
                    }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { deleteTargets = emptyList() }) { Text("取消") }
                })
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    private fun FavoritesTab(onOpen: (Node) -> Unit) {
        var selection by remember { mutableStateOf<Set<String>>(emptySet()) }
        val visible = if (searchQuery.isBlank()) favorites
                      else favorites.filter {
                          it.name.contains(searchQuery, true) || it.path.contains(searchQuery, true)
                      }
        if (favorites.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.StarBorder, null, modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("暂无收藏", style = MaterialTheme.typography.titleMedium)
                    Text("长按文件可以收藏", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            return
        }
        Column(modifier = Modifier.fillMaxSize()) {
        if (searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = { Text("搜索收藏", style = MaterialTheme.typography.bodyLarge) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "清空")
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .heightIn(min = 56.dp)
            )
        }
        if (selection.isNotEmpty()) {
            val selected = favorites.filter { it.path in selection }
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Text("已选 ${selected.size} 项", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    setStar(selected, false); selection = emptySet()
                }) { Text("取消收藏") }
                TextButton(onClick = {
                    startDownloads(selected)
                    selection = emptySet()
                }) { Text("下载") }
                TextButton(onClick = { batchDeleteTargets = selected; selection = emptySet() }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
                IconButton(onClick = { selection = emptySet() }) {
                    Icon(Icons.Filled.Close, contentDescription = "取消多选")
                }
            }
        }
        PullToRefreshBox(
            isRefreshing = favRefreshing,
            onRefresh = { favRefreshing = true; fetchStars() },
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visible, key = { it.path }) { n ->
                FileRowCard(
                    name = n.name,
                    subtitle = "${n.path} · " + if (n.kind == "dir") "文件夹" else humanSize(n.size),
                    icon = fileIcon(n),
                    selectionMode = selection.isNotEmpty(),
                    checked = n.path in selection,
                    onCheckedChange = { checked ->
                        selection = if (checked) selection + n.path else selection - n.path
                    },
                    onClick = {
                        if (selection.isNotEmpty())
                            selection = if (n.path in selection) selection - n.path
                                        else selection + n.path
                        else onOpen(n)
                    },
                    onLongClick = { selection = selection + n.path },
                    trailing = {
                        IconButton(onClick = { toggleStar(n) }) {
                            Icon(Icons.Filled.Star, contentDescription = "取消收藏",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        }
        }
    }

    @Composable
    private fun SharesTab() {
        var selection by remember { mutableStateOf<Set<String>>(emptySet()) }
        var infoShare by remember { mutableStateOf<ShareItem?>(null) }
        if (shares.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Share, null, modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Text("暂无分享", style = MaterialTheme.typography.titleMedium)
                    Text("长按文件可以创建分享", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            return
        }
        val visibleShares = if (searchQuery.isBlank()) shares
                            else shares.filter { it.name.contains(searchQuery, true) }
        Column(modifier = Modifier.fillMaxSize()) {
        if (searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = { Text("搜索分享", style = MaterialTheme.typography.bodyLarge) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "清空")
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .heightIn(min = 56.dp)
            )
        }
        if (selection.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("已选 ${selection.size} 项", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = {
                    val targets = shares.filter { it.id in selection }
                    selection = emptySet()
                    targets.forEach { deleteShare(it) }
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                IconButton(onClick = { selection = emptySet() }) {
                    Icon(Icons.Filled.Close, contentDescription = "取消多选")
                }
            }
        }
        PullToRefreshBox(
            isRefreshing = shareRefreshing,
            onRefresh = { shareRefreshing = true; fetchShares() },
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(visibleShares, key = { it.id }) { item ->
                FileRowCard(
                    name = item.name,
                    subtitle = buildString {
                        append(if (item.disabled) "已停用" else "有效")
                        if (item.hasPassword) append(" · 有密码")
                        append(" · 下载 ${item.downloads} 次")
                        if (item.expiresAt > 0) append(" · 到期 ${fmtDate(item.expiresAt)}")
                        else append(" · 永久")
                    },
                    icon = Icons.Filled.Share,
                    selectionMode = selection.isNotEmpty(),
                    checked = item.id in selection,
                    onCheckedChange = { c ->
                        selection = if (c) selection + item.id else selection - item.id
                    },
                    onClick = {
                        if (selection.isNotEmpty())
                            selection = if (item.id in selection) selection - item.id
                                        else selection + item.id
                        else infoShare = item
                    },
                    onLongClick = { selection = selection + item.id },
                    showChevron = false,
                    trailing = {
                        Row {
                            IconButton(onClick = {
                                val url = base + "/s/" + item.id
                                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("分享链接", url))
                                toast("分享链接已复制")
                            }) {
                                Icon(Icons.Filled.Link, contentDescription = "复制链接",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { deleteShare(item) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "删除分享",
                                    tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        }
        }
        infoShare?.let { s ->
            ShareInfoDialog(s) { infoShare = null }
        }
    }

    @Composable
    private fun ShareInfoDialog(item: ShareItem, onDismiss: () -> Unit) {
        var sizeText by remember { mutableStateOf<String?>(null) }
        var fresh by remember { mutableStateOf<ShareItem?>(null) }
        LaunchedEffect(item.id) {
            executor.execute {
                try {
                    val out = jsonReq("GET", "/api/v1/shares")
                    val arr = out.optJSONArray("items") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        if (o.optString("id") == item.id) {
                            val s2 = ShareItem(o.optString("id"), o.optString("name"),
                                o.optInt("has_password") == 1, o.optLong("expires_at"),
                                o.optInt("disabled") == 1, o.optLong("downloads"),
                                o.optLong("created_at"), o.optString("path"),
                                o.optLong("max_downloads"), o.optString("remark"))
                            ui { fresh = s2 }
                            break
                        }
                    }
                } catch (e: Exception) { }
            }
        }
        val cur = fresh ?: item
        LaunchedEffect(item.id) {
            if (cur.path.isBlank()) { sizeText = "—"; return@LaunchedEffect }
            executor.execute {
                try {
                    val out = jsonReq("GET", "/api/v1/fs/stat?path=" +
                        URLEncoder.encode(cur.path, "UTF-8"))
                    val node = out.optJSONObject("node")
                    val sz = node?.optLong("size") ?: -1L
                    val kind = node?.optString("kind") ?: ""
                    ui { sizeText = when {
                        sz < 0 -> "—"
                        kind == "dir" -> "文件夹"
                        else -> humanSize(sz)
                    } }
                } catch (e: Exception) { ui { sizeText = "—" } }
            }
        }
        val now = System.currentTimeMillis()
        val expired = cur.expiresAt in 1 until now
        val daysLeft = if (cur.expiresAt <= 0) null else {
            val ms = cur.expiresAt - now
            if (ms <= 0) 0 else kotlin.math.ceil(ms / 86_400_000.0).toInt()
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("分享信息") },
            text = {
                Column {
                    InfoRow("名称", cur.name)
                    InfoRow("大小", sizeText ?: "读取中…")
                    InfoRow("分享时间", if (cur.createdAt > 0) fmtDate(cur.createdAt) else "—")
                    InfoRow("到期时间", if (cur.expiresAt > 0) fmtDate(cur.expiresAt) else "永久")
                    if (daysLeft != null) {
                        InfoRow("剩余", if (expired) "已过期" else "$daysLeft 天")
                    }
                    InfoRow("状态", when {
                        cur.disabled -> "已停用"
                        expired -> "已过期"
                        else -> "有效"
                    })
                    InfoRow("下载次数",
                        if (cur.maxDownloads > 0) "${cur.downloads} / ${cur.maxDownloads}"
                        else "${cur.downloads} 次")
                    InfoRow("密码", if (cur.hasPassword) "有" else "无")
                    if (cur.remark.isNotBlank()) InfoRow("备注", cur.remark)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val url = base + "/s/" + cur.id
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("分享链接", url))
                    toast("分享链接已复制")
                }) { Text("复制链接") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun TrashScreen(onClose: () -> Unit) {
        var sel by remember { mutableStateOf<Set<String>>(emptySet()) }
        var confirmEmpty by remember { mutableStateOf(false) }
        var confirmPurge by remember { mutableStateOf(false) }
        BackHandler { onClose() }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                    Text("回收站", style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (trashItems.isNotEmpty()) {
                        TextButton(onClick = { confirmEmpty = true }) { Text("清空") }
                    }
                }
            }
        ) { pad ->
            Column(Modifier.padding(pad).fillMaxSize()) {
                if (trashLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (trashItems.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.DeleteSweep, null, modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            Text("回收站是空的", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(trashItems, key = { it.id }) { n ->
                            FileRowCard(
                                name = n.name,
                                subtitle = buildString {
                                    append(if (n.kind == "dir") "文件夹" else humanSize(n.size))
                                    append(" · 删除于 ${fmtDate(n.deletedAt)}")
                                    if (n.expiresAt > 0) append(" · ${fmtDate(n.expiresAt)} 过期")
                                },
                                icon = fileIcon(n),
                                selectionMode = sel.isNotEmpty(),
                                checked = n.id in sel,
                                onCheckedChange = { c -> sel = if (c) sel + n.id else sel - n.id },
                                onClick = {
                                    if (sel.isNotEmpty())
                                        sel = if (n.id in sel) sel - n.id else sel + n.id
                                },
                                onLongClick = { sel = sel + n.id },
                                showChevron = false,
                                trailing = {
                                    IconButton(onClick = { restoreTrash(listOf(n)) }) {
                                        Icon(Icons.Filled.RestoreFromTrash, contentDescription = "恢复",
                                            tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            )
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
                if (sel.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("已选 ${sel.size} 项", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = {
                            val targets = trashItems.filter { it.id in sel }
                            sel = emptySet()
                            restoreTrash(targets)
                        }) { Text("恢复") }
                        TextButton(onClick = { confirmPurge = true }) {
                            Text("彻底删除", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        if (confirmPurge) {
            AlertDialog(
                onDismissRequest = { confirmPurge = false },
                title = { Text("彻底删除") },
                text = { Text("选中的 ${sel.size} 项将被永久删除，无法恢复。") },
                confirmButton = {
                    TextButton(onClick = {
                        val targets = trashItems.filter { it.id in sel }
                        sel = emptySet(); confirmPurge = false
                        purgeTrash(targets)
                    }) { Text("删除", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = { confirmPurge = false }) { Text("取消") } }
            )
        }
        if (confirmEmpty) {
            AlertDialog(
                onDismissRequest = { confirmEmpty = false },
                title = { Text("清空回收站") },
                text = { Text("回收站内所有文件将被永久删除，无法恢复。") },
                confirmButton = {
                    TextButton(onClick = { confirmEmpty = false; emptyTrash() }) {
                        Text("清空", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = { TextButton(onClick = { confirmEmpty = false }) { Text("取消") } }
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun SettingsTab(
        onSwitch: (ServerProfile) -> Unit,
        onEdit: (ServerProfile) -> Unit,
        onDelete: (ServerProfile) -> Unit,
        onAdd: () -> Unit
    ) {
        var engineDialog by remember { mutableStateOf(false) }
        var threadDialog by remember { mutableStateOf(false) }
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)) {

            // 存储空间 hero 卡 (Material 3 Expressive 大卡片)
            Card(shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("存储空间", style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier.size(30.dp).clip(CircleShape)
                                .clickable(enabled = !countingTree) { fetchUsage() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "刷新统计",
                                modifier = Modifier.size(20.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                    alpha = if (countingTree) 0.4f else 1f))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("已使用", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    Text(usedBytes?.let { humanSize(it) } ?: "加载中…",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    Text(if (countingTree) "统计中… 文件 $usedFiles 个 · 文件夹 $usedDirs 个"
                         else "文件 $usedFiles 个 · 文件夹 $usedDirs 个",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }
            }

            Spacer(Modifier.height(24.dp))
            // 服务端管理分组卡
            Card(shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("服务端管理", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                    servers.forEach { s ->
                        val isActive = s.id == activeId
                        ListItem(
                            headlineContent = { Text(s.name) },
                            supportingContent = { Text(s.url) },
                            leadingContent = {
                                Surface(shape = RoundedCornerShape(14.dp),
                                    color = if (isActive)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHighest) {
                                    Icon(Icons.Filled.Storage, null,
                                        modifier = Modifier.padding(10.dp).size(24.dp),
                                        tint = if (isActive)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isActive) Icon(Icons.Filled.CheckCircle, "当前服务端",
                                        tint = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = { onEdit(s) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "编辑")
                                    }
                                    IconButton(onClick = { onDelete(s) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "删除")
                                    }
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { onSwitch(s) })
                    }
                    ListItem(
                        headlineContent = { Text("添加服务端") },
                        supportingContent = { Text("点服务端切换并自动连接，密钥只保存在本机") },
                        leadingContent = {
                            Surface(shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                                Icon(Icons.Filled.Add, null,
                                    modifier = Modifier.padding(10.dp).size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        trailingContent = {
                            Icon(Icons.Filled.KeyboardArrowRight, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { onAdd() })
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("下载", style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            val rows = mutableListOf<@Composable () -> Unit>()
            rows.add {
                SettingRow(icon = Icons.Filled.SwapVert, title = "下载引擎",
                    subtitle = if (dlEngine == "gopeed") "Gopeed（唤起 Gopeed 创建任务）"
                               else "内置下载器（保存到 Download/tgpan）",
                    onClick = { engineDialog = true })
            }
            rows.add {
                SettingRow(icon = Icons.Filled.CloudDownload, title = "多线程下载",
                    subtitle = "分段并行下载大文件",
                    trailing = {
                        Switch(checked = dlMultiThread, onCheckedChange = {
                            dlMultiThread = it; saveDlSettings()
                        })
                    })
            }
            if (dlMultiThread) rows.add {
                SettingRow(icon = Icons.Filled.Tune, title = "下载线程数",
                    subtitle = "当前 $dlThreads 线程（1-512）",
                    onClick = { threadDialog = true })
            }
            rows.add {
                SettingRow(icon = Icons.Filled.Notifications, title = "通知保活",
                    subtitle = "常驻通知，后台上传下载不被系统杀掉",
                    trailing = {
                        Switch(checked = keepAlive, onCheckedChange = { on ->
                            keepAlive = on; saveDlSettings()
                            if (on) {
                                if (Build.VERSION.SDK_INT >= 33 &&
                                    checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                                        android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    requestPermissions(
                                        arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
                                }
                                startKeepAlive("HX-CF-Drive 保活中")
                            } else {
                                stopKeepAlive()
                            }
                        })
                    })
            }
            rows.forEachIndexed { i, row ->
                val shape = when {
                    rows.size == 1 -> RoundedCornerShape(24.dp)
                    i == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp,
                        bottomStart = 6.dp, bottomEnd = 6.dp)
                    i == rows.lastIndex -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp,
                        bottomStart = 24.dp, bottomEnd = 24.dp)
                    else -> RoundedCornerShape(6.dp)
                }
                Card(shape = shape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp)) {
                    row()
                }
            }
            Spacer(Modifier.height(32.dp))
        }

        if (engineDialog) {
            AlertDialog(onDismissRequest = { engineDialog = false },
                title = { Text("下载引擎") },
                text = {
                    Column {
                        listOf("builtin" to "内置下载器", "gopeed" to "Gopeed").forEach { (v, label) ->
                            Row(verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                                    .clickable {
                                        dlEngine = v; saveDlSettings(); engineDialog = false
                                    }
                                    .padding(vertical = 10.dp)) {
                                RadioButton(selected = dlEngine == v, onClick = {
                                    dlEngine = v; saveDlSettings(); engineDialog = false
                                })
                                Spacer(Modifier.size(8.dp))
                                Text(label)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { engineDialog = false }) { Text("关闭") }
                })
        }
        if (threadDialog) {
            var threadInput by remember { mutableStateOf(dlThreads.toString()) }
            AlertDialog(onDismissRequest = { threadDialog = false },
                title = { Text("下载线程数") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = threadInput,
                            onValueChange = { t -> threadInput = t.filter { it.isDigit() }.take(3) },
                            singleLine = true,
                            label = { Text("线程数（1-512）") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Text("默认 16。线程越多越吃内存和带宽，建议不超过 64。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        dlThreads = threadInput.toIntOrNull()?.coerceIn(1, 512) ?: 16
                        saveDlSettings()
                        threadDialog = false
                    }) { Text("保存") }
                },
                dismissButton = {
                    TextButton(onClick = { threadDialog = false }) { Text("取消") }
                })
        }
    }

    @Composable
    private fun InfoRow(label: String, value: String) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(76.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }

    @Composable
    private fun FileInfoDialog(n: Node, onDismiss: () -> Unit) {
        var detail by remember { mutableStateOf<Node?>(null) }
        var loading by remember { mutableStateOf(true) }
        LaunchedEffect(n.id, n.path) {
            loading = true
            executor.execute {
                try {
                    val out = jsonReq("GET", "/api/v1/fs/stat?path=" +
                        URLEncoder.encode(nodePath(n), "UTF-8"))
                    val o = out.optJSONObject("node")
                    if (o != null) {
                        val d = Node(
                            o.optString("name"), o.optString("kind"), o.optLong("size"),
                            o.optLong("updatedAt"), out.optString("path"), o.optString("id"),
                            o.optLong("expiresAt"), 0L, o.optLong("createdAt"))
                        ui { detail = d; loading = false }
                    } else ui { loading = false }
                } catch (e: Exception) { ui { loading = false } }
            }
        }
        val d = detail ?: n
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("文件信息") },
            text = {
                Column {
                    InfoRow("名称", d.name)
                    InfoRow("类型", if (d.kind == "dir") "文件夹" else "文件")
                    if (d.kind != "dir") InfoRow("大小", humanSize(d.size))
                    if (d.createdAt > 0) InfoRow("创建时间", fmtDate(d.createdAt))
                    InfoRow("修改时间", fmtDate(d.updatedAt))
                    if (d.expiresAt > 0) InfoRow("到期时间", fmtDate(d.expiresAt))
                    InfoRow("路径", nodePath(d).ifEmpty { d.path })
                    if (d.id.isNotEmpty()) InfoRow("ID", d.id)
                    if (loading) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
        )
    }

    @Composable
    private fun SettingRow(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        title: String,
        subtitle: String,
        onClick: (() -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                Box(contentAlignment = Alignment.Center) { trailing() }
            } else if (onClick != null) {
                Spacer(Modifier.width(12.dp))
                Icon(Icons.Filled.KeyboardArrowRight, null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @Composable
    private fun ServerEditDialog(
        existing: ServerProfile?,
        onDismiss: () -> Unit,
        onSave: (String, String, String) -> Unit
    ) {
        var name by remember { mutableStateOf(existing?.name ?: "") }
        var url by remember { mutableStateOf(existing?.url ?: "") }
        var password by remember { mutableStateOf(existing?.password ?: "") }
        var showPassword by remember { mutableStateOf(false) }
        var addrError by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(if (existing == null) "添加服务端" else "编辑服务端") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it },
                        label = { Text("名称") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it; addrError = "" },
                        label = { Text("服务端地址") }, singleLine = true,
                        placeholder = { Text("https://pan.example.com") },
                        isError = addrError.isNotEmpty(),
                        supportingText = {
                            Text(if (addrError.isNotEmpty()) addrError
                                 else "填写你自己的 HX-CF-Drive 服务端地址")
                        },
                        modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = password, onValueChange = { password = it },
                        label = { Text("密钥") }, singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(if (showPassword) Icons.Filled.VisibilityOff
                                     else Icons.Filled.Visibility,
                                     contentDescription = if (showPassword) "隐藏密钥" else "显示密钥")
                            }
                        },
                        modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    var u = url.trim().trimEnd('/')
                    if (u.isEmpty() || u == "https:/" || u == "http:/" ||
                        u == "https://" || u == "http://") {
                        addrError = "请填写完整地址，例如 https://pan.example.com"
                        return@TextButton
                    }
                    if (!u.startsWith("http")) u = "https://$u"
                    onSave(name.trim().ifEmpty { "我的网盘" }, u, password)
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } })
    }
}

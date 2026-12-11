package de.felixnuesse.disky.scanner

import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import de.felixnuesse.disky.R
import android.net.Uri
import android.os.Environment
import de.felixnuesse.disky.extensions.tag
import de.felixnuesse.disky.model.StorageBranch
import de.felixnuesse.disky.model.StorageLeaf
import de.felixnuesse.disky.model.StoragePrototype
import de.felixnuesse.disky.model.StorageType
import rikka.shizuku.Shizuku
import timber.log.Timber
import java.io.File

/**
 * Optional deep scan: Android 11+ hides other apps' Android/data and Android/obb even from
 * "all files access". Shizuku runs commands as the shell user, which can still list them.
 */
object ShizukuDeepScan {

    const val REQUEST_CODE = 4711
    private val TARGETS = listOf("Android/data", "Android/obb")

    fun isRunning(): Boolean = try { Shizuku.pingBinder() } catch (e: Throwable) { false }

    fun isReady(): Boolean = isRunning() && !Shizuku.isPreV11() &&
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

    /** Asks for Shizuku permission if Shizuku is running and we don't have it yet. */
    fun requestIfNeeded() {
        if (isRunning() && !Shizuku.isPreV11() && !Shizuku.shouldShowRequestPermissionRationale() &&
            Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(REQUEST_CODE)
        }
    }

    /**
     * Replaces the (empty) Android/data and Android/obb branches under [root] with what the shell
     * user sees. Returns bytes found per package name, so app totals can be de-duplicated.
     */
    fun fill(root: StoragePrototype, callback: ScannerCallback?): Map<String, Long> {
        val perPackage = HashMap<String, Long>()
        if (!isReady()) return perPackage
        val storageRoot = Environment.getExternalStorageDirectory().absolutePath.trimEnd('/')
        val rootPath = root.getParentPath().trimEnd('/')

        for (target in TARGETS) {
            val abs = "$storageRoot/$target"
            // Only when the scanned folder contains the target (full scan, or a rescan of Android/...)
            if (abs != rootPath && !abs.startsWith("$rootPath/")) continue
            val relToRoot = abs.removePrefix(rootPath).trim('/')
            val node = if (relToRoot.isEmpty()) root else branchAt(root, relToRoot.split('/'))
            node.clearChildren()
            callback?.currentlyScanning("$abs (Shizuku)")
            try {
                listFiles(abs) { size, rel ->
                    val parts = rel.split('/')
                    val dir = branchAt(node, parts.dropLast(1))
                    val leaf = StorageLeaf(parts.last(), StorageType.FILE, size)
                    // the UI builds a File from this URI for thumbnails; empty = crash
                    leaf.uri = Uri.fromFile(File(abs, rel)).toString()
                    dir.addChildren(leaf)
                    callback?.foundLeaf(size)
                    perPackage.merge(parts.first(), size, Long::plus)
                }
            } catch (e: Exception) {
                Timber.tag(tag()).e(e, "Shizuku deep scan of $abs failed")
            }
        }
        root.getCalculatedSize(true)
        return perPackage
    }

    /**
     * True if [path] is strictly inside an app folder in Android/data or Android/obb, i.e. a
     * place the app itself can't touch but the shell user can. Never the Android/data root.
     */
    fun handles(path: String): Boolean {
        val storageRoot = Environment.getExternalStorageDirectory().absolutePath.trimEnd('/')
        return TARGETS.any { path.startsWith("$storageRoot/$it/") } && !path.contains("/../")
    }

    /** Deletes [path] (file or folder) as the shell user. Returns true on success. */
    fun delete(path: String): Boolean {
        if (!isReady() || !handles(path)) return false
        return try {
            newProcess(arrayOf("rm", "-rf", "--", path)).waitFor() == 0
        } catch (e: Exception) {
            Timber.tag(tag()).e(e, "Shizuku delete of $path failed")
            false
        }
    }

    fun canCopy(path: String): Boolean = handles(path) && isReady()

    /** Copies [path] (file or folder) to Download/disky as the shell user, off the main thread. */
    fun copyToDownloads(context: Context, path: String) {
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        val dest = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath + "/disky"
        Toast.makeText(app, R.string.copy_started, Toast.LENGTH_SHORT).show()
        Thread {
            val ok = handles(path) && isReady() && try {
                newProcess(arrayOf("sh", "-c", "mkdir -p \"$2\" && cp -r -- \"$1\" \"$2/\"", "sh", path, dest)).waitFor() == 0
            } catch (e: Exception) {
                Timber.tag(tag()).e(e, "Shizuku copy of $path failed")
                false
            }
            main.post {
                Toast.makeText(app, if (ok) R.string.copy_done else R.string.copy_failed, Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    /** Empties Android/data/<pkg>/cache as the shell user, then asks for a rescan. */
    fun clearExternalCache(context: Context, pkg: String) {
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        val dir = Environment.getExternalStorageDirectory().absolutePath + "/Android/data/" + pkg + "/cache"
        Thread {
            val ok = isReady() && !pkg.contains('/') && try {
                newProcess(arrayOf("sh", "-c", "cd \"$1\" && rm -rf -- * .[!.]* ..?*; true", "sh", dir)).waitFor() == 0
            } catch (e: Exception) {
                Timber.tag(tag()).e(e, "Clearing $dir failed")
                false
            }
            main.post {
                Toast.makeText(app, if (ok) R.string.cache_cleared else R.string.cache_clear_failed, Toast.LENGTH_SHORT).show()
                if (ok) androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(app)
                    .sendBroadcast(android.content.Intent(de.felixnuesse.disky.background.ScanService.SCAN_REFRESH_REQUESTED))
            }
        }.start()
    }

    private fun branchAt(start: StoragePrototype, names: List<String>): StoragePrototype {
        var node = start
        for (n in names) {
            node = node.getChildren().firstOrNull { it.name == n && it !is StorageLeaf }
                ?: StorageBranch(n, StorageType.FOLDER).also { node.addChildren(it) }
        }
        return node
    }

    /** Runs `find | xargs stat` as shell (toybox `find -exec {} +` dies with E2BIG on big trees) and reports (size, path relative to dir). */
    private fun listFiles(dir: String, onFile: (Long, String) -> Unit) {
        val proc = newProcess(arrayOf("sh", "-c",
            "cd \"$1\" && find . -type f -print0 2>/dev/null | xargs -0 -s 65536 stat -c '%s %n'", "sh", dir))
        proc.inputStream.bufferedReader().forEachLine { line ->
            val sp = line.indexOf(' ')
            if (sp <= 0) return@forEachLine
            val size = line.substring(0, sp).toLongOrNull() ?: return@forEachLine
            val rel = line.substring(sp + 1).removePrefix("./")
            if (rel.isNotEmpty()) onFile(size, rel)
        }
        proc.waitFor()
    }

    // shortcut: Shizuku.newProcess is private in api 13 but still works; a UserService+AIDL is the
    // "proper" route if this ever breaks.
    private fun newProcess(cmd: Array<String>): Process {
        val m = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java)
        m.isAccessible = true
        return m.invoke(null, cmd, null, null) as Process
    }
}

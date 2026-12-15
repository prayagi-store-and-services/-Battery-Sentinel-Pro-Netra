package com.example.update

import android.content.Context
import java.io.File

/** No APK downloader or installer remains. Eco owns app downloads and updates. */
object AppUpdater {
    const val ECO_PACKAGE = "com.prayagi.netraeco"
    internal val LEGACY_WORK_NAMES = listOf("netra_update_check")
    fun retireLegacyUpdater(context: Context) {
        val c = context.applicationContext
        // Some test/disabled-startup contexts have no WorkManager, hence no persisted worker can run there.
        try {
            val wm = androidx.work.WorkManager.getInstance(c)
            LEGACY_WORK_NAMES.forEach { wm.cancelUniqueWork(it) }
        } catch (e: IllegalStateException) {
            android.util.Log.i("UpdaterRetirement", "WorkManager unavailable; legacy worker itself is inert", e)
        }
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.cancel(7430)
        if (android.os.Build.VERSION.SDK_INT >= 26) nm.deleteNotificationChannel("netra_app_update")
        listOf("netra_release_update_cache", "netra_app_update", "verified_update_artifacts").forEach {
            c.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().apply()
        }
        Thread { File(c.cacheDir, "updates").deleteRecursively() }.start()
    }
    const val MIN_ECO_HANDOFF_VERSION = 59L
    const val ECO_PAGE = "https://prayagi-store-and-services.github.io/netra-eco/app/bspn/"
    const val METADATA_URL = "https://api.github.com/repos/prayagi-store-and-services/-Battery-Sentinel-Pro-Netra/releases/latest"
    data class Newer(val code:Long,val name:String)
    fun installedCode(context:Context):Long {
        val p=context.packageManager.getPackageInfo(context.packageName,0)
        return if(android.os.Build.VERSION.SDK_INT>=28)p.longVersionCode else p.versionCode.toLong()
    }
    fun parseNewer(json:String,installed:Long):Newer? {
        val o=org.json.JSONObject(json)
        val codes=Regex("(?m)^versionCode: ([0-9]+)\\r?$").findAll(o.getString("body")).toList()
        require(codes.size==1)
        val code=codes.single().groupValues[1].toLong();require(code>0)
        val name=o.getString("tag_name").removePrefix("v")
        require(name.length in 1..80 && name.none { it.isISOControl() })
        if(code<=installed)return null
        return Newer(code,name)
    }
    /** Metadata only. Never follows or reads artifact fields, never writes an installer file. */
    internal fun readMetadata(input:java.io.InputStream):ByteArray {
        val out=java.io.ByteArrayOutputStream();val b=ByteArray(4096)
        while(true){val n=input.read(b);if(n<0)break;require(out.size()+n<=131072);out.write(b,0,n)}
        return out.toByteArray()
    }
    private const val CACHE_MS=6*60*60*1000L
    /** A failed attempt is retried soon; only verified metadata is cached for six hours. */
    internal const val FAILURE_BACKOFF_MS=15*60*1000L
    private val metadataLock=Any()
    /**
     * Verified metadata is shared across launch and settings checks for six hours.
     * A failed attempt only backs off briefly: one offline launch, or one GitHub
     * rate-limited reply, must not silence update checks for the rest of the day.
     */
    internal fun cachedNewer(context:Context, installed:Long, now:Long, force:Boolean=false, fetch:()->String):Newer? = synchronized(metadataLock) {
        val p=context.getSharedPreferences("eco_version_metadata",Context.MODE_PRIVATE)
        val json=p.getString("json",null)
        val successful=p.getLong("successful",0)
        val failed=p.getLong("failed",0)
        if(!force) {
            if(json!=null && successful>0 && now>=successful && now-successful<CACHE_MS) return@synchronized parseNewer(json,installed)
            if(failed>0 && now>=failed && now-failed<FAILURE_BACKOFF_MS)
                throw java.io.IOException("Version check temporarily unavailable; retry later")
        }
        p.edit().putLong("attempted",now).commit()
        val fresh=try {
            val body=fetch()
            parseNewer(body,0) // Validate before saving; artifact fields are never used.
            body
        } catch(e:Exception) {
            p.edit().putLong("failed",now).commit()
            throw e
        }
        p.edit().putString("json",fresh).putLong("successful",now).putLong("failed",0).commit()
        parseNewer(fresh,installed)
    }
    // Fixed HTTPS API endpoint. Hosting redirects are allowed; no redirect-host allowlist is claimed.
    fun newer(context:Context,force:Boolean=false):Newer? = cachedNewer(context,installedCode(context),System.currentTimeMillis(),force) {
        val connection=java.net.URL(METADATA_URL).openConnection() as javax.net.ssl.HttpsURLConnection
        connection.connectTimeout=10000;connection.readTimeout=10000
        connection.setRequestProperty("Accept","application/vnd.github+json")
        try {
            require(connection.responseCode==200)
            connection.inputStream.use { readMetadata(it) }.toString(Charsets.UTF_8)
        } finally { connection.disconnect() }
    }
    fun openEco(context: Context): Boolean {
        val eco = ecoIntent(context)
        if (eco != null) try { context.startActivity(eco); return true }
        catch (_: android.content.ActivityNotFoundException) { } catch (_: SecurityException) { }
        val browser = browserIntent(context) ?: return false
        return try { context.startActivity(browser); true }
        catch (_: android.content.ActivityNotFoundException) { false } catch (_: SecurityException) { false }
    }
    private fun pageIntent() = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(ECO_PAGE))
        .addCategory(android.content.Intent.CATEGORY_BROWSABLE).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    fun ecoIntent(context: Context): android.content.Intent? {
        val compatible = try {
            val info = context.packageManager.getPackageInfo(ECO_PACKAGE, 0)
            (if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()) >= MIN_ECO_HANDOFF_VERSION
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) { false }
        return if (compatible) pageIntent().setPackage(ECO_PACKAGE) else null
    }
    private fun browserIntent(context: Context): android.content.Intent? {
        val generic = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://"))
            .addCategory(android.content.Intent.CATEGORY_BROWSABLE)
        val handler = context.packageManager.queryIntentActivities(generic,
            android.content.pm.PackageManager.MATCH_DEFAULT_ONLY or android.content.pm.PackageManager.GET_RESOLVED_FILTER).firstOrNull {
            it.filter?.let { f -> f.hasDataScheme("https") && f.countDataAuthorities() == 0 && f.countDataPaths() == 0 } == true &&
                it.activityInfo.exported && it.activityInfo.packageName != ECO_PACKAGE && it.activityInfo.packageName != context.packageName
        } ?: return null
        return pageIntent().setPackage(handler.activityInfo.packageName)
    }
}

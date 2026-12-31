package app.iptv

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.tv.TvContract
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat

// The home screen's top shelf (Skinny Launcher and others read it from the TV's own list): what is on now on the favorites,
// or on the playlist picked in Settings > Top Shelf. The app leaves a list of those channels here, and a small job redoes the row every 15 minutes, also while the app is closed.
private const val SHELF_MOST = 10
private const val SHELF_TRY = 60   // so many shows are looked at to find ten with a picture
private const val SHELF_JOB = 7
private const val SHELF_LEAD = 3 * 60_000L   // a show that ends this soon gives way to the next one
private val shelfLock = Any()

// Settings > Top Shelf: "" = Favorites, "-" = off, else a playlist's id
fun MainActivity.shelfPick(): String = (prefs.getString("shelfSrc", "") ?: "").let { p -> if (p == "-" || sources.any { it.id == p }) p else "" }
fun MainActivity.shelfPickName(): String = shelfPick().let { p -> if (p == "") "Favorites" else if (p == "-") "Off" else sources.first { it.id == p }.name }
fun MainActivity.pickShelf() {
    val now = shelfPick()
    showPanel("Top Shelf", emptyList(), (listOf("" to "Favorites") + sources.map { it.id to it.name } + ("-" to "Off")).map { (id, name) ->
        DBtn(name, C_FIELD, if (id == now) "check" else if (id == "") "star" else if (id == "-") "hide" else "phone") { d -> d.dismiss(); prefs.edit().putString("shelfSrc", id).apply(); if (shelfReady) saveShelf(); ui.invalidate() }
    }, left = 736f)   // beside the Settings panel (36 + 680 + 20), never over it
        .setOnKeyListener { d, k, e -> (k == android.view.KeyEvent.KEYCODE_DPAD_LEFT).also { if (it && e.action == android.view.KeyEvent.ACTION_DOWN) d.dismiss() } }
}
// a whole playlist can hold channels nobody wants on the home screen; a favorite was chosen by hand
private val ADULT = Regex("xxx|adult|porn|erotic|18\\s*\\+|\\+\\s*18|täiskasvan|aikuis|erwachsen", RegexOption.IGNORE_CASE)
private fun MainActivity.shelfChannels(): List<Ch> = when (val p = shelfPick()) {
    "-" -> emptyList()
    "" -> favChannels()
    else -> (chCache[p] ?: if (sources.getOrNull(act)?.id == p) channels else emptyList()).filter { it.url !in hidden && !ADULT.containsMatchIn(it.group) && keysOf(it).isNotEmpty() }.take(300)
}

// call on the main thread, once every playlist is loaded (before that some channels would be missing)
fun MainActivity.saveShelf() {
    if (Build.VERSION.SDK_INT < 26) return
    val chans = JSONArray(); shelfChannels().forEach { c -> chans.put(JSONObject().put("u", hx(c.url)).put("n", c.name).put("l", c.logo).put("s", c.src).put("k", JSONArray(keysOf(c)))) }
    val guides = JSONArray(sources.flatMap { epgUrls(it) }.distinct().map { hx(it) })
    prefs.edit().putString("shelf", JSONObject().put("chans", chans).put("guides", guides).toString()).apply()
    val app = applicationContext
    Thread { updateShelf(app) }.start()
    val js = getSystemService(JobScheduler::class.java)
    try { if (js.getPendingJob(SHELF_JOB) == null) js.schedule(JobInfo.Builder(SHELF_JOB, ComponentName(this, ShelfJob::class.java)).setPeriodic(15 * 60_000L).setPersisted(true).build()) }
    catch (e: RuntimeException) { Log.w("shelf", "no updates in the background", e) }
}

class ShelfJob : JobService() {
    override fun onStartJob(p: JobParameters): Boolean { Thread { updateShelf(applicationContext); jobFinished(p, false) }.start(); return true }
    override fun onStopJob(p: JobParameters) = false
}

private class OnNow(val c: JSONObject, val p: Prog) {
    // three pictures: + "a.jpg" wide, "b.jpg" upright, "c.png" the title. 7: how they are drawn, so older ones are not used again
    val file = "${c.getString("u")}-${p.start}-${hx(p.title + p.img + p.stop)}-7"
    val ids by lazy { showIds(p) }
}

fun updateShelf(ctx: Context) {
    if (Build.VERSION.SDK_INT < 26) return
    synchronized(shelfLock) {
        try { writeShelf(ctx) } catch (e: Exception) { Log.w("shelf", "not updated", e) }   // some TVs have no such list
    }
}

@androidx.annotation.RequiresApi(26)
private fun writeShelf(ctx: Context) {
    val prefs = ctx.getSharedPreferences("p", 0); val o = JSONObject(prefs.getString("shelf", null) ?: return)
    val all = onNow(ctx, o); val dir = File(ctx.cacheDir, "shelf"); dir.mkdirs()
    val sig = all.joinToString("|") { it.file }; val old = prefs.getString("shelfFiles", "")!!.split("|").filter { it.isNotEmpty() }
    if (sig == prefs.getString("shelfSig", null) && old.all { File(dir, it + "c.png").exists() }) return
    val list = ArrayList<OnNow>(); val blank = HashSet<String>(); var whole = true
    for (x in all) {
        if (list.size == SHELF_MOST) break
        if (File(dir, x.file + "c.png").exists()) { list.add(x); continue }
        if (x.p.img in blank) continue   // some guides use one empty picture for hundreds of shows
        try {
            val titled = TITLED.containsMatchIn(x.p.img); val clean = if (WORDLESS.containsMatchIn(x.p.img)) null else textless(x); val b = clean ?: picture(x.p.img)
            if (b == null) blank.add(x.p.img) else { draw(ctx, x, b, null, dir, titled && clean == null); list.add(x) }
        } catch (e: java.io.IOException) { whole = false }
    }
    // no pictures in this guide at all: the channels' logos instead
    if (list.isEmpty() && whole) for (x in all.take(SHELF_MOST)) { draw(ctx, x, null, try { load(x.c.getString("l")) } catch (e: java.io.IOException) { null }, dir); list.add(x) }
    if (list.isEmpty() && !whole) return   // no network: the row stays as it is until the next run
    val cr = ctx.contentResolver
    val channel = cr.query(TvContract.Channels.CONTENT_URI, arrayOf("_id"), null, null, null)?.use { if (it.moveToFirst()) it.getLong(0) else null }
        ?: cr.insert(TvContract.Channels.CONTENT_URI, ContentValues().apply {
            put(TvContract.Channels.COLUMN_TYPE, TvContract.Channels.TYPE_PREVIEW); put(TvContract.Channels.COLUMN_DISPLAY_NAME, "On now")
            put(TvContract.Channels.COLUMN_APP_LINK_INTENT_URI, Intent(ctx, MainActivity::class.java).toUri(Intent.URI_INTENT_SCHEME))
        })?.lastPathSegment?.toLong() ?: return
    cr.delete(TvContract.PreviewPrograms.CONTENT_URI, null, null)   // only our own: the TV lets an app touch nothing else
    list.forEachIndexed { i, x ->
        cr.insert(TvContract.PreviewPrograms.CONTENT_URI, ContentValues().apply {
            put(TvContract.PreviewPrograms.COLUMN_CHANNEL_ID, channel); put(TvContract.PreviewPrograms.COLUMN_TYPE, TvContract.PreviewPrograms.TYPE_CHANNEL)
            put(TvContract.PreviewPrograms.COLUMN_TITLE, x.p.title); put(TvContract.PreviewPrograms.COLUMN_SHORT_DESCRIPTION, x.c.getString("n") + "  ·  " + times(x.p))
            // the same three pictures Stremio gives: a home screen with room for a title shows the wide one with the title over it, others show upright cards
            val at = "content://${ctx.packageName}.shelf/${x.file}"
            put(TvContract.PreviewPrograms.COLUMN_THUMBNAIL_URI, at + "a.jpg"); put(TvContract.PreviewPrograms.COLUMN_LOGO_URI, at + "c.png")
            put(TvContract.PreviewPrograms.COLUMN_POSTER_ART_URI, at + "b.jpg"); put(TvContract.PreviewPrograms.COLUMN_POSTER_ART_ASPECT_RATIO, TvContract.PreviewPrograms.ASPECT_RATIO_2_3)
            // the stream's address can hold a password and other apps can read this list, so only its hash goes in
            put(TvContract.PreviewPrograms.COLUMN_INTENT_URI, Intent(ctx, MainActivity::class.java).putExtra("shelf", x.c.getString("u")).putExtra("src", x.c.getString("s")).toUri(Intent.URI_INTENT_SCHEME))
            put(TvContract.PreviewPrograms.COLUMN_WEIGHT, SHELF_MOST - i); put(TvContract.PreviewPrograms.COLUMN_LIVE, 1)
        })
    }
    // a home screen reads the row now and then, but fetches a picture only when it is shown: those of the last row stay for three more hours
    val keep = list.map { it.file }.toSet(); val now = System.currentTimeMillis()
    dir.listFiles()?.forEach { f -> val n = f.name.dropLast(5); if (n in old) f.setLastModified(now) else if (n !in keep && now - f.lastModified() > 3 * 3600_000L) f.delete() }
    prefs.edit().putString("shelfSig", if (whole) sig else null).putString("shelfFiles", list.joinToString("|") { it.file }).apply()   // a picture could not be had: the next run tries again
}

private fun onNow(ctx: Context, o: JSONObject): List<OnNow> {
    val g = o.getJSONArray("guides"); val guides = List(g.length()) { g.getString(it) }; if (guides.isEmpty()) return emptyList()
    val t = System.currentTimeMillis() + SHELF_LEAD; val chans = o.getJSONArray("chans"); val out = ArrayList<OnNow>()
    val sql = "SELECT s, e, t, i FROM p WHERE ch = ? AND s <= $t AND e > $t AND src IN (" + guides.joinToString(",") { "?" } + ") ORDER BY s DESC LIMIT 1"
    // only to read, and not through EpgDbHelper: a second one of those tries to switch the journal mode while the app is importing a guide
    SQLiteDatabase.openDatabase(ctx.getDatabasePath("epg.db").path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
        for (n in 0 until chans.length()) {
            if (out.size == SHELF_TRY) break
            val c = chans.getJSONObject(n); val ks = c.getJSONArray("k")
            for (k in 0 until ks.length()) {
                val p = db.rawQuery(sql, (listOf(ks.getString(k)) + guides).toTypedArray()).use { q -> if (q.moveToFirst()) Prog(q.getLong(0), q.getLong(1), q.getString(2) ?: "", "", q.getString(3) ?: "") else null } ?: continue
                if (p.title.isNotEmpty()) out.add(OnNow(c, p)); break
            }
        }
    }
    return out.distinctBy { it.p.title + it.p.start }   // the HD twin of a channel shows the same
}

private fun times(p: Prog) = SimpleDateFormat("HH:mm", java.util.Locale.ROOT).let { it.format(p.start) + " – " + it.format(p.stop) }

// Two big sources always have the show's title drawn into the picture: Gracenote's banners (most American guides), such as "p185301_b_h8_ah.jpg", and Roku.
private val GRACENOTE = Regex("/(p\\d+)_b_[hv]\\d+_\\w+\\.jpg")
private val TITLED = Regex(GRACENOTE.pattern + "|^https?://images\\.sr\\.roku\\.com/")
// These never do. Every other guide is unknown: a clean picture is used when there is one, else the guide's own with the title over it.
private val WORDLESS = Regex("^https?://(images\\.metadata\\.sky\\.com|inet-static\\.mw\\.elion\\.ee)/|/p\\d+_i_[hv]\\d+_")
// The same show without words. Gracenote has those under "_i_", but guides do not name them, so the usual names are tried; then Stremio's catalog. Null: there is none.
private fun textless(x: OnNow): Bitmap? {
    val id = GRACENOTE.find(x.p.img)?.groupValues?.get(1)
    if (id != null) for (size in listOf("h8", "h10", "h9")) for (n in listOf("aa", "ab", "ac")) load("http://dtil.tmsimg.com/assets/${id}_i_${size}_$n.jpg?w=1280&h=720")?.let { return it }
    return try { x.ids.firstNotNullOfOrNull { load("https://images.metahub.space/background/medium/$it/img") } } catch (e: Exception) { Log.i("shelf", "no clean picture: $e"); null }
}

// The show's picture for the whole screen, null when the guide only has an empty one. Two big guides name a small copy: their big one is asked for first.
private fun picture(u: String): Bitmap? {
    val big = u.replace(Regex("^(https?://images\\.metadata\\.sky\\.com/.+/16-9/)\\d+$")) { it.groupValues[1] + "1280" }.replace(Regex("^(https?://)inet-static\\.mw\\.elion\\.ee/resized/.+?/filters:[^/]+/(.+)$")) { it.groupValues[1] + it.groupValues[2] }
    if (big != u) try { load(big)?.let { return it } } catch (e: java.io.IOException) {}
    return load(u)?.takeIf { it.width >= 300 }
}
private fun load(u: String): Bitmap? = if (!u.startsWith("http")) null else try { decode(download(u)) } catch (e: java.io.FileNotFoundException) { null }   // the server has no such picture: no use trying again

private fun draw(ctx: Context, x: OnNow, pic: Bitmap?, logo: Bitmap?, dir: File, titled: Boolean = false) {
    save(scene(1280, 720, pic, logo), File(dir, x.file + "a.jpg"))   // Skinny Launcher fills the screen with anything from 1200 wide
    save(scene(480, 720, pic, logo), File(dir, x.file + "b.jpg"))
    save(lettering(ctx, x, titled), File(dir, x.file + "c.png"))   // last: when it is there, all three are
}
private fun save(b: Bitmap, f: File) {
    val part = File(f.path + ".part"); part.outputStream().use { b.compress(if (f.extension == "png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG, 90, it) }; b.recycle()
    if (!part.renameTo(f)) throw java.io.IOException("not saved: " + f.name)
}
private fun scene(w: Int, h: Int, pic: Bitmap?, logo: Bitmap?): Bitmap {
    val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG); val wide = w > h
    fun fill(g: LinearGradient) { paint.shader = g; c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint); paint.shader = null }
    if (pic != null) {
        val k = maxOf(w / pic.width.toFloat(), h / pic.height.toFloat()); val pw = (w / k).toInt(); val ph = (h / k).toInt()
        val left = (pic.width - pw) / 2; val top = (pic.height - ph) / 4   // tall posters: faces are near the top
        c.drawBitmap(pic, Rect(left, top, left + pw, top + ph), RectF(0f, 0f, w.toFloat(), h.toFloat()), paint)
    } else {
        fill(LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), 0xFF2B3350.toInt(), 0xFF12151F.toInt(), Shader.TileMode.CLAMP))
        if (logo != null) { val cx = if (wide) 960f else w / 2f; val k = minOf(360f / logo.width, 220f / logo.height); val lw = logo.width * k; val lh = logo.height * k; c.drawBitmap(logo, null, RectF(cx - lw / 2, 250 - lh / 2, cx + lw / 2, 250 + lh / 2), paint) }
    }
    if (wide) { fill(LinearGradient(0f, 0f, w * .65f, 0f, 0x70000000, 0, Shader.TileMode.CLAMP)); fill(LinearGradient(0f, h * .5f, 0f, h.toFloat(), 0, 0x60000000, Shader.TileMode.CLAMP)) }
    return b
}

// The title as a see-through picture, which the home screen puts over the wide one: LIVE, channel and time, and below them the show's own logo or its name in big letters.
private const val LET_W = 1080   // 1.5 times the room OS 27 has for a title (720 x 230)
private const val LET_H = 345
private const val LET_IN = 10f   // room for the shadow
private fun lettering(ctx: Context, x: OnNow, titled: Boolean): Bitmap {
    val b = Bitmap.createBitmap(LET_W, LET_H, Bitmap.Config.ARGB_8888); val c = Canvas(b)
    // the launcher cuts off empty edges and blows up what is left: two dots nobody can see keep every title the same size
    val dot = Paint().apply { color = 0x1C000000 }; c.drawRect(0f, 0f, 1f, 1f, dot); c.drawRect(LET_W - 1f, LET_H - 1f, LET_W.toFloat(), LET_H.toFloat(), dot)
    val room = LET_W - 2 * LET_IN; val high = 262f
    // shortcut: when the catalog cannot be reached the show keeps its written title until it ends
    val art = if (titled) null else try { x.ids.firstNotNullOfOrNull { id -> load("https://images.metahub.space/logo/medium/$id/img")?.let { readable(it) } } } catch (e: Exception) { Log.i("shelf", "no logo: $e"); null }
    val top: Float
    if (art != null) {
        val k = minOf(room / art.width, high / art.height); val h = art.height * k; top = LET_H - LET_IN - h; val to = RectF(LET_IN, top, LET_IN + art.width * k, top + h)
        val soft = Paint(Paint.ANTI_ALIAS_FLAG).apply { maskFilter = BlurMaskFilter(8 / k, BlurMaskFilter.Blur.NORMAL) }; val at = IntArray(2); val shade = art.extractAlpha(soft, at)
        c.drawBitmap(shade, null, RectF(to.left + at[0] * k, top + at[1] * k + 3, to.left + (at[0] + shade.width) * k, top + (at[1] + shade.height) * k + 3), Paint(Paint.FILTER_BITMAP_FLAG).apply { color = 0x90000000.toInt() })
        c.drawBitmap(art, null, to, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    } else if (titled) top = LET_H.toFloat()   // the title is in the picture already
    else {
        val t = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = -1; typeface = ctx.resources.getFont(R.font.anton); letterSpacing = .01f; setShadowLayer(12f, 0f, 3f, 0x90000000.toInt()) }
        fun lay(s: String) = StaticLayout.Builder.obtain(s, 0, s.length, t, room.toInt()).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).build()
        fun fits(s: String): Boolean { val l = lay(s); return l.lineCount * 1.12f * t.textSize <= high && l.getEllipsisCount(l.lineCount - 1) == 0 && s.split(' ').all { t.measureText(it) <= room } }
        fun size(s: String, least: Float): Boolean { t.textSize = 195f; while (t.textSize > least) { if (fits(s)) return true; t.textSize -= 3f }; return fits(s) }
        val whole = plainTitle(x.p.title).uppercase(); val head = whole.substringBefore(": ")
        val s = if (size(whole, 84f) || head == whole) whole else head.also { size(it, 60f) }   // too long with the episode's name: only the show's
        val l = lay(s); val step = 1.12f * t.textSize; top = LET_H - l.lineCount * step
        for (n in 0 until l.lineCount) {
            val cut = l.getEllipsisCount(n) > 0
            val line = if (cut) s.substring(l.getLineStart(n), l.getLineStart(n) + l.getEllipsisStart(n)).trim() + "…" else s.substring(l.getLineStart(n), l.getLineEnd(n)).trim()
            c.drawText(line, LET_IN, LET_H - (l.lineCount - 1 - n) * step - .136f * t.textSize, t)
        }
    }
    val medium = Typeface.create("sans-serif-medium", Typeface.NORMAL); val base = top - 28f
    val tag = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = -1; textSize = 33f; typeface = Typeface.DEFAULT_BOLD; letterSpacing = .05f }; val tw = tag.measureText("LIVE") + 36
    c.drawRoundRect(RectF(LET_IN, base - 40, LET_IN + tw, base + 13), 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE5383B.toInt() }); c.drawText("LIVE", LET_IN + 18, base - 2, tag)
    val info = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF0F0F0.toInt(); textSize = 45f; typeface = medium; setShadowLayer(9f, 0f, 2f, 0xA0000000.toInt()) }
    val end = "  ·  " + times(x.p); val from = LET_IN + tw + 24
    c.drawText(TextUtils.ellipsize(x.c.getString("n"), info, LET_W - LET_IN - from - info.measureText(end), TextUtils.TruncateAt.END).toString() + end, from, base + 2, info)
    return b
}

// "Name: Episode (3/12)" without the number, and without the word some guides add to films
private fun plainTitle(s: String) = s.replace(Regex("\\s*\\(\\d+(/\\d+)?\\)\\s*$"), "").replace(Regex("\\.\\s*Film$"), "").trim()
private fun same(s: String) = s.lowercase().replace("&", "and").filter { it.isLetterOrDigit() }
private val NOT_A_SHOW = Regex("live|film|movie|news|sports?|football|soccer|basketball|tennis|cricket|golf|rugby|boxing|darts|snooker|cycling|motogp", RegexOption.IGNORE_CASE)

// The show's numbers in Stremio's public catalog, which is only told the title. Only a title that is exactly the same counts: no logo is better than a wrong one.
private fun showIds(p: Prog): List<String> {
    val t = plainTitle(p.title); val cut = t.endsWith("...") || t.endsWith("…"); if (Regex(" vs?\\.? | - ").containsMatchIn(t)) return emptyList()   // a match
    val head = t.substringBefore(": "); val names = listOf(t, head).distinct().filter { same(it).length >= 3 && !NOT_A_SHOW.matches(it.trim()) && !(it == head && it != t && same(it).length < 5) }
    // what is long is a film before it is a series; what is short is never a film. A film's name has no episode after it.
    val tries = (if (p.stop - p.start >= 75 * 60_000L) names.filter { it == t }.map { "movie" to it } else emptyList()) + names.map { "series" to it }
    for ((type, name) in tries) {
        val found = JSONObject(String(download("https://v3-cinemeta.strem.io/catalog/$type/top/search=${Uri.encode(name)}.json"))).optJSONArray("metas") ?: continue
        val ids = (0 until minOf(found.length(), 8)).map { found.getJSONObject(it) }.filter { m -> val n = same(m.optString("name")); n == same(name) || cut && name == t && n.startsWith(same(name)) }.map { it.optString("id") }.filter { it.matches(Regex("tt\\d+")) }
        if (ids.isNotEmpty()) return ids
    }
    return emptyList()
}

// Without its empty edges. Dark logos become white, they would be lost on most pictures; null when that would only leave a white blot.
private fun readable(b: Bitmap): Bitmap? {
    val w = b.width; val h = b.height; val a = IntArray(w * h); b.getPixels(a, 0, w, 0, 0, w, h); var l = w; var t = h; var r = -1; var u = -1; var n = 0; var light = 0L; var bright = 0
    for (y in 0 until h) for (x in 0 until w) {
        val c = a[y * w + x]; if (c ushr 24 <= 24) continue
        if (x < l) l = x; if (x > r) r = x; if (y < t) t = y; u = y
        if (c ushr 24 > 128) { val v = ((c shr 16 and 255) * 30 + (c shr 8 and 255) * 59 + (c and 255) * 11) / 100; n++; light += v; if (v > 160) bright++ }
    }
    if (n == 0) return null
    if (light / n < 90) { if (bright > n / 20 || n > (r - l + 1) * (u - t + 1) * .7f) return null; for (i in a.indices) a[i] = a[i] or 0xFFFFFF }
    return Bitmap.createBitmap(a, t * w + l, w, r - l + 1, u - t + 1, Bitmap.Config.ARGB_8888)
}
private fun download(u: String): ByteArray {
    val c = URL(u).openConnection() as HttpURLConnection; c.connectTimeout = 5000; c.readTimeout = 8000
    try { return c.inputStream.use { it.readBytes() } } finally { c.disconnect() }
}
private fun decode(d: ByteArray): Bitmap? {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeByteArray(d, 0, d.size, o)
    o.inJustDecodeBounds = false; o.inSampleSize = 1; while (o.outWidth / (o.inSampleSize * 2) >= 1280) o.inSampleSize *= 2
    return BitmapFactory.decodeByteArray(d, 0, d.size, o)
}

// hands the pictures, and nothing else, to the home screen
class ShelfPictures : ContentProvider() {
    override fun onCreate() = true
    override fun getType(uri: Uri) = if (uri.path?.endsWith(".png") == true) "image/png" else "image/jpeg"
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val name = uri.lastPathSegment ?: ""
        if (mode != "r" || !name.matches(Regex("[0-9a-f-]+\\.(jpg|png)"))) throw java.io.FileNotFoundException(name)
        return ParcelFileDescriptor.open(File(File(context!!.cacheDir, "shelf"), name), ParcelFileDescriptor.MODE_READ_ONLY)
    }
    override fun query(u: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?) = null
    override fun insert(u: Uri, v: ContentValues?) = null
    override fun update(u: Uri, v: ContentValues?, s: String?, a: Array<String>?) = 0
    override fun delete(u: Uri, s: String?, a: Array<String>?) = 0
}

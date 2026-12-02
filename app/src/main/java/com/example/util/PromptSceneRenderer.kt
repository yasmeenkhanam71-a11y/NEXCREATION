package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import java.util.Random

/**
 * Offline, prompt-aware scene painter. Reads the subject words of the prompt
 * (sun, mountain, cat, car, robot, city, ocean, rocket, ...) and draws them, so
 * different prompts give clearly different pictures. Real AI photos still need an API key.
 */
object PromptSceneRenderer {

    private fun has(p: String, vararg words: String) = words.any { p.contains(it) }

    private val COLOR_WORDS = listOf(
        "red" to 0xFFE53935.toInt(), "blue" to 0xFF1E88E5.toInt(), "green" to 0xFF43A047.toInt(),
        "yellow" to 0xFFFDD835.toInt(), "pink" to 0xFFEC407A.toInt(), "purple" to 0xFF8E24AA.toInt(),
        "orange" to 0xFFFB8C00.toInt(), "black" to 0xFF212121.toInt(), "white" to 0xFFFAFAFA.toInt(),
        "brown" to 0xFF795548.toInt(), "golden" to 0xFFFFC107.toInt(), "gold" to 0xFFFFC107.toInt()
    )

    fun render(prompt: String, style: String, aspectRatio: String): Bitmap {
        val w = when (aspectRatio) { "16:9" -> 1280; "9:16" -> 720; "4:3" -> 1024; "3:4" -> 768; else -> 1024 }
        val h = when (aspectRatio) { "16:9" -> 720; "9:16" -> 1280; "4:3" -> 768; "3:4" -> 1024; else -> 1024 }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val fw = w.toFloat()
        val fh = h.toFloat()
        val u = minOf(fw, fh)
        val p = " " + prompt.lowercase() + " " + style.lowercase() + " "
        val rnd = Random(prompt.hashCode().toLong())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        val space = has(p, "space", "galaxy", "planet", "rocket", "nebula", "astronaut", "orbit", "saturn")
        val night = space || has(p, "night", "moon", "stars", "dark", "cyberpunk", "neon")
        val sunset = has(p, "sunset", "sunrise", "evening", "dusk", "dawn")
        val snow = has(p, "snow", "winter", "ice", "arctic")
        val ocean = has(p, "ocean", "sea", "beach", "wave", "boat", "ship", "fish", "island", "lake", "river")
        val desert = has(p, "desert", "sand", "camel", "dune")
        val city = has(p, "city", "tokyo", "building", "skyscraper", "street", "town", "skyline")
        val mountain = has(p, "mountain", "hill", "nature", "landscape", "volcano", "valley", "snow", "trek")
        val tree = has(p, "tree", "forest", "nature", "garden", "park", "jungle", "wood", "village", "farm")
        val house = has(p, "house", "home", "cottage", "hut", "school", "village", "farm")
        val castle = has(p, "castle", "palace", "fort", "kingdom")
        val sun = has(p, " sun ", "sunny", "sunset", "sunrise", "summer", "day")
        val moon = has(p, "moon", "night", "lunar")

        val subjects = listOf(
            "car" to has(p, " car", "taxi", "vehicle", "truck", "bus "),
            "cat" to has(p, " cat", "kitten"),
            "dog" to has(p, " dog", "puppy"),
            "robot" to has(p, "robot", "android", "droid"),
            "rocket" to has(p, "rocket", "spaceship", "shuttle"),
            "boat" to has(p, "boat", "ship", "sail"),
            "person" to has(p, "boy", "girl", "child", "student", "teacher", "man ", "woman", "person", "kid", "people", "astronaut"),
            "fish" to has(p, "fish"),
            "bird" to has(p, "bird", "eagle", "parrot", "owl", "peacock"),
            "book" to has(p, "book", "study", "education", "exam", "notes")
        )
        val main = subjects.firstOrNull { it.second }?.first
        val recognized = main != null || space || night || sunset || snow || ocean || desert || city ||
            mountain || tree || house || castle || sun || moon ||
            has(p, "flower", "rainbow", "heart", "balloon", "bubble", "cloud", "star")

        var subjColor = 0
        for ((name, col) in COLOR_WORDS) if (has(p, " $name")) { subjColor = col; break }

        // ---------- sky
        val hue = ((prompt.hashCode() and 0x7fffffff) % 360).toFloat()
        val (skyTop, skyBottom) = when {
            space -> Color.rgb(5, 5, 25) to Color.rgb(35, 15, 70)
            night -> Color.rgb(10, 15, 45) to Color.rgb(45, 55, 110)
            sunset -> Color.rgb(88, 60, 140) to Color.rgb(255, 150, 80)
            snow -> Color.rgb(170, 195, 225) to Color.rgb(235, 242, 250)
            !recognized -> Color.HSVToColor(floatArrayOf(hue, 0.55f, 0.55f)) to Color.HSVToColor(floatArrayOf((hue + 40f) % 360f, 0.35f, 0.95f))
            else -> Color.rgb(56, 140, 230) to Color.rgb(190, 225, 250)
        }
        paint.shader = LinearGradient(0f, 0f, 0f, fh, skyTop, skyBottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, fw, fh, paint)
        paint.shader = null

        val gy = if (space && !has(p, "planet surface")) fh * 0.82f else fh * 0.68f

        // ---------- stars
        if (night) {
            paint.color = Color.WHITE
            for (i in 0 until 130) {
                paint.alpha = 90 + rnd.nextInt(165)
                c.drawCircle(rnd.nextFloat() * fw, rnd.nextFloat() * gy, 1.5f + rnd.nextFloat() * 3f, paint)
            }
            paint.alpha = 255
        }
        // ---------- sun / moon
        if ((sun || sunset) && !night) {
            val sx = fw * 0.76f; val sy = if (sunset) gy - u * 0.08f else fh * 0.2f; val sr = u * 0.1f
            paint.shader = RadialGradient(sx, sy, sr * 2.6f, Color.argb(180, 255, 220, 90), Color.TRANSPARENT, Shader.TileMode.CLAMP)
            c.drawCircle(sx, sy, sr * 2.6f, paint); paint.shader = null
            paint.color = Color.rgb(255, 214, 64); c.drawCircle(sx, sy, sr, paint)
        }
        if (moon) {
            val mx = fw * 0.78f; val my = fh * 0.17f; val mr = u * 0.075f
            paint.color = Color.rgb(245, 243, 220); c.drawCircle(mx, my, mr, paint)
            paint.color = skyTop; c.drawCircle(mx + mr * 0.45f, my - mr * 0.1f, mr * 0.9f, paint)
        }
        // ---------- clouds
        if (!night && (has(p, "cloud") || !space)) {
            paint.color = Color.argb(225, 255, 255, 255)
            for (i in 0 until 3) {
                val cx = fw * (0.18f + 0.3f * i) + rnd.nextFloat() * 40f
                val cy = fh * (0.12f + 0.08f * rnd.nextFloat() + 0.04f * i)
                val r = u * 0.045f
                c.drawCircle(cx, cy, r, paint); c.drawCircle(cx + r, cy + 4f, r * 1.2f, paint)
                c.drawCircle(cx + r * 2.1f, cy, r, paint); c.drawRect(cx, cy, cx + r * 2.1f, cy + r * 0.9f, paint)
            }
        }
        // ---------- rainbow
        if (has(p, "rainbow")) {
            val cols = intArrayOf(0xFFE53935.toInt(), 0xFFFB8C00.toInt(), 0xFFFDD835.toInt(), 0xFF43A047.toInt(), 0xFF1E88E5.toInt(), 0xFF8E24AA.toInt())
            paint.style = Paint.Style.STROKE; paint.strokeWidth = u * 0.018f
            for ((i, col) in cols.withIndex()) {
                paint.color = col
                val r = u * (0.42f - i * 0.02f)
                c.drawArc(RectF(fw / 2 - r, gy - r * 0.9f, fw / 2 + r, gy + r * 1.1f), 180f, 180f, false, paint)
            }
            paint.style = Paint.Style.FILL
        }
        // ---------- planet
        if (space && has(p, "planet", "saturn", "galaxy", "space")) {
            val px = fw * 0.3f; val py = fh * 0.28f; val pr = u * 0.12f
            paint.color = if (subjColor != 0) subjColor else Color.rgb(217, 119, 6); c.drawCircle(px, py, pr, paint)
            paint.style = Paint.Style.STROKE; paint.strokeWidth = pr * 0.14f; paint.color = Color.argb(200, 253, 230, 138)
            c.drawOval(RectF(px - pr * 1.7f, py - pr * 0.4f, px + pr * 1.7f, py + pr * 0.4f), paint)
            paint.style = Paint.Style.FILL
        }
        // ---------- mountains
        if (mountain && !space) {
            paint.color = if (snow) Color.rgb(160, 175, 200) else Color.rgb(92, 99, 130)
            val m = Path().apply {
                moveTo(0f, gy); lineTo(fw * 0.22f, gy - u * 0.3f); lineTo(fw * 0.42f, gy)
                lineTo(fw * 0.6f, gy - u * 0.38f); lineTo(fw * 0.85f, gy); lineTo(fw * 0.95f, gy - u * 0.2f); lineTo(fw, gy); close()
            }
            c.drawPath(m, paint)
            paint.color = Color.WHITE
            c.drawPath(Path().apply { moveTo(fw * 0.6f, gy - u * 0.38f); lineTo(fw * 0.54f, gy - u * 0.28f); lineTo(fw * 0.6f, gy - u * 0.3f); lineTo(fw * 0.66f, gy - u * 0.27f); close() }, paint)
        }
        // ---------- skyline
        if (city) {
            var x = 0f
            while (x < fw) {
                val bw = u * (0.06f + rnd.nextFloat() * 0.07f); val bh = u * (0.14f + rnd.nextFloat() * 0.34f)
                paint.color = if (night) Color.rgb(25 + rnd.nextInt(25), 25 + rnd.nextInt(25), 55 + rnd.nextInt(35)) else Color.rgb(90 + rnd.nextInt(40), 100 + rnd.nextInt(40), 125 + rnd.nextInt(40))
                c.drawRect(x, gy - bh, x + bw, gy, paint)
                paint.color = if (night) Color.rgb(250, 220, 110) else Color.argb(160, 255, 255, 255)
                var wy = gy - bh + bw * 0.25f
                while (wy < gy - bw * 0.3f) {
                    var wx = x + bw * 0.18f
                    while (wx < x + bw - bw * 0.25f) { c.drawRect(wx, wy, wx + bw * 0.12f, wy + bw * 0.14f, paint); wx += bw * 0.28f }
                    wy += bw * 0.3f
                }
                x += bw + 4f
            }
        }
        // ---------- ground
        val groundTop: Int; val groundBottom: Int
        when {
            ocean -> { groundTop = Color.rgb(30, 120, 200); groundBottom = Color.rgb(10, 60, 130) }
            desert -> { groundTop = Color.rgb(240, 200, 120); groundBottom = Color.rgb(205, 160, 85) }
            snow -> { groundTop = Color.rgb(250, 252, 255); groundBottom = Color.rgb(205, 220, 240) }
            city -> { groundTop = Color.rgb(70, 72, 85); groundBottom = Color.rgb(40, 42, 55) }
            space -> { groundTop = Color.rgb(60, 55, 80); groundBottom = Color.rgb(25, 22, 40) }
            else -> { groundTop = Color.rgb(80, 175, 80); groundBottom = Color.rgb(40, 110, 55) }
        }
        paint.shader = LinearGradient(0f, gy, 0f, fh, groundTop, groundBottom, Shader.TileMode.CLAMP)
        c.drawRect(0f, gy, fw, fh, paint); paint.shader = null
        if (ocean) {
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 3f; paint.color = Color.argb(130, 255, 255, 255)
            var y = gy + 24f
            while (y < fh) {
                val path = Path(); path.moveTo(0f, y); var x = 0f
                while (x < fw) { path.quadTo(x + 30f, y - 12f, x + 60f, y); x += 60f }
                c.drawPath(path, paint); y += 38f
            }
            paint.style = Paint.Style.FILL
        }
        // ---------- trees
        if (tree && !ocean && !space) {
            for (i in 0 until 4) {
                val tx = fw * (0.08f + 0.27f * i) + rnd.nextFloat() * 30f; val ty = gy + u * 0.03f; val th = u * (0.16f + rnd.nextFloat() * 0.06f)
                paint.color = Color.rgb(110, 75, 45); c.drawRect(tx - th * 0.07f, ty - th * 0.5f, tx + th * 0.07f, ty, paint)
                paint.color = if (snow) Color.rgb(230, 240, 245) else Color.rgb(30 + rnd.nextInt(30), 120 + rnd.nextInt(50), 50)
                c.drawCircle(tx, ty - th * 0.7f, th * 0.38f, paint); c.drawCircle(tx - th * 0.25f, ty - th * 0.5f, th * 0.28f, paint); c.drawCircle(tx + th * 0.25f, ty - th * 0.5f, th * 0.28f, paint)
            }
        }
        // ---------- house / castle
        if (house && !castle && !ocean && !space) {
            val hx = fw * 0.2f; val hy = gy + u * 0.04f; val hw = u * 0.22f; val hh = u * 0.14f
            paint.color = Color.rgb(235, 200, 150); c.drawRect(hx, hy - hh, hx + hw, hy, paint)
            paint.color = Color.rgb(176, 58, 46); c.drawPath(Path().apply { moveTo(hx - 10f, hy - hh); lineTo(hx + hw / 2, hy - hh - u * 0.1f); lineTo(hx + hw + 10f, hy - hh); close() }, paint)
            paint.color = Color.rgb(110, 75, 45); c.drawRect(hx + hw * 0.42f, hy - hh * 0.55f, hx + hw * 0.62f, hy, paint)
            paint.color = Color.rgb(160, 215, 250); c.drawRect(hx + hw * 0.1f, hy - hh * 0.75f, hx + hw * 0.3f, hy - hh * 0.45f, paint)
        }
        if (castle) {
            val cx = fw * 0.5f; val cy = gy + u * 0.03f; val cw = u * 0.34f; val ch = u * 0.2f
            paint.color = Color.rgb(170, 170, 185); c.drawRect(cx - cw / 2, cy - ch, cx + cw / 2, cy, paint)
            for (t in listOf(-1, 1)) {
                val tx = cx + t * cw / 2
                c.drawRect(tx - cw * 0.08f, cy - ch * 1.45f, tx + cw * 0.08f, cy, paint)
                paint.color = Color.rgb(176, 58, 46); c.drawPath(Path().apply { moveTo(tx - cw * 0.11f, cy - ch * 1.45f); lineTo(tx, cy - ch * 1.8f); lineTo(tx + cw * 0.11f, cy - ch * 1.45f); close() }, paint)
                paint.color = Color.rgb(170, 170, 185)
            }
            paint.color = Color.rgb(70, 50, 40); c.drawRoundRect(RectF(cx - cw * 0.08f, cy - ch * 0.5f, cx + cw * 0.08f, cy), 20f, 20f, paint)
        }
        // ---------- flowers / heart / balloon / bubbles
        if (has(p, "flower", "garden", "rose", "tulip")) {
            for (i in 0 until 6) {
                val fx = fw * (0.1f + 0.15f * i); val fy = gy + u * (0.08f + 0.05f * (i % 2))
                paint.color = Color.rgb(60, 140, 60); c.drawRect(fx - 2f, fy - u * 0.07f, fx + 2f, fy, paint)
                paint.color = if (subjColor != 0) subjColor else intArrayOf(0xFFEC407A.toInt(), 0xFFFDD835.toInt(), 0xFFE53935.toInt())[i % 3]
                for (k in 0 until 5) { val a = Math.toRadians(k * 72.0); c.drawCircle(fx + (Math.cos(a) * u * 0.018f).toFloat(), fy - u * 0.07f + (Math.sin(a) * u * 0.018f).toFloat(), u * 0.015f, paint) }
                paint.color = Color.rgb(253, 216, 53); c.drawCircle(fx, fy - u * 0.07f, u * 0.011f, paint)
            }
        }
        if (has(p, "heart", "love")) {
            val hx = fw * 0.5f; val hy = fh * 0.3f; val s = u * 0.12f
            paint.color = if (subjColor != 0) subjColor else Color.rgb(233, 30, 99)
            c.drawCircle(hx - s * 0.5f, hy, s * 0.55f, paint); c.drawCircle(hx + s * 0.5f, hy, s * 0.55f, paint)
            c.drawPath(Path().apply { moveTo(hx - s * 1.02f, hy + s * 0.2f); lineTo(hx, hy + s * 1.3f); lineTo(hx + s * 1.02f, hy + s * 0.2f); close() }, paint)
        }
        if (has(p, "balloon")) {
            for (i in 0 until 3) {
                val bx = fw * (0.25f + 0.25f * i); val by = fh * (0.3f + 0.04f * i)
                paint.color = intArrayOf(0xFFE53935.toInt(), 0xFF1E88E5.toInt(), 0xFFFDD835.toInt())[i]
                c.drawOval(RectF(bx - u * 0.05f, by - u * 0.065f, bx + u * 0.05f, by + u * 0.065f), paint)
                paint.color = Color.argb(200, 255, 255, 255); paint.strokeWidth = 3f; c.drawLine(bx, by + u * 0.065f, bx, by + u * 0.2f, paint)
            }
        }
        if (has(p, "bubble")) {
            paint.style = Paint.Style.STROKE; paint.strokeWidth = 3f; paint.color = Color.argb(200, 255, 255, 255)
            for (i in 0 until 25) c.drawCircle(rnd.nextFloat() * fw, rnd.nextFloat() * gy, 12f + rnd.nextFloat() * 50f, paint)
            paint.style = Paint.Style.FILL
        }

        // ---------- main subject (centre, standing on the ground)
        val cx = fw * 0.5f
        val base = gy + u * 0.16f
        val s = u * 0.2f
        when (main) {
            "car" -> {
                paint.color = if (subjColor != 0) subjColor else Color.rgb(229, 57, 53)
                c.drawRoundRect(RectF(cx - s * 1.3f, base - s * 0.75f, cx + s * 1.3f, base - s * 0.2f), 30f, 30f, paint)
                c.drawRoundRect(RectF(cx - s * 0.75f, base - s * 1.3f, cx + s * 0.75f, base - s * 0.6f), 40f, 40f, paint)
                paint.color = Color.rgb(190, 225, 250); c.drawRoundRect(RectF(cx - s * 0.6f, base - s * 1.2f, cx + s * 0.6f, base - s * 0.68f), 25f, 25f, paint)
                for (wx in listOf(-0.75f, 0.75f)) { paint.color = Color.rgb(30, 30, 35); c.drawCircle(cx + s * wx, base - s * 0.2f, s * 0.3f, paint); paint.color = Color.LTGRAY; c.drawCircle(cx + s * wx, base - s * 0.2f, s * 0.13f, paint) }
            }
            "cat", "dog" -> {
                val fur = if (subjColor != 0) subjColor else if (main == "cat") Color.rgb(255, 170, 60) else Color.rgb(160, 110, 70)
                paint.color = fur
                c.drawOval(RectF(cx - s * 0.8f, base - s * 1.1f, cx + s * 0.8f, base), paint)
                c.drawCircle(cx, base - s * 1.3f, s * 0.6f, paint)
                if (main == "cat") {
                    for (d in listOf(-1, 1)) c.drawPath(Path().apply { moveTo(cx + d * s * 0.55f, base - s * 1.55f); lineTo(cx + d * s * 0.5f, base - s * 2.1f); lineTo(cx + d * s * 0.12f, base - s * 1.8f); close() }, paint)
                } else {
                    paint.color = Color.rgb(100, 65, 40)
                    for (d in listOf(-1, 1)) c.drawOval(RectF(cx + d * s * 0.55f - s * 0.2f, base - s * 1.7f, cx + d * s * 0.55f + s * 0.2f, base - s * 1.0f), paint)
                }
                paint.color = Color.WHITE; c.drawCircle(cx - s * 0.22f, base - s * 1.35f, s * 0.13f, paint); c.drawCircle(cx + s * 0.22f, base - s * 1.35f, s * 0.13f, paint)
                paint.color = Color.BLACK; c.drawCircle(cx - s * 0.22f, base - s * 1.35f, s * 0.06f, paint); c.drawCircle(cx + s * 0.22f, base - s * 1.35f, s * 0.06f, paint)
                paint.color = Color.rgb(236, 120, 150); c.drawCircle(cx, base - s * 1.18f, s * 0.07f, paint)
            }
            "robot" -> {
                paint.color = if (subjColor != 0) subjColor else Color.rgb(120, 144, 156)
                c.drawRoundRect(RectF(cx - s * 0.7f, base - s * 1.5f, cx + s * 0.7f, base - s * 0.1f), 30f, 30f, paint)
                c.drawRoundRect(RectF(cx - s * 0.55f, base - s * 2.4f, cx + s * 0.55f, base - s * 1.6f), 25f, 25f, paint)
                paint.strokeWidth = 6f; c.drawLine(cx, base - s * 2.4f, cx, base - s * 2.8f, paint)
                paint.color = Color.rgb(255, 82, 82); c.drawCircle(cx, base - s * 2.85f, s * 0.08f, paint)
                paint.color = Color.rgb(0, 229, 255); c.drawCircle(cx - s * 0.22f, base - s * 2.05f, s * 0.12f, paint); c.drawCircle(cx + s * 0.22f, base - s * 2.05f, s * 0.12f, paint)
                paint.color = Color.rgb(55, 71, 79); c.drawRect(cx - s * 0.35f, base - s * 1.25f, cx + s * 0.35f, base - s * 0.9f, paint)
            }
            "rocket" -> {
                val ry = if (space) fh * 0.5f else base
                paint.color = Color.rgb(255, 160, 0); c.drawPath(Path().apply { moveTo(cx - s * 0.2f, ry); lineTo(cx, ry + s * 0.8f); lineTo(cx + s * 0.2f, ry); close() }, paint)
                paint.color = Color.rgb(240, 240, 245); c.drawRoundRect(RectF(cx - s * 0.35f, ry - s * 1.8f, cx + s * 0.35f, ry), 60f, 60f, paint)
                paint.color = if (subjColor != 0) subjColor else Color.rgb(229, 57, 53)
                c.drawPath(Path().apply { moveTo(cx - s * 0.35f, ry - s * 1.3f); lineTo(cx, ry - s * 2.3f); lineTo(cx + s * 0.35f, ry - s * 1.3f); close() }, paint)
                c.drawPath(Path().apply { moveTo(cx - s * 0.35f, ry - s * 0.3f); lineTo(cx - s * 0.7f, ry + s * 0.1f); lineTo(cx - s * 0.35f, ry); close() }, paint)
                c.drawPath(Path().apply { moveTo(cx + s * 0.35f, ry - s * 0.3f); lineTo(cx + s * 0.7f, ry + s * 0.1f); lineTo(cx + s * 0.35f, ry); close() }, paint)
                paint.color = Color.rgb(100, 181, 246); c.drawCircle(cx, ry - s * 1.1f, s * 0.15f, paint)
            }
            "boat" -> {
                val by = if (ocean) gy + u * 0.1f else base
                paint.color = Color.rgb(110, 75, 45); c.drawPath(Path().apply { moveTo(cx - s * 1.1f, by - s * 0.5f); lineTo(cx + s * 1.1f, by - s * 0.5f); lineTo(cx + s * 0.7f, by); lineTo(cx - s * 0.7f, by); close() }, paint)
                paint.strokeWidth = 6f; c.drawLine(cx, by - s * 0.5f, cx, by - s * 2.0f, paint)
                paint.color = if (subjColor != 0) subjColor else Color.WHITE
                c.drawPath(Path().apply { moveTo(cx + 8f, by - s * 1.95f); lineTo(cx + s * 0.9f, by - s * 0.65f); lineTo(cx + 8f, by - s * 0.65f); close() }, paint)
            }
            "person" -> {
                paint.color = Color.rgb(255, 205, 160); c.drawCircle(cx, base - s * 1.85f, s * 0.35f, paint)
                paint.color = if (subjColor != 0) subjColor else Color.rgb(66, 133, 244)
                c.drawRoundRect(RectF(cx - s * 0.45f, base - s * 1.45f, cx + s * 0.45f, base - s * 0.5f), 30f, 30f, paint)
                paint.color = Color.rgb(55, 71, 120); c.drawRect(cx - s * 0.4f, base - s * 0.55f, cx - s * 0.05f, base, paint); c.drawRect(cx + s * 0.05f, base - s * 0.55f, cx + s * 0.4f, base, paint)
                paint.color = Color.rgb(60, 40, 30); c.drawArc(RectF(cx - s * 0.37f, base - s * 2.25f, cx + s * 0.37f, base - s * 1.55f), 180f, 180f, true, paint)
            }
            "fish" -> {
                val fy = if (ocean) gy + u * 0.12f else base - s
                paint.color = if (subjColor != 0) subjColor else Color.rgb(255, 143, 0)
                c.drawOval(RectF(cx - s * 0.9f, fy - s * 0.45f, cx + s * 0.7f, fy + s * 0.45f), paint)
                c.drawPath(Path().apply { moveTo(cx + s * 0.6f, fy); lineTo(cx + s * 1.2f, fy - s * 0.45f); lineTo(cx + s * 1.2f, fy + s * 0.45f); close() }, paint)
                paint.color = Color.WHITE; c.drawCircle(cx - s * 0.5f, fy - s * 0.1f, s * 0.1f, paint); paint.color = Color.BLACK; c.drawCircle(cx - s * 0.5f, fy - s * 0.1f, s * 0.05f, paint)
            }
            "bird" -> {
                paint.style = Paint.Style.STROKE; paint.strokeWidth = 9f; paint.color = if (subjColor != 0) subjColor else Color.rgb(40, 40, 60)
                for (k in 0 until 3) { val bx = fw * (0.3f + 0.2f * k); val by = fh * (0.28f + 0.05f * (k % 2)); c.drawArc(RectF(bx - 45f, by - 25f, bx, by + 25f), 200f, 140f, false, paint); c.drawArc(RectF(bx, by - 25f, bx + 45f, by + 25f), 200f, 140f, false, paint) }
                paint.style = Paint.Style.FILL
            }
            "book" -> {
                paint.color = if (subjColor != 0) subjColor else Color.rgb(25, 118, 210)
                c.drawPath(Path().apply { moveTo(cx, base - s * 0.9f); lineTo(cx - s * 1.2f, base - s * 0.7f); lineTo(cx - s * 1.2f, base - s * 0.05f); lineTo(cx, base - s * 0.25f); close() }, paint)
                c.drawPath(Path().apply { moveTo(cx, base - s * 0.9f); lineTo(cx + s * 1.2f, base - s * 0.7f); lineTo(cx + s * 1.2f, base - s * 0.05f); lineTo(cx, base - s * 0.25f); close() }, paint)
                paint.color = Color.WHITE; paint.strokeWidth = 4f
                for (k in 1..4) { c.drawLine(cx - s * 1.0f, base - s * (0.7f - k * 0.1f), cx - s * 0.1f, base - s * (0.85f - k * 0.1f), paint); c.drawLine(cx + s * 0.1f, base - s * (0.85f - k * 0.1f), cx + s * 1.0f, base - s * (0.7f - k * 0.1f), paint) }
            }
        }

        // ---------- caption band (shows the prompt was understood)
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = fw / 26f; isFakeBoldText = true }
        val words = prompt.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        val lines = mutableListOf<String>(); var cur = ""
        for (wd in words) {
            val t = if (cur.isEmpty()) wd else "$cur $wd"
            if (capPaint.measureText(t) > fw * 0.9f) { lines.add(cur); cur = wd } else cur = t
        }
        if (cur.isNotEmpty()) lines.add(cur)
        val shown = lines.take(3).toMutableList()
        if (lines.size > 3) shown[2] = shown[2].take(40) + "…"
        val lineH = capPaint.textSize * 1.25f
        val bandH = lineH * shown.size + 24f
        if (shown.isNotEmpty()) {
            paint.color = Color.argb(150, 0, 0, 0); c.drawRect(0f, fh - bandH, fw, fh, paint)
            shown.forEachIndexed { i, ln -> c.drawText(ln, fw * 0.05f, fh - bandH + 12f + lineH * (i + 1) - capPaint.textSize * 0.2f, capPaint) }
        }
        return bmp
    }
}

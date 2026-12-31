package com.example.mykeyboard

import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import java.io.File

class ThemeActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("kb", MODE_PRIVATE) }
    private val active by lazy { File(filesDir, "background") }
    private val saved by lazy { File(filesDir, "pictures").apply { mkdirs() } }
    private lateinit var scroll: ScrollView

    private val names = listOf(
        "Midnight Purple", "Electric Blue", "Royal Gold", "Pink Neon", "Blood Red",
        "Galaxy Dark", "Sakura Dream", "Matrix Hacker", "Icy Cyan", "Dark Crimson",
        "Anime Black", "Winter Frost", "Neon Green", "Rose Gold", "Sunset Dream",
        "Dark Angel", "Horror Red", "Cyberpunk", "Sakura Night", "Dragon Fire",
        "Starry Night", "Aqua Dream"
    )

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (active.exists() && saved.list().isNullOrEmpty()) active.copyTo(File(saved, "first"))
        scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#080611")) }
        setContentView(scroll)
        draw()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun draw() {
        val y = scroll.scrollY
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(22), dp(16), dp(30))
        }
        page.addView(TextView(this).apply {
            text = "‹   VAMPIRE KEYBOARD"
            textSize = 23f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(5))
            setOnClickListener { finish() }
        })
        page.addView(TextView(this).apply {
            text = "THEME GALLERY  •  FIND YOUR VIBE"
            textSize = 11f
            letterSpacing = .13f
            setTextColor(Color.parseColor("#D36BFF"))
            setPadding(0, 0, 0, dp(18))
        })

        val current = if (active.exists()) -1 else prefs.getInt("theme", 0)
        page.addView(section("MY BACKGROUNDS", "Use your own image as a keyboard background"))
        val mine = mutableListOf(tile(null, "＋  Add picture", false) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1)
        })
        saved.listFiles()?.sortedBy { it.name }?.forEach { file ->
            val chosen = current == -1 && file.name == prefs.getString("picture", "first")
            val view = tile(load(file), file.nameWithoutExtension.take(16), chosen) { use(file) }
            view.setOnLongClickListener {
                file.delete()
                if (chosen) active.delete()
                Toast.makeText(this, "Picture removed", Toast.LENGTH_SHORT).show()
                draw()
                true
            }
            mine.add(view)
        }
        grid(page, mine)

        page.addView(section("VAMPIRE ARTWORK", "22 illustrated keyboard backgrounds"))
        grid(page, (0 until Themes.ART).map { i ->
            tile(art(i), names.getOrElse(i) { "Theme ${i + 1}" }, i == current) {
                active.delete()
                prefs.edit().putInt("theme", i).apply()
                draw()
            }
        })

        val colorsEnd = Themes.ART + Themes.colors.size
        page.addView(section("SOLID COLOURS", "Clean, minimal colour combinations"))
        grid(page, (Themes.ART until colorsEnd).map { i ->
            tile(art(i), colorName(i - Themes.ART), i == current) {
                active.delete(); prefs.edit().putInt("theme", i).apply(); draw()
            }
        })
        page.addView(section("GRADIENTS", "Smooth colour blends with a dark finish"))
        grid(page, (colorsEnd until Themes.ART + Themes.extra.size).map { i ->
            tile(art(i), "Gradient ${i - colorsEnd + 1}", i == current) {
                active.delete(); prefs.edit().putInt("theme", i).apply(); draw()
            }
        })

        page.addView(TextView(this).apply {
            text = "Tap a theme to apply it • Long-press your pictures to remove"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#8E7D9F"))
            setPadding(0, dp(20), 0, dp(5))
        })
        scroll.removeAllViews()
        scroll.addView(page)
        scroll.post { scroll.scrollTo(0, y) }
    }

    private fun section(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(2), dp(14), 0, dp(8))
        addView(TextView(context).apply {
            text = title
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .06f
            setTextColor(Color.WHITE)
        })
        addView(TextView(context).apply {
            text = subtitle
            textSize = 11f
            setTextColor(Color.parseColor("#9F8DAF"))
            setPadding(0, dp(3), 0, 0)
        })
    }

    private fun colorName(i: Int) = listOf(
        "Pearl Mint", "Deep Teal", "Clean Blue", "Steel Blue", "Ruby", "Emerald",
        "Ocean", "Sky Blue", "Violet Black", "Purple Bloom", "Graphite", "Coffee",
        "Slate", "Forest", "Deep Ocean", "Indigo", "Crimson", "Amber"
    ).getOrElse(i) { "Colour ${i + 1}" }

    private fun art(i: Int): Bitmap? {
        if (i >= Themes.ART) return Themes.paint(i)
        val id = resources.getIdentifier("theme_$i", "drawable", packageName)
        return if (id == 0) null else BitmapFactory.decodeResource(
            resources, id, BitmapFactory.Options().apply { inSampleSize = 2 })
    }

    private fun load(file: File) =
        BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = 4 })

    private fun grid(page: LinearLayout, tiles: List<FrameLayout>) {
        val width = (resources.displayMetrics.widthPixels - dp(32)) / 2
        tiles.chunked(2).forEach { line ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            line.forEach { tile ->
                row.addView(tile, LinearLayout.LayoutParams(0, width * 3 / 4, 1f)
                    .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
            if (line.size == 1) row.addView(android.view.View(this), LinearLayout.LayoutParams(0, width * 3 / 4, 1f))
            page.addView(row)
        }
    }

    private fun tile(picture: Bitmap?, title: String, chosen: Boolean, click: () -> Unit) =
        FrameLayout(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1A1027"))
                cornerRadius = dp(16).toFloat()
                setStroke(dp(if (chosen) 2 else 1),
                    if (chosen) Color.parseColor("#E36AFF") else Color.parseColor("#54336B"))
            }
            clipToOutline = true
            if (picture != null) addView(ImageView(context).apply {
                setImageBitmap(picture)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }, FrameLayout.LayoutParams(-1, -1))
            else addView(TextView(context).apply {
                text = "＋"
                textSize = 38f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#D36BFF"))
            }, FrameLayout.LayoutParams(-1, -1))
            addView(TextView(context).apply {
                text = if (chosen) "✓  $title" else title
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(dp(5), dp(8), dp(5), dp(8))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(0x00000000, 0xE6000000.toInt())
                ).apply { cornerRadius = dp(12).toFloat() }
            }, FrameLayout.LayoutParams(-1, dp(42), Gravity.BOTTOM))
            setOnClickListener { click() }
        }

    private fun use(file: File) {
        file.copyTo(active, true)
        prefs.edit().putString("picture", file.name).apply()
        draw()
    }

    @Deprecated("Simple picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data
        if (requestCode != 1 || resultCode != RESULT_OK || uri == null) return
        val file = File(saved, System.currentTimeMillis().toString())
        contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { input.copyTo(it) } }
        if (file.exists()) use(file)
    }
}

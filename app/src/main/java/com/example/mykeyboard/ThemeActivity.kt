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
    private val active by lazy { File(filesDir, "background") } // picture in use
    private val saved by lazy { File(filesDir, "pictures").apply { mkdirs() } }
    private lateinit var scroll: ScrollView

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (active.exists() && saved.list().isNullOrEmpty()) active.copyTo(File(saved, "first"))
        scroll = ScrollView(this).apply { setBackgroundColor(Color.parseColor("#0E0816")) }
        setContentView(scroll)
        draw()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.WHITE)
        setPadding(dp(4), dp(16), dp(4), dp(8))
    }

    private fun draw() {
        val y = scroll.scrollY
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(32), dp(12), dp(32))
        }
        page.addView(label("←  Theme", 26f).apply { setOnClickListener { finish() } })

        val current = if (active.exists()) -1 else prefs.getInt("theme", 0)
        val inUse = prefs.getString("picture", "first")

        page.addView(label("My themes", 15f))
        val mine = mutableListOf(tile(null, "+", false) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1)
        })
        saved.listFiles()?.sortedBy { it.name }?.forEach { file ->
            val chosen = current == -1 && file.name == inUse
            val view = tile(load(file), if (chosen) "✓" else "", chosen) { use(file) }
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

        fun section(title: String, indices: IntRange) {
            page.addView(label(title, 15f))
            grid(page, indices.map { i ->
                tile(art(i), if (i == current) "✓" else "", i == current) {
                    active.delete()
                    prefs.edit().putInt("theme", i).apply()
                    draw()
                }
            })
        }
        val colorsEnd = Themes.ART + Themes.colors.size
        section("Vampire", 0 until Themes.ART)
        section("Colors", Themes.ART until colorsEnd)
        section("Gradients", colorsEnd until Themes.ART + Themes.extra.size)

        scroll.removeAllViews()
        scroll.addView(page)
        scroll.post { scroll.scrollTo(0, y) }
    }

    private fun art(i: Int): Bitmap? {
        if (i >= Themes.ART) return Themes.paint(i)
        val id = resources.getIdentifier("theme_$i", "drawable", packageName)
        return BitmapFactory.decodeResource(resources, id, BitmapFactory.Options().apply { inSampleSize = 2 })
    }

    private fun load(file: File) =
        BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = 4 })

    private fun grid(page: LinearLayout, tiles: List<FrameLayout>) {
        val width = (resources.displayMetrics.widthPixels - dp(24)) / 3
        tiles.chunked(3).forEach { line ->
            val row = LinearLayout(this)
            line.forEach {
                row.addView(it, LinearLayout.LayoutParams(width - dp(8), width * 2 / 3)
                    .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
            page.addView(row)
        }
    }

    private fun tile(picture: Bitmap?, mark: String, chosen: Boolean, click: () -> Unit) =
        FrameLayout(this).apply {
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1C1230"))
                cornerRadius = dp(14).toFloat()
            }
            clipToOutline = true
            if (picture != null) addView(ImageView(context).apply {
                setImageBitmap(picture)
                scaleType = ImageView.ScaleType.CENTER_CROP
            })
            addView(TextView(context).apply {
                text = mark
                textSize = 28f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                if (chosen) background = GradientDrawable().apply {
                    setColor(0x66000000)
                    setStroke(dp(3), Color.parseColor("#A855F7"))
                    cornerRadius = dp(14).toFloat()
                }
            })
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

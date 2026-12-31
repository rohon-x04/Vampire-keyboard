package com.example.mykeyboard

import android.graphics.*

// Plain colour and gradient themes. They come after the 22 artwork themes.
object Themes {
    const val ART = 22
    private fun solid(bg: String, accent: String, text: String = "#FFFFFF", key: String = "#000000") =
        listOf(bg, key, bg, accent, text)
    private fun blend(top: String, bottom: String) = listOf(top, "#000000", bottom, "#FFFFFF", "#FFFFFF")

    val colors = listOf(
        solid("#ECEFF1", "#00897B", "#16181D", "#FFFFFF"), solid("#263238", "#4DB6AC"),
        solid("#FAFAFA", "#1A73E8", "#16181D", "#FFFFFF"), solid("#37393F", "#8AB4F8"),
        solid("#B71C2B", "#FF8A95"), solid("#43A047", "#B9F6CA"),
        solid("#00796B", "#64FFDA"), solid("#1565C0", "#82B1FF"), solid("#000000", "#A855F7", "#FFFFFF", "#181818")
    )
    val gradients = listOf(
        blend("#1A0B5C", "#B33AA8"), blend("#111111", "#555555"), blend("#2D1B18", "#795548"),
        blend("#263238", "#607D8B"), blend("#004D40", "#009688"), blend("#0D47A1", "#1E88E5"),
        blend("#1A2A4A", "#3D6A99"), blend("#4A0010", "#D62848"), blend("#3E1F00", "#FF8F00")
    )
    val extra = colors + gradients

    fun paint(index: Int): Bitmap {
        val t = extra[index - ART]
        val bitmap = Bitmap.createBitmap(300, 210, Bitmap.Config.ARGB_8888)
        val end = if (index - ART >= colors.size) t[2] else t[0]
        val paint = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, 210f, Color.parseColor(t[0]), Color.parseColor(end), Shader.TileMode.CLAMP)
        }
        Canvas(bitmap).drawRect(0f, 0f, 300f, 210f, paint)
        return bitmap
    }
}

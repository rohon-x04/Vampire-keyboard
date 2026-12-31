package com.example.mykeyboard

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.*

/** A dedicated settings screen for the keyboard preferences used by KeyboardService. */
class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("kb", MODE_PRIVATE) }
    private val bg = Color.parseColor("#080611")
    private val panel = Color.parseColor("#171024")
    private val accent = Color.parseColor("#C65CFF")
    private val muted = Color.parseColor("#B8A9C9")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(30))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { setBackgroundColor(bg); addView(page) }
        page.addView(TextView(this).apply {
            text = "‹   KEYBOARD SETTINGS"
            textSize = 23f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(6))
            setOnClickListener { finish() }
        })
        page.addView(TextView(this).apply {
            text = "PERSONALISE YOUR TYPING EXPERIENCE"
            textSize = 11f
            letterSpacing = .13f
            setTextColor(accent)
            setPadding(0, 0, 0, dp(20))
        })

        page.addView(section("TYPING", "Smart typing and input behaviour"))
        setting(page, "Number row", "Show a number row above the letters", "numbers", false)
        setting(page, "Auto capitalisation", "Capitalise the first letter of a sentence", "autocap", true)
        setting(page, "Double-space full stop", "Insert a period after two spaces", "period", false)

        page.addView(section("FEEDBACK", "Choose how the keyboard responds"))
        setting(page, "Key sound", "Play a sound when a key is pressed", "sound", false)
        setting(page, "Vibration", "Use a light haptic response", "vibrate", true)
        setting(page, "Press animation", "Animate keys when pressed", "anim", true)

        page.addView(section("APPEARANCE", "Fine-tune your keyboard style"))
        setting(page, "Glass UI", "Use a translucent glass-like toolbar", "glass", false)
        setting(page, "RGB glow", "Enable colourful key glow effects", "rgb", false)
        setting(page, "Big letters", "Make key labels larger", "big", false)
        choice(page, "Key shape", "shape", listOf("Rounded", "Pill", "Square"), 0)
        slider(page, "Key height", "height", 42, 66, 50, "dp")
        slider(page, "Key spacing", "gap", 1, 4, 2, "dp")

        page.addView(section("THEMES", "Change the look of your keyboard"))
        page.addView(button("🎨   OPEN THEME GALLERY") {
            startActivity(android.content.Intent(this, ThemeActivity::class.java))
        })
        page.addView(section("KEYBOARD TOOLBAR", "Choose the order of buttons shown above your keys"))
        page.addView(TextView(this).apply {
            text = "Use the arrows to move buttons. Your layout is saved automatically."
            textSize = 11f
            setTextColor(muted)
            setPadding(dp(2), 0, 0, dp(9))
        })
        val toolbarList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(toolbarList, match())
        renderToolbarOrder(toolbarList)
        page.addView(button("↺   RESET TOOLBAR ORDER") {
            prefs.edit().remove("toolbar_order").apply()
            renderToolbarOrder(toolbarList)
        })

        page.addView(TextView(this).apply {
            text = "Settings are saved automatically and apply to the keyboard the next time it redraws."
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(dp(8), dp(18), dp(8), dp(4))
        })
        setContentView(scroll)
    }

    private val toolbarItems = listOf(
        "language" to "🌐  Language", "font" to "𝑨  Font styles",
        "target" to "⇄  Translate target", "translate" to "Translate",
        "speak" to "🔊  Text to speech", "theme" to "🎨  Themes",
        "emoji" to "😀  Emoji", "clipboard" to "📋  Clipboard",
        "left" to "◀  Cursor left", "right" to "▶  Cursor right",
        "select" to "Select all", "copy" to "Copy",
        "shortcuts" to "⚡  Shortcuts", "tools" to "🧰  Tools",
        "paste" to "Paste", "settings" to "⚙  Settings"
    )

    private fun renderToolbarOrder(container: LinearLayout) {
        container.removeAllViews()
        val defaultOrder = toolbarItems.map { it.first }
        val stored = prefs.getString("toolbar_order", defaultOrder.joinToString(",")).orEmpty()
            .split(",").filter { id -> defaultOrder.contains(id) }.distinct()
        val order = (stored + defaultOrder).distinct().toMutableList()
        order.forEachIndexed { index, id ->
            val title = toolbarItems.first { it.first == id }.second
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(7), dp(8), dp(7))
                background = card()
            }
            row.addView(TextView(this).apply {
                text = "${index + 1}.  $title"
                textSize = 13f
                setTextColor(Color.WHITE)
            }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(TextView(this).apply {
                text = "▲"
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(accent)
                setPadding(dp(9), dp(7), dp(9), dp(7))
                isEnabled = index > 0
                alpha = if (index > 0) 1f else .3f
                setOnClickListener {
                    val item = order.removeAt(index)
                    order.add(index - 1, item)
                    prefs.edit().putString("toolbar_order", order.joinToString(",")).apply()
                    renderToolbarOrder(container)
                }
            })
            row.addView(TextView(this).apply {
                text = "▼"
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(accent)
                setPadding(dp(9), dp(7), dp(9), dp(7))
                isEnabled = index < order.lastIndex
                alpha = if (index < order.lastIndex) 1f else .3f
                setOnClickListener {
                    val item = order.removeAt(index)
                    order.add(index + 1, item)
                    prefs.edit().putString("toolbar_order", order.joinToString(",")).apply()
                    renderToolbarOrder(container)
                }
            })
            container.addView(row, match().apply { bottomMargin = dp(5) })
        }
    }

    private fun section(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(2), dp(15), 0, dp(7))
        addView(TextView(context).apply {
            text = title; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .07f; setTextColor(Color.WHITE)
        })
        addView(TextView(context).apply {
            text = subtitle; textSize = 11f; setTextColor(muted); setPadding(0, dp(3), 0, 0)
        })
    }

    private fun setting(parent: LinearLayout, title: String, subtitle: String, key: String, default: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(11), dp(10), dp(11))
            background = card()
        }
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(TextView(this).apply {
            text = title; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        })
        labels.addView(TextView(this).apply {
            text = subtitle; textSize = 10f; setTextColor(muted); setPadding(0, dp(3), 0, 0)
        })
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(Switch(this).apply {
            isChecked = prefs.getBoolean(key, default)
            buttonTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        })
        parent.addView(row, match().apply { bottomMargin = dp(7) })
    }

    private fun choice(parent: LinearLayout, title: String, key: String, values: List<String>, default: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(12), dp(12)); background = card()
        }
        row.addView(TextView(this).apply {
            text = title; textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@SettingsActivity, android.R.layout.simple_spinner_dropdown_item, values)
            setSelection(prefs.getInt(key, default).coerceIn(values.indices))
            onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    prefs.edit().putInt(key, position).apply()
                }
            }
        }
        row.addView(spinner, LinearLayout.LayoutParams(dp(130), -2))
        parent.addView(row, match().apply { bottomMargin = dp(7) })
    }

    private fun slider(parent: LinearLayout, title: String, key: String, min: Int, max: Int, default: Int, unit: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(8)); background = card()
        }
        val label = TextView(this).apply { textSize = 13f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) }
        val seek = SeekBar(this).apply {
            this.max = max - min
            progress = (prefs.getInt(key, default).coerceIn(min, max) - min)
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
        }
        fun update(v: Int) { label.text = "$title: $v $unit" }
        update(min + seek.progress)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = min + progress; update(value)
                if (fromUser) prefs.edit().putInt(key, value).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        box.addView(label); box.addView(seek)
        parent.addView(box, match().apply { bottomMargin = dp(7) })
    }

    private fun button(text: String, click: () -> Unit) = TextView(this).apply {
        this.text = text; gravity = Gravity.CENTER; textSize = 14f
        typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        setPadding(dp(14), dp(15), dp(14), dp(15))
        background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#7A1AB0"), Color.parseColor("#C42A83"), Color.parseColor("#5A20B5"))).apply {
            cornerRadius = dp(16).toFloat(); setStroke(dp(1), accent)
        }
        setOnClickListener { click() }
    }

    private fun card() = GradientDrawable().apply {
        setColor(panel); cornerRadius = dp(15).toFloat(); setStroke(dp(1), Color.parseColor("#54336B"))
    }
    private fun match() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}

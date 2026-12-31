package com.example.mykeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : Activity() {
    private val bg = Color.parseColor("#080611")
    private val panel = Color.parseColor("#171024")
    private val accent = Color.parseColor("#C65CFF")
    private val pink = Color.parseColor("#FF4FA3")
    private val muted = Color.parseColor("#B8A9C9")
    private lateinit var shortcuts: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kb", MODE_PRIVATE)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(bg)
            addView(page)
        }

        page.addView(TextView(this).apply {
            text = "🦇  VAMPIRE KEYBOARD"
            textSize = 25f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            letterSpacing = .025f
        })
        page.addView(TextView(this).apply {
            text = "TYPE IN STYLE  •  DARK MODE EDITION"
            textSize = 11f
            letterSpacing = .18f
            setTextColor(accent)
            setPadding(0, dp(5), 0, dp(18))
        })

        val status = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = card("#211333", accent, 22)
            setPadding(dp(16), dp(15), dp(16), dp(15))
        }
        status.addView(TextView(this).apply {
            text = "✓"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#7B2BC4"))
                setStroke(dp(1), accent)
            }
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        })
        val statusText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(13), 0, 0, 0) }
        statusText.addView(TextView(this).apply {
            text = "Keyboard is Ready!"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        statusText.addView(TextView(this).apply {
            text = if (prefs.getBoolean("enabled_hint", false)) "Vampire Keyboard active" else "Enable it to start typing with style"
            textSize = 12f
            setTextColor(muted)
            setPadding(0, dp(4), 0, 0)
        })
        status.addView(statusText, LinearLayout.LayoutParams(0, -2, 1f))
        status.addView(TextView(this).apply { text = "🦇"; textSize = 28f })
        page.addView(status, match().apply { bottomMargin = dp(18) })

        page.addView(section("QUICK SETUP", "Get your keyboard ready"))
        val actions = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(actionCard("⌨", "Enable keyboard", "Allow keyboard access") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, weighted())
        row1.addView(actionCard("🎨", "Choose keyboard", "Set as your input") {
            getSystemService(InputMethodManager::class.java).showInputMethodPicker()
        }, weighted().apply { leftMargin = dp(8) })
        actions.addView(row1)
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(actionCard("▧", "Background", "Choose your picture") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1)
        }, weighted())
        row2.addView(actionCard("⌫", "Remove picture", "Restore theme artwork") {
            File(filesDir, "background").delete()
            Toast.makeText(this@MainActivity, "Custom background removed", Toast.LENGTH_SHORT).show()
        }, weighted().apply { leftMargin = dp(8) })
        actions.addView(row2)
        page.addView(actions, match().apply { bottomMargin = dp(20) })

        page.addView(section("TEST YOUR KEYBOARD", "Try your current layout"))
        val test = EditText(this).apply {
            hint = "Type something here..."
            setHintTextColor(muted)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(false)
            minLines = 1
            maxLines = 3
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = card("#130D1E", accent, 16)
        }
        page.addView(test, match().apply { bottomMargin = dp(20) })

        page.addView(section("CREATE A SHORTCUT", "Save a phrase for quick typing"))
        val name = edit("Shortcut name, e.g. Morning")
        val phrase = edit("Text to type")
        page.addView(name, match().apply { bottomMargin = dp(8) })
        page.addView(phrase, match().apply { bottomMargin = dp(10) })
        page.addView(glowButton("✦   SAVE SHORTCUT") {
            val items = JSONArray(prefs.getString("shortcuts", "[]"))
            val label = name.text.toString().trim()
            val value = phrase.text.toString()
            if (label.isEmpty() || value.isEmpty() || items.length() >= 16) {
                Toast.makeText(this, "Enter a name and text (maximum 16 shortcuts)", Toast.LENGTH_SHORT).show()
            } else {
                items.put(JSONObject().put("name", label).put("text", value))
                prefs.edit().putString("shortcuts", items.toString()).apply()
                name.text.clear(); phrase.text.clear()
                refreshShortcuts(prefs)
                Toast.makeText(this, "Shortcut saved", Toast.LENGTH_SHORT).show()
            }
        }, match().apply { bottomMargin = dp(20) })

        page.addView(section("YOUR SHORTCUTS", "Tap delete to remove a saved phrase"))
        shortcuts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(shortcuts, match())

        page.addView(glowButton("🦇   EXPLORE 22+ THEMES     ›") {
            startActivity(Intent(this, ThemeActivity::class.java))
        }, match().apply { topMargin = dp(22); bottomMargin = dp(18) })

        page.addView(glowButton("⚙   KEYBOARD SETTINGS     ›") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }, match().apply { bottomMargin = dp(12) })

        page.addView(TextView(this).apply {
            text = "VAMPIRE KEYBOARD  •  MADE FOR YOUR STYLE"
            textSize = 10f
            gravity = Gravity.CENTER
            letterSpacing = .12f
            setTextColor(Color.parseColor("#766783"))
            setPadding(0, dp(12), 0, dp(8))
        })
        setContentView(scroll)
        refreshShortcuts(prefs)
    }

    private fun refreshShortcuts(prefs: android.content.SharedPreferences) {
        shortcuts.removeAllViews()
        val items = JSONArray(prefs.getString("shortcuts", "[]"))
        if (items.length() == 0) {
            shortcuts.addView(TextView(this).apply {
                text = "No shortcuts yet"
                setTextColor(muted)
                textSize = 13f
                setPadding(dp(4), dp(8), 0, dp(8))
            })
        }
        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            shortcuts.addView(glowButton("✕   Delete  •  ${item.optString("name")}") {
                val latest = JSONArray(prefs.getString("shortcuts", "[]"))
                latest.remove(i)
                prefs.edit().putString("shortcuts", latest.toString()).apply()
                refreshShortcuts(prefs)
            }, match().apply { bottomMargin = dp(7) })
        }
    }

    private fun section(title: String, subtitle: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(2), 0, 0, dp(10))
        addView(TextView(context).apply {
            text = title
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = .08f
            setTextColor(Color.WHITE)
        })
        addView(TextView(context).apply {
            text = subtitle
            textSize = 11f
            setTextColor(muted)
            setPadding(0, dp(3), 0, 0)
        })
    }

    private fun actionCard(icon: String, title: String, subtitle: String, click: () -> Unit) =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(13), dp(10), dp(13))
            background = card("#171024", Color.parseColor("#7136A1"), 18)
            addView(TextView(context).apply {
                text = icon
                textSize = 24f
                setTextColor(accent)
            })
            addView(TextView(context).apply {
                text = title
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                setPadding(0, dp(6), 0, dp(3))
            })
            addView(TextView(context).apply {
                text = subtitle
                textSize = 10f
                setTextColor(muted)
            })
            isClickable = true
            isFocusable = true
            setOnClickListener { click() }
        }

    private fun edit(hintText: String) = EditText(this).apply {
        hint = hintText
        setHintTextColor(muted)
        setTextColor(Color.WHITE)
        textSize = 14f
        setPadding(dp(16), dp(13), dp(16), dp(13))
        background = card("#130D1E", Color.parseColor("#4D286A"), 15)
    }

    private fun glowButton(label: String, click: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setPadding(dp(14), dp(15), dp(14), dp(15))
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#7A1AB0"), Color.parseColor("#C42A83"), Color.parseColor("#5A20B5"))
        ).apply {
            cornerRadius = dp(17).toFloat()
            setStroke(dp(1), accent)
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { click() }
    }

    private fun card(fill: String, stroke: Int, radius: Int) = GradientDrawable().apply {
        setColor(Color.parseColor(fill))
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }
    private fun match() = LinearLayout.LayoutParams(-1, -2)
    private fun weighted() = LinearLayout.LayoutParams(0, dp(104), 1f)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    @Deprecated("Simple picker callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val uri = data?.data
        if (requestCode != 1 || resultCode != RESULT_OK || uri == null) return
        contentResolver.openInputStream(uri)?.use { input ->
            File(filesDir, "background").outputStream().use { input.copyTo(it) }
        }
        Toast.makeText(this, "Picture saved. Reopen the keyboard.", Toast.LENGTH_SHORT).show()
    }
}

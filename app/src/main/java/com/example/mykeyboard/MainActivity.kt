package com.example.mykeyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import android.widget.TextView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.ScrollView
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        root.addView(Button(this).apply {
            text = "1. Enable keyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "2. Choose keyboard"
            setOnClickListener {
                getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            }
        })
        root.addView(Button(this).apply {
            text = "Choose background picture"
            setOnClickListener {
                startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1)
            }
        })
        root.addView(Button(this).apply {
            text = "Remove picture"
            setOnClickListener { File(filesDir, "background").delete() }
        })
        root.addView(Button(this).apply {
            text = "🎨 Themes"
            setOnClickListener { startActivity(Intent(this@MainActivity, ThemeActivity::class.java)) }
        })
        root.addView(EditText(this).apply { hint = "3. Test here" })
        val name = EditText(this).apply { hint = "Shortcut name, e.g. Morning"; maxLines = 1 }
        val phrase = EditText(this).apply { hint = "Text to type" }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val prefs = getSharedPreferences("kb", MODE_PRIVATE)
        fun saved() = JSONArray(prefs.getString("shortcuts", "[]"))
        fun refresh() {
            list.removeAllViews()
            val items = saved()
            for (i in 0 until items.length()) {
                list.addView(Button(this).apply {
                    text = "Delete: " + items.getJSONObject(i).getString("name")
                    setOnClickListener {
                        val now = saved()
                        now.remove(i)
                        prefs.edit().putString("shortcuts", now.toString()).apply()
                        refresh()
                    }
                })
            }
            style(list)
        }
        root.addView(name)
        root.addView(phrase)
        root.addView(Button(this).apply {
            text = "Save shortcut"
            setOnClickListener {
                val items = saved()
                val label = name.text.toString().trim()
                if (label.isEmpty() || phrase.text.isEmpty() || items.length() >= 16) {
                    Toast.makeText(context, "Fill both boxes (16 shortcuts at most)", Toast.LENGTH_SHORT).show()
                } else {
                    items.put(JSONObject().put("name", label).put("text", phrase.text.toString()))
                    prefs.edit().putString("shortcuts", items.toString()).apply()
                    name.text.clear()
                    phrase.text.clear()
                    refresh()
                }
            }
        })
        root.addView(list)
        refresh()
        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#12080A"))
            addView(root)
        })
        root.addView(TextView(this).apply {
            text = "🦇 Vampire Keyboard"
            textSize = 26f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 32)
        }, 0)
        style(root)
    }

    private fun style(group: LinearLayout) {
        for (i in 0 until group.childCount) {
            val view = group.getChildAt(i)
            if (view is LinearLayout) style(view)
            val card = GradientDrawable().apply { cornerRadius = 32f }
            if (view is EditText) {
                card.setColor(Color.parseColor("#2B1418"))
                view.setTextColor(Color.WHITE)
                view.setHintTextColor(Color.parseColor("#A08A8E"))
                view.setPadding(36, 32, 36, 32)
            } else if (view is Button) {
                card.setColor(Color.parseColor("#C62842"))
                view.setTextColor(Color.WHITE)
                view.isAllCaps = false
                view.stateListAnimator = null
            } else continue
            view.background = card
            (view.layoutParams as LinearLayout.LayoutParams).setMargins(0, 12, 0, 12)
        }
    }

    // style() also runs after shortcut buttons are rebuilt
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

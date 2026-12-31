package com.example.mykeyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.KeyEvent
import android.content.ClipboardManager
import android.widget.LinearLayout
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.widget.Toast
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import android.media.AudioManager
import android.util.Base64
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.StateListAnimator
import android.content.Intent
import org.json.JSONArray
import java.security.SecureRandom
import java.io.File
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.drawable.LayerDrawable
import kotlin.random.Random
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable

// To add a language: code, label, 3 normal rows, 3 shifted rows
class Lang(val code: String, val label: String, val rows: List<String>, val shifted: List<String> = rows.map { it.uppercase() })

private val qwerty = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
private val languages = listOf(
    Lang("en", "English", qwerty),
    Lang("hi", "हिन्दी", listOf("ौैाीूबहगदजड", "ोे्िुपरकतचट", "ंमनवलसय"), listOf("औऐआईऊभङघधझढ", "ओएअइउफऱखथछठ", "ँणऋशषळञ")),
    Lang("bn", "বাংলা", listOf("ৌৈাীূবহগদজড", "োে্িুপরকতচট", "ংমনবলসয়"), listOf("ঔঐআঈঊভঙঘধঝঢ", "ওএঅইউফড়খথছঠ", "ঁণঋশষৎঞ")),
    Lang("pa", "ਪੰਜਾਬੀ", listOf("ੌੈਾੀੂਬਹਗਦਜਡ", "ੋੇ੍ਿੁਪਰਕਤਚਟ", "ੰਮਨਵਲਸਯ"), listOf("ਔਐਆਈਊਭਙਘਧਝਢ", "ਓਏਅਇਉਫੜਖਥਛਠ", "ਂਣੱਸ਼ਖ਼ਜ਼ਞ")),
    Lang("ur", "اردو", listOf("قوعرتےءیہپ", "اسدفگحجکل", "زشچطبنم"), listOf("ْؤٰڑٹَئِۃُ", "آصڈًغھضخٗ", "ذژثظںٍّ")),
    Lang("ar", "العربية", listOf("ضصثقفغعهخحج", "شسيبلاتنمكط", "ئءؤرىةوزظ"), listOf("َُِّْٰ؟،؛ـ!", "أإآلاذدپچگ", "ًٌٍ«»")),
    Lang("ru", "Русский", listOf("йцукенгшщзх", "фывапролджэ", "ячсмитьбю")),
    Lang("es", "Español", listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")),
    Lang("fr", "Français", listOf("azertyuiop", "qsdfghjklm", "wxcvbn"))
)
private val targets = listOf("en", "hi", "bn", "ur", "ar", "ru", "es", "fr", "de", "ta", "te", "mr", "gu", "kn", "zh", "ja", "ko", "pt")

// Fills the keyboard with the picture without stretching it
class CropDrawable(private val bitmap: Bitmap, private val dim: Int) : Drawable() {
    override fun draw(canvas: Canvas) {
        if (bounds.isEmpty) return
        val scale = maxOf(bounds.width().toFloat() / bitmap.width, bounds.height().toFloat() / bitmap.height)
        val w = (bounds.width() / scale).toInt()
        val h = (bounds.height() / scale).toInt()
        val x = (bitmap.width - w) / 2
        val y = (bitmap.height - h) / 2
        canvas.drawBitmap(bitmap, Rect(x, y, x + w, y + h), bounds, null)
        canvas.drawColor(dim shl 24)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(filter: ColorFilter?) {}
    @Deprecated("Required by Drawable")
    override fun getOpacity() = PixelFormat.OPAQUE
}

// Unicode start points for A and a
private val fonts = listOf("𝐁𝐨𝐥𝐝" to (0x1D400 to 0x1D41A), "𝑩𝑰" to (0x1D468 to 0x1D482),
    "𝓢𝓬𝓻" to (0x1D4D0 to 0x1D4EA), "𝕱𝖗𝖆" to (0x1D56C to 0x1D586), "𝖲𝖺𝗇𝗌" to (0x1D5A0 to 0x1D5BA),
    "𝗦𝗕" to (0x1D5D4 to 0x1D5EE), "𝘚𝘐" to (0x1D608 to 0x1D622), "𝙎𝘽𝙄" to (0x1D63C to 0x1D656),
    "𝙼𝚘𝚗𝚘" to (0x1D670 to 0x1D68A), "Ｗｉｄｅ" to (0xFF21 to 0xFF41), "Ⓒⓘⓡ" to (0x24B6 to 0x24D0))

class KeyboardService : InputMethodService() {
    // Theme: background, key, special key, accent, text
    // background, key, special key, neon, text
    // background, key, special key, neon, text
    private val themes = listOf(
        listOf("#1B0638", "#090711", "#1B0638", "#A855F7", "#FFFFFF"),
        listOf("#03152F", "#090711", "#03152F", "#00C8FF", "#FFFFFF"),
        listOf("#241400", "#090711", "#241400", "#FFD34E", "#FFFFFF"),
        listOf("#31051F", "#090711", "#31051F", "#FF3BBF", "#FFFFFF"),
        listOf("#2B0309", "#090711", "#2B0309", "#FF263F", "#FFFFFF"),
        listOf("#090B2E", "#090711", "#090B2E", "#8B5CFF", "#FFFFFF"),
        listOf("#35102C", "#090711", "#35102C", "#FF91CE", "#FFFFFF"),
        listOf("#001D0B", "#090711", "#001D0B", "#20FF72", "#FFFFFF"),
        listOf("#062331", "#090711", "#062331", "#6FFAFF", "#FFFFFF"),
        listOf("#260409", "#090711", "#260409", "#FF3D36", "#FFFFFF"),
        listOf("#090710", "#090711", "#090710", "#B68AFF", "#FFFFFF"),
        listOf("#071C36", "#090711", "#071C36", "#8EDCFF", "#FFFFFF"),
        listOf("#061D08", "#090711", "#061D08", "#42FF4D", "#FFFFFF"),
        listOf("#2B1018", "#090711", "#2B1018", "#FFB08C", "#FFFFFF"),
        listOf("#35112A", "#090711", "#35112A", "#FF9B70", "#FFFFFF"),
        listOf("#130B2D", "#090711", "#130B2D", "#B79AFF", "#FFFFFF"),
        listOf("#1C0306", "#090711", "#1C0306", "#FF4141", "#FFFFFF"),
        listOf("#18052E", "#090711", "#18052E", "#00E5FF", "#FFFFFF"),
        listOf("#190B2C", "#090711", "#190B2C", "#FF79C8", "#FFFFFF"),
        listOf("#2B0803", "#090711", "#2B0803", "#FF7A18", "#FFFFFF"),
        listOf("#080D2B", "#090711", "#080D2B", "#8C7BFF", "#FFFFFF"),
        listOf("#03252C", "#090711", "#03252C", "#31E8E8", "#FFFFFF")
    ) + Themes.extra
    private var art: Pair<Int, Bitmap>? = null

    private fun themeArt(): Bitmap {
        art?.let { if (it.first == theme) return it.second }
        if (theme >= Themes.ART) return Themes.paint(theme).also { art = theme to it }
        val id = resources.getIdentifier("theme_$theme", "drawable", packageName)
        return BitmapFactory.decodeResource(resources, id).also { art = theme to it }
    }
    private var theme = 0
    private var capsLock = false
    private var lastShift = 0L
    private var lastSpace = 0L
    private val prefs by lazy { getSharedPreferences("kb", MODE_PRIVATE) }
    private fun on(name: String) = prefs.getBoolean(name, name == "vibrate" || name == "autocap" || name == "anim")
    private var hasPicture = false
    private var panel = 0 // 0 letters, 1 emoji, 2 clipboard
    private val clips = mutableListOf<String>() // kept in memory only
    private val emojis = listOf("😀 😂 🤣 😊 😍 😘 😎 🤔", "😢 😭 😡 🥺 😴 🤯 🥳 😇",
        "👍 👎 👏 🙏 💪 👀 🤝 ✌️", "❤️ 💔 🔥 ✨ 🎉 🚀 👑 🌹")
    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        val clip = getSystemService(ClipboardManager::class.java).primaryClip
        // Skip anything marked sensitive, such as copied passwords
        val sensitive = clip?.description?.extras?.getBoolean("android.content.extra.IS_SENSITIVE") == true
        val text = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
        if (!sensitive && !isPassword() && !text.isNullOrBlank()) {
            clips.remove(text)
            clips.add(0, text)
            if (clips.size > 5) clips.removeAt(clips.lastIndex)
        }
    }
    private fun color(i: Int) = Color.parseColor(themes[theme][i])
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private var shift = false
    private var symbols = false
    private var style = 0 // 0 normal, 1 small caps, 2+ fonts
    private var lang = 0
    private var target = 1
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val smallCaps = "ᴀʙᴄᴅᴇғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀsᴛᴜᴠᴡxʏᴢ"

    private lateinit var root: LinearLayout

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setOnApplyWindowInsetsListener { v, insets ->
                @Suppress("DEPRECATION")
                v.setPadding(dp(3), dp(6), dp(3), dp(6) + insets.systemWindowInsetBottom)
                insets
            }
        }
        draw()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        theme = prefs.getInt("theme", 0).coerceIn(themes.indices)
        capsLock = false
        symbols = false
        autoCaps()
        lang = prefs.getInt("language_index", lang).coerceIn(languages.indices)
        style = prefs.getInt("text_style", style).coerceIn(0, fonts.size + 1)
        panel = 0
        draw()
    }

    private fun draw() {
        root.removeAllViews()
        glows.clear()
        val picture = File(filesDir, "background")
        val bitmap = if (picture.exists()) BitmapFactory.decodeFile(picture.path,
            BitmapFactory.Options().apply { inSampleSize = 2 }) else null
        hasPicture = bitmap != null
        // Your own picture wins; otherwise the theme artwork, darkened so keys stay readable
        root.background = CropDrawable(bitmap ?: themeArt(), if (bitmap != null || theme >= Themes.ART) 0 else 0x66)
        // The toolbar order is user-configurable from Settings. Unknown/duplicate IDs are ignored.
        val toolbarActions = mapOf<String, Pair<String, () -> Unit>>(
            "language" to (languages[lang].label to { panel = if (panel == 10) 0 else 10; draw() }),
            "font" to ((when (style) { 0 -> "Aa"; 1 -> "ᴀᴀ"; else -> fonts[style - 2].first }) to { panel = if (panel == 9) 0 else 9; draw() }),
            "target" to ("→${targets[target]}" to { target = (target + 1) % targets.size; draw() }),
            "translate" to ("Translate" to { translate() }),
            "speak" to ("🔊" to { speak() }),
            "theme" to ("🎨" to { openThemes() }),
            "emoji" to ((if (panel == 1) "ABC" else "😀") to { panel = if (panel == 1) 0 else 1; draw() }),
            "clipboard" to ((if (panel == 2) "ABC" else "📋") to { panel = if (panel == 2) 0 else 2; draw() }),
            "left" to ("◀" to { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT) }),
            "right" to ("▶" to { sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT) }),
            "select" to ("All" to { currentInputConnection?.performContextMenuAction(android.R.id.selectAll) }),
            "copy" to ("Copy" to { currentInputConnection?.performContextMenuAction(android.R.id.copy) }),
            "shortcuts" to ("⚡" to { panel = if (panel == 7) 0 else 7; draw() }),
            "tools" to ("🧰" to { panel = if (panel == 3) 0 else 3; draw() }),
            "paste" to ("Paste" to { currentInputConnection?.performContextMenuAction(android.R.id.paste) }),
            "settings" to ("⚙" to { startActivity(Intent(this, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) })
        )
        val defaultToolbar = "language,font,target,translate,speak,theme,emoji,clipboard,left,right,select,copy,shortcuts,tools,paste,settings"
        val configured = prefs.getString("toolbar_order", defaultToolbar).orEmpty()
            .split(",").filter { it in toolbarActions }.distinct()
        val toolbarIds = (configured + defaultToolbar.split(",")).distinct()
        toolbarIds.chunked(8).take(2).forEach { ids ->
            val row = newRow()
            ids.forEach { id ->
                val item = toolbarActions[id] ?: return@forEach
                key(row, item.first, if (id == "language" || id == "translate") 1.45f else 1f, item.second)
            }
        }
        if (panel == 1) {
            emojis.forEach { line ->
                val row = newRow()
                line.split(" ").forEach { e -> key(row, e) { currentInputConnection?.commitText(e, 1) } }
            }
            val last = newRow()
            key(last, "ABC") { panel = 0; draw() }
            key(last, "space", 3f) { currentInputConnection?.commitText(" ", 1) }
            key(last, "⌫") { backspace() }
            return
        }
        if (panel == 2) {
            if (clips.isEmpty()) key(newRow(), "Nothing copied yet") {}
            val visible = if (isPassword()) emptyList<String>() else clips
            visible.forEach { clip ->
                key(newRow(), clip.replace("\n", " ").take(35)) { currentInputConnection?.commitText(clip, 1) }
            }
            val last = newRow()
            key(last, "ABC") { panel = 0; draw() }
            key(last, "Clear") { clips.clear(); draw() }
            return
        }
        if (panel == 3) { toolPanel(); return }
        if (panel == 9) { fontPanel(); return }
        if (panel == 10) { languagePanel(); return }
        if (on("numbers") && !symbols) {
            val numbers = newRow()
            "1234567890".forEach { n -> key(numbers, n.toString()) { currentInputConnection?.commitText(n.toString(), 1) } }
        }
        if (panel == 8) { lookPanel(); return }
        if (panel == 5) { extraPanel(); return }
        if (panel == 6) { symbolPanel(); return }
        if (panel == 7) { shortcutPanel(); return }
        val rows = if (symbols) listOf("1234567890", "@#$%&-+()", "*\"':;!?")
                   else if (shift) languages[lang].shifted else languages[lang].rows
        rows.forEachIndexed { i, chars ->
            val row = newRow()
            if (i == 1) row.setPadding(dp(12), 0, dp(12), 0)
            if (i == 2) key(row, if (capsLock) "⇪" else if (shift) "⬆" else "⇧", 1.5f) {
                val now = System.currentTimeMillis()
                capsLock = !capsLock && shift && now - lastShift < 400
                shift = capsLock || !shift
                lastShift = now
                draw()
            }
            chars.forEach { c ->
                val shown = c
                key(row, shown.toString()) {
                    currentInputConnection?.commitText(styled(shown), 1)
                    if (!capsLock) { val was = shift; autoCaps(); if (was != shift) draw() }
                }
            }
            if (i == 2) key(row, "⌫", 1.5f) { backspace() }
        }
        val bottom = newRow()
        key(bottom, if (symbols) "ABC" else "?123", 1.5f) { symbols = !symbols; draw() }
        key(bottom, ",") { currentInputConnection?.commitText(",", 1) }
        key(bottom, "space", 4f) { space() }
        key(bottom, ".") { currentInputConnection?.commitText(".", 1) }
        key(bottom, "⏎", 1.5f) { sendKeyChar('\n') }
    }


    private fun languagePanel() {
        val heading = newRow()
        key(heading, "‹ ABC", 1f) { panel = 0; draw() }
        key(heading, "CHOOSE LANGUAGE", 3f) {}
        languages.chunked(3).forEach { group ->
            val row = newRow()
            group.forEach { language ->
                key(row, (if (language == languages[lang]) "✓ " else "") + language.label, 1f) {
                    lang = languages.indexOf(language)
                    prefs.edit().putInt("language_index", lang).apply()
                    shift = false
                    symbols = false
                    panel = 0
                    draw()
                }
            }
        }
        val note = newRow()
        key(note, "Long-press 🌐 or tap here to switch languages", 3f) {}
    }

    private fun fontPanel() {
        val heading = newRow()
        key(heading, "‹ ABC", 1f) { panel = 0; draw() }
        key(heading, "FONT & TEXT STYLE", 3f) {}
        val choices = listOf("Default" to 0, "Small caps" to 1) +
            fonts.mapIndexed { index, font -> font.first to (index + 2) }
        choices.chunked(3).forEach { group ->
            val row = newRow()
            group.forEach { (label, value) ->
                val sample = when (value) {
                    0 -> "Aa"
                    1 -> "ᴀᴀ"
                    else -> fonts[value - 2].first
                }
                key(row, (if (style == value) "✓ " else "") + sample, 1f) {
                    style = value
                    prefs.edit().putInt("text_style", style).apply()
                    panel = 0
                    draw()
                }
            }
        }
        val preview = newRow()
        key(preview, "Preview: Vampire Keyboard", 3f) {}
    }

    private fun newRow() = LinearLayout(this).also { root.addView(it) }

    private fun key(row: LinearLayout, label: String, weight: Float = 1f, action: () -> Unit) {
        val inToolbar = root.indexOfChild(row) < 2
        val special = label in listOf("⇧", "⬆", "⇪", "⌫", "?123", "ABC") || inToolbar
        val fill = when {
            label == "⏎" || label == "⬆" || label == "⇪" || label == "Translate" -> color(3)
            special -> color(2)
            else -> color(1)
        }
        val shape = GradientDrawable().apply {
            val alpha = if (on("glass")) (if (fill == color(3)) 0x80 else 0x40) else if (fill == color(3)) 0x90 else 0xA8
            setColor((fill and 0x00FFFFFF) or (alpha shl 24))
            if (on("rgb")) glows.add(this)
            setStroke(dp(1) + 1, color(3))
            cornerRadius = dp(if (inToolbar) 18 else listOf(8, 22, 2)[prefs.getInt("shape", 0)]).toFloat()
        }
        val view = TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            maxLines = 1
            textSize = if (inToolbar) 13f else if (label.length > 2) 15f else if (on("big")) 25f else 21f
            setTextColor(if (fill == color(3)) Color.WHITE else color(4))
            val halo = GradientDrawable().apply {
                cornerRadius = shape.cornerRadius + dp(2)
                setStroke(dp(2), (color(3) and 0x00FFFFFF) or (0x45 shl 24))
            }
            val layers = LayerDrawable(if (on("rgb")) arrayOf(shape) else arrayOf(halo, shape))
            if (!on("rgb")) layers.setLayerInset(1, dp(2), dp(2), dp(2), dp(2))
            background = RippleDrawable(ColorStateList.valueOf(0x55888888), layers, null)
            setShadowLayer(dp(5).toFloat(), 0f, 0f, color(3))
            setOnClickListener {
                if (on("vibrate")) it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                if (on("sound")) getSystemService(AudioManager::class.java)
                    .playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.6f)
                action()
            }
        }
        if (label == "⌫") holdToRepeat(view, action)
        // Keys shrink a little while pressed
        if (on("anim")) view.stateListAnimator = StateListAnimator().apply {
            fun scale(to: Float) = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, to),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, to)).setDuration(60)
            addState(intArrayOf(android.R.attr.state_pressed), scale(0.9f))
            addState(intArrayOf(), scale(1f))
        }
        row.addView(view, LinearLayout.LayoutParams(0, dp(if (inToolbar) 36 else prefs.getInt("height", 50)), weight)
            .apply { val gap = prefs.getInt("gap", 2)
                setMargins(dp(gap), dp(gap + 1), dp(gap), dp(gap + 1)) })
    }

    // Holding delete keeps deleting
    private fun holdToRepeat(view: View, action: () -> Unit) {
        val repeat = object : Runnable {
            override fun run() {
                if (!view.isPressed || !view.isAttachedToWindow) return
                action()
                view.postDelayed(this, 50)
            }
        }
        view.setOnLongClickListener { view.post(repeat); true }
        view.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL)
                view.removeCallbacks(repeat)
            false
        }
    }

    private fun autoCaps() {
        val type = currentInputEditorInfo?.inputType ?: 0
        shift = capsLock || (on("autocap") && !isPassword() &&
            (currentInputConnection?.getCursorCapsMode(type) ?: 0) != 0)
    }

    private fun space() {
        val input = currentInputConnection ?: return
        val now = System.currentTimeMillis()
        val before = input.getTextBeforeCursor(2, 0)?.toString() ?: ""
        if (on("period") && !isPassword() && now - lastSpace < 500 &&
            before.length == 2 && before[0].isLetterOrDigit() && before[1] == ' ') {
            input.deleteSurroundingText(1, 0)
            input.commitText(". ", 1)
        } else input.commitText(" ", 1)
        lastSpace = now
        val was = shift
        autoCaps()
        if (was != shift) draw()
    }

    // Changes the selected text, or the text before the cursor
    private fun change(edit: (String) -> String) {
        val input = currentInputConnection ?: return
        val text = currentText()
        if (text.isEmpty()) return
        input.beginBatchEdit()
        if (input.getSelectedText(0).isNullOrEmpty()) input.deleteSurroundingText(text.length, 0)
        input.commitText(edit(text), 1)
        input.endBatchEdit()
    }

    private fun deleteWord() {
        val input = currentInputConnection ?: return
        if (!input.getSelectedText(0).isNullOrEmpty()) { input.commitText("", 1); return }
        val before = input.getTextBeforeCursor(100, 0)?.toString() ?: return
        val trimmed = before.trimEnd()
        val start = trimmed.indexOfLast { it.isWhitespace() } + 1
        input.deleteSurroundingText(before.length - start, 0)
    }

    private fun insertNow(pattern: String) {
        currentInputConnection?.commitText(SimpleDateFormat(pattern, Locale.getDefault()).format(Date()), 1)
    }

    // Works out a sum typed before the cursor, such as 12+5*2
    private fun calculate() {
        val before = currentInputConnection?.getTextBeforeCursor(100, 0)?.toString() ?: return
        val sum = Regex("[0-9.+\\-*/ ]+$").find(before)?.value?.trim() ?: return
        val tokens = Regex("[0-9.]+|[+\\-*/]").findAll(sum).map { it.value }.toList()
        var i = 0
        fun number(): Double = if (tokens[i] == "-") { i++; -number() } else tokens[i++].toDouble()
        fun term(): Double {
            var v = number()
            while (i < tokens.size && (tokens[i] == "*" || tokens[i] == "/"))
                v = if (tokens[i++] == "*") v * number() else v / number()
            return v
        }
        val result = runCatching {
            var v = term()
            while (i < tokens.size) v = if (tokens[i++] == "+") v + term() else v - term()
            v
        }.getOrNull()
        if (result == null || !result.isFinite()) { toast("Can't calculate that"); return }
        val shown = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
        currentInputConnection?.commitText("=$shown", 1)
    }

    private fun toolPanel() {
        fun menu(id: Int) { currentInputConnection?.performContextMenuAction(id) }
        fun row(vararg items: Pair<String, () -> Unit>) {
            val r = newRow()
            items.forEach { (label, action) -> key(r, label, 1f, action) }
        }
        fun toggle(label: String, name: String): Pair<String, () -> Unit> =
            (if (on(name)) "✓ $label" else label) to {
                prefs.edit().putBoolean(name, !on(name)).apply(); draw()
            }
        row("Undo" to { menu(android.R.id.undo) }, "Redo" to { menu(android.R.id.redo) },
            "Cut" to { menu(android.R.id.cut) }, "Del word" to { deleteWord() })
        row("Home" to { sendDownUpKeyEvents(KeyEvent.KEYCODE_MOVE_HOME) },
            "End" to { sendDownUpKeyEvents(KeyEvent.KEYCODE_MOVE_END) },
            "Date" to { insertNow("dd/MM/yyyy") }, "Time" to { insertNow("hh:mm a") })
        row("UPPER" to { change { it.uppercase() } }, "lower" to { change { it.lowercase() } },
            "Title" to { change { t -> Regex("\\S+").replace(t) { m -> m.value.replaceFirstChar { it.uppercase() } } } },
            "Count" to { val t = currentText(); toast("${t.split(Regex("\\s+")).count { it.isNotEmpty() }} words, ${t.length} characters") })
        row("= Calc" to { calculate() }, toggle("Numbers", "numbers"), toggle("Sound", "sound"), toggle("Vibrate", "vibrate"))
        row(toggle("Auto caps", "autocap"), toggle(". space", "period"),
            "Height ${prefs.getInt("height", 50)}" to {
                val h = prefs.getInt("height", 50)
                prefs.edit().putInt("height", if (h >= 58) 42 else h + 8).apply(); draw()
            },
            "ABC" to { panel = 0; draw() })
        row("More tools ➜" to { panel = 5; draw() }, "✨ Look & style" to { panel = 8; draw() })
    }

    private var symbolSet = ""

    private fun openThemes() {
        startActivity(Intent(this, ThemeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun lookPanel() {
        fun row(vararg items: Pair<String, () -> Unit>) {
            val r = newRow()
            items.forEach { (label, action) -> key(r, label, 1f, action) }
        }
        fun toggle(label: String, name: String): Pair<String, () -> Unit> =
            (if (on(name)) "✓ $label" else label) to {
                prefs.edit().putBoolean(name, !on(name)).apply(); draw()
            }
        fun cycle(label: String, name: String, default: Int, values: List<Int>) {
            val next = values[(values.indexOf(prefs.getInt(name, default)) + 1) % values.size]
            prefs.edit().putInt(name, next).apply()
            draw()
        }
        val shape = listOf("Rounded", "Pill", "Square")[prefs.getInt("shape", 0)]
        row(toggle("Glass UI", "glass"), toggle("RGB glow", "rgb"))
        row(toggle("Press effect", "anim"), toggle("Big letters", "big"))
        row("Shape: $shape" to { cycle("Shape", "shape", 0, listOf(0, 1, 2)) },
            "Key gap: ${prefs.getInt("gap", 2)}" to { cycle("Gap", "gap", 2, listOf(1, 2, 3, 4)) })
        row("Themes" to { openThemes() }, "ABC" to { panel = 0; draw() })
    }

    private fun symbolPanel() {
        symbolSet.split(" ").chunked(5).forEach { line ->
            val r = newRow()
            line.forEach { item -> key(r, item) { currentInputConnection?.commitText(item, 1) } }
        }
        key(newRow(), "ABC") { panel = 0; draw() }
    }

    private fun insert(text: String) { currentInputConnection?.commitText(text, 1) }

    private fun extraPanel() {
        fun row(vararg items: Pair<String, () -> Unit>) {
            val r = newRow()
            items.forEach { (label, action) -> key(r, label, 1f, action) }
        }
        fun show(label: String, set: String): Pair<String, () -> Unit> =
            label to { symbolSet = set; panel = 6; draw() }
        fun edit(label: String, block: (String) -> String): Pair<String, () -> Unit> = label to { change(block) }
        fun combine(text: String, mark: String) = text.map { "$it$mark" }.joinToString("")
        val morse = ".- -... -.-. -.. . ..-. --. .... .. .--- -.- .-.. -- -. --- .--. --.- .-. ... - ..- ...- .-- -..- -.-- --..".split(" ")

        row(show("Kaomoji", "^_^ ¯\\_(ツ)_/¯ (╥_╥) (ง'̀-'́)ง ʕ•ᴥ•ʔ (¬_¬) (•‿•) (◕‿◕) ಠ_ಠ (>_<)"),
            show("Currency", "₹ ৳ $ € £ ¥ ₩ ₽ ₿ ¢"),
            show("Math", "± × ÷ ≠ ≈ ≤ ≥ √ ∞ π"),
            show("Arrows", "← → ↑ ↓ ↔ ⇐ ⇒ ⇑ ⇓ ➤"))
        row(edit("Reverse") { t -> StringBuilder(t).reverse().toString() },
            edit("S̶t̶r̶i̶k̶e̶") { combine(it, "\u0336") },
            edit("U̲n̲d̲e̲r̲") { combine(it, "\u0332") },
            edit("S p a c e") { it.toList().joinToString(" ") })
        row(edit("Morse") { t -> t.lowercase().map { c -> if (c in 'a'..'z') morse[c - 'a'] else if (c == ' ') "/" else c.toString() }.joinToString(" ") },
            edit("Binary") { t -> t.toByteArray().joinToString(" ") { (it.toInt() and 255).toString(2).padStart(8, '0') } },
            edit("B64 ↑") { Base64.encodeToString(it.toByteArray(), Base64.NO_WRAP) },
            edit("B64 ↓") { t -> runCatching { String(Base64.decode(t.trim(), Base64.DEFAULT)) }.getOrDefault(t) })
        row(edit("Sort lines") { it.lines().sorted().joinToString("\n") },
            edit("Unique") { it.lines().distinct().joinToString("\n") },
            edit("Clean") { it.trim().replace(Regex(" +"), " ") },
            edit("snake_case") { it.trim().lowercase().replace(Regex("\\s+"), "_") })
        row(edit("#Tags") { t -> t.trim().split(Regex("\\s+")).joinToString(" ") { "#" + it.removePrefix("#") } },
            "Password" to {
                val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789@#%&*"
                val random = SecureRandom()
                insert((1..16).map { chars[random.nextInt(chars.length)] }.joinToString(""))
            },
            "Random" to { insert((1..100).random().toString()) },
            "Coin" to { insert(listOf("Heads", "Tails").random()) })
        row("ABC" to { panel = 0; draw() })
    }

    // Saved phrases: tap once to type one. Sending is still up to you.
    private fun shortcutPanel() {
        val saved = JSONArray(prefs.getString("shortcuts", "[]"))
        (0 until saved.length()).chunked(4).forEach { line ->
            val r = newRow()
            line.forEach { i ->
                val item = saved.getJSONObject(i)
                key(r, item.getString("name")) { insert(item.getString("text")) }
            }
        }
        val last = newRow()
        key(last, "ABC") { panel = 0; draw() }
        key(last, "+ Add shortcut", 2f) {
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private val glows = mutableListOf<GradientDrawable>()
    private val glow = object : Runnable {
        override fun run() {
            val hue = (System.currentTimeMillis() / 15 % 360).toFloat()
            glows.forEachIndexed { i, key ->
                key.setStroke(dp(2), Color.HSVToColor(floatArrayOf((hue + i * 8) % 360, 0.9f, 1f)))
            }
            root.postDelayed(this, 80)
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        if (::root.isInitialized) { root.removeCallbacks(glow); root.post(glow) }
    }

    // Stop animating when the keyboard is hidden, to save battery
    override fun onWindowHidden() {
        if (::root.isInitialized) root.removeCallbacks(glow)
        super.onWindowHidden()
    }

    private fun styled(c: Char): String {
        if (style == 1 && c in 'a'..'z') return smallCaps[c - 'a'].toString()
        if (style >= 2) {
            val (upper, lower) = fonts[style - 2].second
            if (c in 'A'..'Z') return String(Character.toChars(upper + (c - 'A')))
            if (c in 'a'..'z') return String(Character.toChars(lower + (c - 'a')))
        }
        return c.toString()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun isPassword(): Boolean {
        val type = currentInputEditorInfo?.inputType ?: return false
        val variation = type and InputType.TYPE_MASK_VARIATION
        return when (type and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    // Selected text, or else the text before the cursor (up to 500 characters)
    private fun currentText(): String {
        val input = currentInputConnection ?: return ""
        if (isPassword()) return ""
        val selected = input.getSelectedText(0)?.toString()
        return if (selected.isNullOrEmpty()) input.getTextBeforeCursor(500, 0)?.toString() ?: "" else selected
    }

    private fun translate() {
        val text = currentText()
        val from = languages[lang].code
        val to = targets[target]
        if (text.isBlank()) return
        if (from == "pa") { toast("Punjabi translation is not supported"); return }
        if (from == to) { toast("Pick a different target language"); return }
        val translator = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build())
        toast("Translating (first use downloads a model)")
        translator.downloadModelIfNeeded()
            .onSuccessTask { translator.translate(text) }
            .addOnSuccessListener { result ->
                if (currentText() == text) {
                    val input = currentInputConnection
                    input?.beginBatchEdit()
                    if (input?.getSelectedText(0).isNullOrEmpty()) input?.deleteSurroundingText(text.length, 0)
                    input?.commitText(result, 1)
                    input?.endBatchEdit()
                }
            }
            .addOnFailureListener { toast("Translation failed. Check your internet.") }
            .addOnCompleteListener { translator.close() }
    }

    private fun speak() {
        val text = currentText()
        val engine = tts ?: return
        if (text.isBlank() || !ttsReady) return
        // Pick the voice from the script, so translated text is read correctly
        val code = when (Character.UnicodeScript.of(text.trim().codePointAt(0))) {
            Character.UnicodeScript.DEVANAGARI -> "hi"
            Character.UnicodeScript.BENGALI -> "bn"
            Character.UnicodeScript.GURMUKHI -> "pa"
            Character.UnicodeScript.ARABIC -> if (languages[lang].code == "ar" || targets[target] == "ar") "ar" else "ur"
            Character.UnicodeScript.CYRILLIC -> "ru"
            else -> languages[lang].code
        }
        if (engine.setLanguage(Locale(code)) < TextToSpeech.LANG_AVAILABLE) toast("Install a voice for this language")
        else engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kb")
    }

    override fun onCreate() {
        super.onCreate()
        getSystemService(ClipboardManager::class.java).addPrimaryClipChangedListener(clipListener)
        theme = getSharedPreferences("kb", MODE_PRIVATE).getInt("theme", 0).coerceIn(themes.indices)
        tts = TextToSpeech(this) { ttsReady = it == TextToSpeech.SUCCESS }
    }

    override fun onDestroy() {
        tts?.shutdown()
        getSystemService(ClipboardManager::class.java).removePrimaryClipChangedListener(clipListener)
        super.onDestroy()
    }

    private fun backspace() {
        val input = currentInputConnection ?: return
        if (input.getSelectedText(0).isNullOrEmpty()) input.deleteSurroundingTextInCodePoints(1, 0)
        else input.commitText("", 1)
    }
}

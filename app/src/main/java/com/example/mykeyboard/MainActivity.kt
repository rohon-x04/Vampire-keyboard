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
        root.addView(EditText(this).apply { hint = "3. Test here" })
        setContentView(root)
    }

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

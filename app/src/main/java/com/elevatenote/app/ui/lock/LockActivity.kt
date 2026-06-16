package com.elevatenote.app.ui.lock

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.elevatenote.app.R
import com.elevatenote.app.util.PrefsManager
import com.elevatenote.app.util.SecurityUtils
import com.google.android.material.button.MaterialButton

class LockActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        prefsManager = PrefsManager(this)

        val pinEditText = findViewById<EditText>(R.id.pinEditText)
        val btnUnlock = findViewById<MaterialButton>(R.id.btnUnlock)
        val errorText = findViewById<TextView>(R.id.errorText)

        btnUnlock.setOnClickListener {
            val pin = pinEditText.text.toString().trim()
            if (SecurityUtils.verifyPin(pin, prefsManager.appLockPin)) {
                setResult(RESULT_OK)
                finish()
            } else {
                errorText.visibility = android.view.View.VISIBLE
                pinEditText.text.clear()
            }
        }
    }

    override fun onBackPressed() {
        setResult(RESULT_CANCELED)
        finish()
    }
}

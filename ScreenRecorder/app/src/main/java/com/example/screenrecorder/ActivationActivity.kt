package com.example.screenrecorder

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.screenrecorder.databinding.ActivityActivationBinding

class ActivationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActivationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActivationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val androidId = LicenseManager.getAndroidId(this)
        binding.tvAndroidId.text = androidId

        // 复制 Android ID
        binding.btnCopyId.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Android ID", androidId))
            Toast.makeText(this, getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
        }

        // 提交激活码
        binding.btnActivate.setOnClickListener {
            val code = binding.etActivationCode.text.toString()
            if (code.isBlank()) {
                Toast.makeText(this, getString(R.string.activation_code_empty), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (LicenseManager.verify(this, code)) {
                LicenseManager.saveActivation(this, code)
                Toast.makeText(this, getString(R.string.activation_success), Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, getString(R.string.activation_failed), Toast.LENGTH_LONG).show()
            }
        }
    }
}

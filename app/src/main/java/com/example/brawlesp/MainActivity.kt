package com.example.brawlesp

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
        }
        layout.addView(TextView(this).apply {
            text = "Overlay Test\n\nBu uygulama başka uygulamaların ekranını veya belleğini okumaz. Ekranda yalnızca sentetik test kutuları gösterir."
            textSize = 18f
        })
        layout.addView(Button(this).apply {
            text = "Diğer uygulamaların üzerinde gösterme izni"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else startOverlay()
            }
        })
        layout.addView(Button(this).apply {
            text = "Test overlay'ini başlat"
            setOnClickListener { startOverlay() }
        })
        layout.addView(Button(this).apply {
            text = "Brawl Stars'ı aç"
            setOnClickListener {
                val launchIntent = packageManager.getLaunchIntentForPackage("com.supercell.brawlstars")
                if (launchIntent != null) startActivity(launchIntent)
                else startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:com.supercell.brawlstars")))
            }
        })
        setContentView(layout)
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val serviceIntent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent)
        else startService(serviceIntent)
    }
}

package com.example.evaluable2

import android.content.SharedPreferences
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.evaluable2.data.Ajustes
import com.example.evaluable2.data.Chistes
import com.example.evaluable2.util.TtsManager
import com.google.android.material.appbar.MaterialToolbar

class ChistesActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences
    lateinit var tv: TextView
    lateinit var pb: ProgressBar
    lateinit var btn: Button
    lateinit var back: Button
    lateinit var star: ImageButton
    lateinit var tb: MaterialToolbar
    var last = 0L
    var actual: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(Ajustes.PREFS, MODE_PRIVATE)
        setContentView(R.layout.activity_chistes)

        tv = findViewById(R.id.tvChiste)
        pb = findViewById(R.id.pbVoz)
        btn = findViewById(R.id.btnChiste)
        back = findViewById(R.id.btnVolver)
        star = findViewById(R.id.btnFavorito)
        tb = findViewById(R.id.toolbar)
        tb.setNavigationOnClickListener { finish() }

        TtsManager.init(this)
        btn.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) {
                val now = System.currentTimeMillis()
                if (now - last < 500) {
                    last = 0L
                    chiste()
                } else {
                    last = now
                    TtsManager.hablar(getString(R.string.chiste_descripcion))
                }
            }
            true
        }
        back.setOnClickListener { finish() }
        star.setOnClickListener { fav() }
    }

    fun chiste() {
        val c = Chistes.aleatorio()
        actual = c
        tv.text = c
        pb.visibility = View.VISIBLE
        Thread {
            Thread.sleep(1500)
            runOnUiThread {
                pb.visibility = View.GONE
                TtsManager.hablar(c)
            }
        }.start()
    }

    fun fav() {
        val c = actual
        if (c == null) {
            Toast.makeText(this, R.string.msg_favorito_vacio, Toast.LENGTH_SHORT).show()
            return
        }
        val fav = prefs.getStringSet("favoritos", emptySet())?.toMutableSet() ?: mutableSetOf()
        fav.add(c)
        prefs.edit().putStringSet("favoritos", fav).apply()
        Toast.makeText(this, R.string.msg_favorito_guardado, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        TtsManager.parar()
        super.onDestroy()
    }
}

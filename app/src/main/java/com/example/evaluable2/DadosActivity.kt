package com.example.evaluable2

import android.content.SharedPreferences
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.evaluable2.data.Ajustes
import com.example.evaluable2.data.Baraja
import com.example.evaluable2.data.Carta
import com.example.evaluable2.util.TtsManager
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

class DadosActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences
    lateinit var iv1: ImageView
    lateinit var iv2: ImageView
    lateinit var iv3: ImageView
    lateinit var ivC: ImageView
    lateinit var tvC: TextView
    lateinit var tvR: TextView
    lateinit var btnT: Button
    var plan: ScheduledExecutorService? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(Ajustes.PREFS, MODE_PRIVATE)
        val aj = Ajustes.cargar(prefs)
        setContentView(R.layout.activity_dados)

        val tb = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(tb)
        supportActionBar?.title = getString(R.string.tile_dados)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ivC = findViewById(R.id.ivCarta)
        tvC = findViewById(R.id.tvCarta)
        iv1 = findViewById(R.id.ivDado1)
        iv2 = findViewById(R.id.ivDado2)
        iv3 = findViewById(R.id.ivDado3)
        tvR = findViewById(R.id.tvResultado)
        btnT = findViewById(R.id.btnTirar)

        if (!conCartas(aj.modo)) {
            ivC.visibility = View.GONE
            tvC.visibility = View.GONE
        }
        if (!conDados(aj.modo)) {
            iv1.visibility = View.GONE
            iv2.visibility = View.GONE
            iv3.visibility = View.GONE
        }

        TtsManager.init(this)
        btnT.setOnClickListener { tirar() }
        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    fun tirar() {
        vib()
        val aj = Ajustes.cargar(prefs)
        val s = if (aj.segundos > 0) aj.segundos else 1
        btnT.isEnabled = false
        val ex = Executors.newSingleThreadScheduledExecutor()
        plan = ex
        if (aj.animacion) {
            for (i in 1..5) {
                ex.schedule({ runOnUiThread { parcial(aj) } }, (i * s * 1000L), TimeUnit.MILLISECONDS)
            }
            ex.schedule({ runOnUiThread { fin(aj) } }, (6 * s * 1000L), TimeUnit.MILLISECONDS)
        } else {
            ex.schedule({ runOnUiThread { fin(aj) } }, (s * 1000L), TimeUnit.MILLISECONDS)
        }
        ex.shutdown()
    }

    fun parcial(aj: Ajustes) {
        if (isFinishing || isDestroyed) return
        if (conDados(aj.modo)) {
            val lista = listOf(iv1, iv2, iv3)
            for (d in lista) {
                val v = (1..6).random()
                d.setImageResource(img(v))
            }
            tvR.text = getString(R.string.tirando)
        }
        if (conCartas(aj.modo)) carta()
        if (aj.sonido) TtsManager.hablar(getString(R.string.tirando))
    }

    fun fin(aj: Ajustes) {
        if (isFinishing || isDestroyed) return
        if (conDados(aj.modo)) {
            var suma = 0
            for (d in listOf(iv1, iv2, iv3)) {
                val v = (1..6).random()
                d.setImageResource(img(v))
                suma += v
            }
            tvR.text = getString(R.string.resultado, suma)
        }
        if (conCartas(aj.modo)) {
            val c = carta()
            if (!conDados(aj.modo)) tvR.text = getString(R.string.resultado_texto, c.nombre)
        }
        btnT.isEnabled = true
    }

    fun carta(): Carta {
        val c = Baraja.robar()
        ivC.visibility = View.VISIBLE
        tvC.visibility = View.VISIBLE
        tvC.text = getString(R.string.carta_texto, c.numeroTexto, c.palo.simbodo)
        tvC.setTextColor(c.color)
        return c
    }

    fun vib() {
        if (!Ajustes.cargar(prefs).vibracion) return
        val v = getSystemService(Vibrator::class.java) ?: return
        if (v.hasVibrator()) v.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    fun img(v: Int): Int {
        return when (v) {
            1 -> R.drawable.dado1
            2 -> R.drawable.dado2
            3 -> R.drawable.dado3
            4 -> R.drawable.dado4
            5 -> R.drawable.dado5
            else -> R.drawable.dado6
        }
    }

    fun conDados(m: Ajustes.Modo): Boolean {
        return m == Ajustes.Modo.SOLO_DADOS || m == Ajustes.Modo.AMBAS
    }

    fun conCartas(m: Ajustes.Modo): Boolean {
        return m == Ajustes.Modo.SOLO_CARTAS || m == Ajustes.Modo.AMBAS
    }

    override fun onDestroy() {
        plan?.shutdownNow()
        plan = null
        TtsManager.parar()
        super.onDestroy()
    }
}

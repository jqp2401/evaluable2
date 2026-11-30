package com.example.evaluable2

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.evaluable2.data.Ajustes
import com.example.evaluable2.util.TtsManager
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences
    lateinit var aj: Ajustes
    lateinit var nom: TextView
    lateinit var fra: TextView
    lateinit var est: TextView
    lateinit var ban: TextView
    lateinit var overlay: FrameLayout
    var volverConfig = false
    var cargando = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(Ajustes.PREFS, MODE_PRIVATE)
        aj = Ajustes.cargar(prefs)
        setContentView(R.layout.activity_main)

        nom = findViewById(R.id.tvNombre)
        fra = findViewById(R.id.tvFrase)
        est = findViewById(R.id.tvEstado)
        ban = findViewById(R.id.tvBanner)
        overlay = findViewById(R.id.overlayProgreso)

        pintar()
        botones()
        TtsManager.init(this)

        if (!prefs.getBoolean(Ajustes.KEY_HAY_CONFIG, false)) {
            Handler(Looper.getMainLooper()).postDelayed({
                cargar(aj.segundos)
            }, 500)
        }
    }

    override fun onResume() {
        super.onResume()
        aj = Ajustes.cargar(prefs)
        pintar()
        TtsManager.init(this)
        if (volverConfig) {
            volverConfig = false
            cargar(aj.segundos)
        }
    }

    override fun onDestroy() {
        TtsManager.detener()
        super.onDestroy()
    }

    fun pintar() {
        nom.text = getString(R.string.home_header_name, aj.nombre)
        fra.text = aj.frase
        val d = aj.fechaRetoEpochDay - LocalDate.now().toEpochDay()
        val txt = when {
            d == 0L -> getString(R.string.hoy_reto)
            d > 0L -> getString(R.string.faltan_dias, d.toInt())
            else -> getString(R.string.reto_pasado)
        }
        est.text = txt
        val fecha = LocalDate.ofEpochDay(aj.fechaRetoEpochDay)
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        ban.text = "$txt · $fecha"
        ban.visibility = if (aj.animBanner) View.VISIBLE else View.GONE
    }

    fun botones() {
        val datos = listOf(
            R.string.tile_llamar to { llamar() },
            R.string.tile_email to { correo() },
            R.string.tile_buscar to { buscar() },
            R.string.tile_dados to { dados() },
            R.string.tile_chistes to { chistes() },
            R.string.tile_favoritos to { favoritos() },
            R.string.tile_alarma to { alarma() },
            R.string.tile_config to { config() },
            R.string.tile_salir to { salir() }
        )
        val filas = listOf(
            findViewById<LinearLayout>(R.id.fila1),
            findViewById<LinearLayout>(R.id.fila2),
            findViewById<LinearLayout>(R.id.fila3)
        )
        for (i in datos.indices) {
            val b = Button(this)
            b.text = getString(datos[i].first)
            b.setOnClickListener { datos[i].second() }
            val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            lp.setMargins(4, 4, 4, 4)
            filas[i / 3].addView(b, lp)
        }
    }

    fun llamar() {
        val tel = prefs.getString(Ajustes.KEY_TELEFONO, "").orEmpty()
        if (tel.isBlank()) {
            Toast.makeText(this, R.string.msg_sin_telefono, Toast.LENGTH_SHORT).show()
            return
        }
        val ex = Bundle().apply { putString("telefono", tel) }
        startActivity(Intent(this, CallActivity::class.java).putExtras(ex))
    }

    fun correo() {
        val to = getString(R.string.destinatario_correo)
        val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$to"))
        i.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.asunto_correo))
        i.putExtra(Intent.EXTRA_TEXT, getString(R.string.cuerpo_correo))
        try {
            startActivity(i)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show()
        }
    }

    fun buscar() {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
        try {
            startActivity(i)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show()
        }
    }

    fun dados() {
        startActivity(Intent(this, DadosActivity::class.java))
    }

    fun chistes() {
        startActivity(Intent(this, ChistesActivity::class.java))
    }

    fun favoritos() {
        val fav = prefs.getStringSet("favoritos", emptySet())?.sorted() ?: emptyList()
        if (fav.isEmpty()) {
            Toast.makeText(this, R.string.fav_vacio, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.fav_titulo)
            .setItems(fav.toTypedArray()) { _, pos -> TtsManager.hablar(fav[pos]) }
            .setNegativeButton(R.string.cerrar, null)
            .show()
    }

    fun alarma() {
        val h = LocalDateTime.now().plusMinutes(2)
        val i = Intent(AlarmClock.ACTION_SET_ALARM)
        i.putExtra(AlarmClock.EXTRA_HOUR, h.hour)
        i.putExtra(AlarmClock.EXTRA_MINUTES, h.minute)
        i.putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.tile_alarma))
        try {
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.msg_no_app, Toast.LENGTH_SHORT).show()
        }
    }

    fun config() {
        volverConfig = true
        startActivity(Intent(this, ConfigActivity::class.java))
    }

    fun salir() {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirm_salir)
            .setPositiveButton(R.string.si) { _, _ -> finishAffinity() }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    fun cargar(segundos: Int) {
        if (cargando) return
        cargando = true
        val total = segundos.coerceAtLeast(1)
        overlay.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            overlay.visibility = View.GONE
            cargando = false
        }, total * 1000L)
    }
}

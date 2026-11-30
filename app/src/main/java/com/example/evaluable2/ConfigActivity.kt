package com.example.evaluable2

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.DatePicker
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import android.widget.ToggleButton
import androidx.appcompat.app.AppCompatActivity
import com.example.evaluable2.data.Ajustes
import com.example.evaluable2.util.TtsManager
import java.time.LocalDate

class ConfigActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences
    lateinit var aj: Ajustes
    lateinit var sp: Spinner
    lateinit var e1: EditText
    lateinit var e2: EditText
    lateinit var e3: EditText
    lateinit var c1: CheckBox
    lateinit var c2: CheckBox
    lateinit var c3: CheckBox
    lateinit var rg: RadioGroup
    lateinit var r1: RadioButton
    lateinit var r2: RadioButton
    lateinit var r3: RadioButton
    lateinit var b1: Button
    lateinit var tg: ToggleButton
    lateinit var sw: Switch
    lateinit var dp: DatePicker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(Ajustes.PREFS, MODE_PRIVATE)
        aj = Ajustes.cargar(prefs)
        setContentView(R.layout.activity_config)
        TtsManager.init(this)

        sp = findViewById(R.id.spinnerTiempo)
        e1 = findViewById(R.id.etAlgo)
        e2 = findViewById(R.id.etNombre)
        e3 = findViewById(R.id.etTelefono)
        c1 = findViewById(R.id.cbSonido)
        c2 = findViewById(R.id.cbVibracion)
        c3 = findViewById(R.id.cbAnimacion)
        rg = findViewById(R.id.rgModo)
        r1 = findViewById(R.id.rbSoloDados)
        r2 = findViewById(R.id.rbSoloCartas)
        r3 = findViewById(R.id.rbAmbas)
        b1 = findViewById(R.id.btnSelecciona)
        tg = findViewById(R.id.tgProbar)
        sw = findViewById(R.id.swBanner)
        dp = findViewById(R.id.dpReto)

        val op = listOf(
            getString(R.string.tiempo_1s),
            getString(R.string.tiempo_2s),
            getString(R.string.tiempo_3s)
        )
        val ad = ArrayAdapter(this, android.R.layout.simple_spinner_item, op)
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sp.adapter = ad
        sp.setSelection((aj.segundos - 1).coerceIn(0, 2), false)
        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                aviso(getString(R.string.msg_tiempo, op[pos]))
            }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }

        e1.setText(aj.frase)
        e2.setText(aj.nombre)
        e3.setText(aj.telefono)
        c1.isChecked = aj.sonido
        c2.isChecked = aj.vibracion
        c3.isChecked = aj.animacion
        when (aj.modo) {
            Ajustes.Modo.SOLO_DADOS -> r1.isChecked = true
            Ajustes.Modo.SOLO_CARTAS -> r2.isChecked = true
            Ajustes.Modo.AMBAS -> r3.isChecked = true
        }
        sw.isChecked = aj.animBanner
        val f = LocalDate.ofEpochDay(aj.fechaRetoEpochDay)
        dp.updateDate(f.year, f.monthValue - 1, f.dayOfMonth)

        c1.setOnCheckedChangeListener { _, v -> casilla(getString(R.string.chk_sonido), v) }
        c2.setOnCheckedChangeListener { _, v -> casilla(getString(R.string.chk_vibracion), v) }
        c3.setOnCheckedChangeListener { _, v -> casilla(getString(R.string.chk_animacion), v) }
        rg.setOnCheckedChangeListener { _, id ->
            if (id != -1) aviso(getString(R.string.msg_modo, findViewById<RadioButton>(id).text))
        }
        b1.setOnClickListener {
            val id = rg.checkedRadioButtonId
            if (id == -1) aviso(getString(R.string.btn_selecciona))
            else aviso(findViewById<RadioButton>(id).text)
        }
        tg.setOnCheckedChangeListener { b, v ->
            b.text = getString(if (v) R.string.msg_toggle_pulsado else R.string.msg_toggle_no_pulsado)
        }
        tg.setOnClickListener { TtsManager.hablar(getString(R.string.msg_toggle_voz)) }
        sw.setOnCheckedChangeListener { _, v -> casilla(getString(R.string.switch_tema), v) }
        findViewById<Button>(R.id.btnGuardar).setOnClickListener { guardar() }
    }

    fun casilla(nom: CharSequence, v: Boolean) {
        val est = getString(if (v) R.string.msg_activado else R.string.msg_desactivado)
        aviso("$nom: $est")
    }

    fun aviso(txt: CharSequence) {
        Toast.makeText(this, txt, Toast.LENGTH_SHORT).show()
    }

    fun guardar() {
        val nom = e2.text.toString().trim()
        if (nom.isBlank()) {
            aviso(getString(R.string.msg_nombre_vacio))
            return
        }
        val tel = e3.text.toString().trim()
        if (tel.isBlank()) {
            e3.error = getString(R.string.msg_telefono_vacio)
            return
        }
        val seg = sp.selectedItemPosition + 1
        val modo = when (rg.checkedRadioButtonId) {
            R.id.rbSoloDados -> Ajustes.Modo.SOLO_DADOS
            R.id.rbSoloCartas -> Ajustes.Modo.SOLO_CARTAS
            else -> Ajustes.Modo.AMBAS
        }
        val fecha = LocalDate.of(dp.year, dp.month + 1, dp.dayOfMonth).toEpochDay()
        val a = Ajustes(
            nom,
            e1.text.toString(),
            tel,
            seg,
            c1.isChecked,
            c2.isChecked,
            c3.isChecked,
            modo,
            fecha,
            sw.isChecked
        )
        Ajustes.guardar(prefs, a)
        aj = a
        val res = Intent()
        res.putExtra(Ajustes.KEY_NOMBRE, a.nombre)
        res.putExtra(Ajustes.KEY_FRASE, a.frase)
        res.putExtra(Ajustes.KEY_TELEFONO, a.telefono)
        res.putExtra(Ajustes.KEY_SEGUNDOS, a.segundos)
        res.putExtra(Ajustes.KEY_SONIDO, a.sonido)
        res.putExtra(Ajustes.KEY_VIBRACION, a.vibracion)
        res.putExtra(Ajustes.KEY_ANIMACION, a.animacion)
        res.putExtra(Ajustes.KEY_MODO, a.modo.name)
        res.putExtra(Ajustes.KEY_FECHA, a.fechaRetoEpochDay)
        res.putExtra(Ajustes.KEY_ANIM_BANNER, a.animBanner)
        setResult(RESULT_OK, res)
        finish()
    }

    override fun onDestroy() {
        TtsManager.parar()
        super.onDestroy()
    }
}

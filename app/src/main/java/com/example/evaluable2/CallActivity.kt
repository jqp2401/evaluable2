package com.example.evaluable2

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class CallActivity : AppCompatActivity() {

    lateinit var tvTel: TextView
    lateinit var btnCall: Button
    lateinit var btnBack: Button
    var tel = ""
    val cod = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call)

        tvTel = findViewById(R.id.txt_telefono)
        btnCall = findViewById(R.id.btn_llamar)
        btnBack = findViewById(R.id.btn_volver)
        tel = intent.extras?.getString("telefono").orEmpty()
        tvTel.text = getString(R.string.call_telefono, tel)

        btnCall.setOnClickListener { llamarSiPuede() }
        btnBack.setOnClickListener { finish() }
    }

    fun llamarSiPuede() {
        if (tel.isBlank()) {
            Toast.makeText(this, R.string.msg_sin_numero, Toast.LENGTH_SHORT).show()
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            llamar()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), cod)
        }
    }

    fun llamar() {
        val i = Intent(Intent.ACTION_CALL)
        i.data = Uri.parse("tel:$tel")
        try {
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.msg_no_llamar, Toast.LENGTH_SHORT).show()
        }
    }

    fun marcar() {
        val i = Intent(Intent.ACTION_DIAL)
        i.data = Uri.parse("tel:$tel")
        try {
            startActivity(i)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.msg_no_marcador, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == cod) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                llamar()
            } else {
                Toast.makeText(this, R.string.msg_permiso_denegado, Toast.LENGTH_SHORT).show()
                marcar()
            }
        }
    }
}

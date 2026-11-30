package com.example.evaluable2.data

import android.content.SharedPreferences

data class Ajustes(
    val nombre: String,
    val frase: String,
    val telefono: String,
    val segundos: Int,
    val sonido: Boolean,
    val vibracion: Boolean,
    val animacion: Boolean,
    val modo: Modo,
    val fechaRetoEpochDay: Long,
    val animBanner: Boolean
) {
    enum class Modo { SOLO_DADOS, SOLO_CARTAS, AMBAS }

    companion object {
        const val PREFS = "mis_prefs"
        const val KEY_NOMBRE = "nombre"
        const val KEY_FRASE = "frase"
        const val KEY_TELEFONO = "telefono"
        const val KEY_SEGUNDOS = "segundos"
        const val KEY_SONIDO = "sonido"
        const val KEY_VIBRACION = "vibracion"
        const val KEY_ANIMACION = "animacion"
        const val KEY_MODO = "modo"
        const val KEY_FECHA = "fecha_reto"
        const val KEY_ANIM_BANNER = "anim_banner"
        const val KEY_HAY_CONFIG = "hay_config"

        fun porDefecto(): Ajustes = Ajustes(
            nombre = "Juan",
            frase = "El que la sigue, la consigue",
            telefono = "",
            segundos = 2,
            sonido = true,
            vibracion = true,
            animacion = true,
            modo = Modo.AMBAS,
            fechaRetoEpochDay = java.time.LocalDate.now().plusDays(7).toEpochDay(),
            animBanner = true
        )

        fun cargar(prefs: SharedPreferences): Ajustes {
            val d = porDefecto()
            val modoGuardado = prefs.getString(KEY_MODO, null)
            val modo = modoGuardado
                ?.let { nombre -> Modo.values().firstOrNull { it.name == nombre } }
                ?: d.modo

            return Ajustes(
                nombre = prefs.getString(KEY_NOMBRE, d.nombre) ?: d.nombre,
                frase = prefs.getString(KEY_FRASE, d.frase) ?: d.frase,
                telefono = prefs.getString(KEY_TELEFONO, d.telefono) ?: d.telefono,
                segundos = prefs.getInt(KEY_SEGUNDOS, d.segundos),
                sonido = prefs.getBoolean(KEY_SONIDO, d.sonido),
                vibracion = prefs.getBoolean(KEY_VIBRACION, d.vibracion),
                animacion = prefs.getBoolean(KEY_ANIMACION, d.animacion),
                modo = modo,
                fechaRetoEpochDay = prefs.getLong(KEY_FECHA, d.fechaRetoEpochDay),
                animBanner = prefs.getBoolean(KEY_ANIM_BANNER, d.animBanner)
            )
        }

        fun guardar(prefs: SharedPreferences, a: Ajustes) {
            prefs.edit()
                .putString(KEY_NOMBRE, a.nombre)
                .putString(KEY_FRASE, a.frase)
                .putString(KEY_TELEFONO, a.telefono)
                .putInt(KEY_SEGUNDOS, a.segundos)
                .putBoolean(KEY_SONIDO, a.sonido)
                .putBoolean(KEY_VIBRACION, a.vibracion)
                .putBoolean(KEY_ANIMACION, a.animacion)
                .putString(KEY_MODO, a.modo.name)
                .putLong(KEY_FECHA, a.fechaRetoEpochDay)
                .putBoolean(KEY_ANIM_BANNER, a.animBanner)
                .putBoolean(KEY_HAY_CONFIG, true)
                .apply()
        }
    }
}

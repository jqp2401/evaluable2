package com.example.evaluable2.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * Pure-JVM tests for [Ajustes]. Persistence via SharedPreferences needs a Context
 * (Robolectric is not part of this project), so only the context-free logic is
 * exercised here.
 */
class AjustesTest {

    @Test
    fun porDefecto_devuelveValoresEsperados() {
        val ajustes = Ajustes.porDefecto()

        assertEquals("Juan", ajustes.nombre)
        assertEquals("El que la sigue, la consigue", ajustes.frase)
        assertEquals(2, ajustes.segundos)
        assertEquals("", ajustes.telefono)
        assertTrue(ajustes.sonido)
        assertTrue(ajustes.vibracion)
        assertTrue(ajustes.animacion)
        assertEquals(Ajustes.Modo.AMBAS, ajustes.modo)
        assertTrue(ajustes.animBanner)
    }

    @Test
    fun porDefecto_fechaRetoEsDentroDeSieteDias() {
        val esperado = LocalDate.now().plusDays(7).toEpochDay()
        val obtenido = Ajustes.porDefecto().fechaRetoEpochDay

        // Tolerancia de un dia para no depender del instante exacto del cambio de fecha.
        assertTrue(
            "Se esperaba ~$esperado pero fue $obtenido",
            abs(esperado - obtenido) <= 1
        )
    }

    @Test
    fun modo_tieneLosTresValoresEsperados() {
        val valores = Ajustes.Modo.values().toList()

        assertEquals(3, valores.size)
        assertEquals(
            listOf(
                Ajustes.Modo.SOLO_DADOS,
                Ajustes.Modo.SOLO_CARTAS,
                Ajustes.Modo.AMBAS
            ),
            valores
        )
    }

    @Test
    fun constantesDePreferenciasSonLasEsperadas() {
        assertEquals("mis_prefs", Ajustes.PREFS)
        assertEquals("nombre", Ajustes.KEY_NOMBRE)
        assertEquals("frase", Ajustes.KEY_FRASE)
        assertEquals("segundos", Ajustes.KEY_SEGUNDOS)
        assertEquals("sonido", Ajustes.KEY_SONIDO)
        assertEquals("vibracion", Ajustes.KEY_VIBRACION)
        assertEquals("animacion", Ajustes.KEY_ANIMACION)
        assertEquals("modo", Ajustes.KEY_MODO)
        assertEquals("fecha_reto", Ajustes.KEY_FECHA)
        assertEquals("telefono", Ajustes.KEY_TELEFONO)
        assertEquals("anim_banner", Ajustes.KEY_ANIM_BANNER)
        assertEquals("hay_config", Ajustes.KEY_HAY_CONFIG)
    }

    @Test
    fun dataClass_copiaYEqualsFuncionan() {
        val original = Ajustes.porDefecto()
        val copia = original.copy()

        assertEquals(original, copia)
        assertEquals(original.hashCode(), copia.hashCode())

        val modificado = original.copy(nombre = "Ana", modo = Ajustes.Modo.SOLO_CARTAS)
        assertNotEquals(original, modificado)
        assertEquals("Ana", modificado.nombre)
        assertEquals(Ajustes.Modo.SOLO_CARTAS, modificado.modo)
        assertNotNull(modificado.toString())
    }

    @Test
    fun toString_incluyeLosCampos() {
        val texto = Ajustes.porDefecto().toString()

        assertTrue(texto.contains("Ajustes("))
        assertTrue(texto.contains("nombre=Juan"))
    }
}

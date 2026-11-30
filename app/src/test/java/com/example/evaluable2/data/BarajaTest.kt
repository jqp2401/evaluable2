package com.example.evaluable2.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BarajaTest {

    @Test
    fun baraja_tieneCuarentaCartasDistintas() {
        assertEquals(40, Baraja.cartas.size)
        assertEquals(40, Baraja.cartas.distinct().size)
    }

    @Test
    fun baraja_cadaPaloTieneDiezCartas() {
        Palo.values().forEach { palo ->
            assertEquals(
                "Palo $palo",
                10,
                Baraja.cartas.count { it.palo == palo }
            )
        }
    }

    @Test
    fun baraja_usaLosNumerosDeLaBarajaEspanola() {
        val numerosEsperados = setOf(1, 2, 3, 4, 5, 6, 7, 10, 11, 12)

        Palo.values().forEach { palo ->
            val numeros = Baraja.cartas.filter { it.palo == palo }.map { it.numero }.toSet()
            assertEquals("Palo $palo", numerosEsperados, numeros)
        }
    }

    @Test
    fun palos_tienenSimbolosUnicode() {
        assertEquals("♦", Palo.OROS.simbodo)
        assertEquals("♥", Palo.COPAS.simbodo)
        assertEquals("♠", Palo.ESPADAS.simbodo)
        assertEquals("♣", Palo.BASTOS.simbodo)
        assertEquals(4, Palo.values().size)
    }

    @Test
    fun numeroTexto_deCartaEsCorrecto() {
        assertEquals("As", Carta(1, Palo.OROS).numeroTexto)
        assertEquals("7", Carta(7, Palo.COPAS).numeroTexto)
        assertEquals("Sota", Carta(10, Palo.ESPADAS).numeroTexto)
        assertEquals("Caballo", Carta(11, Palo.BASTOS).numeroTexto)
        assertEquals("Rey", Carta(12, Palo.OROS).numeroTexto)
    }

    @Test
    fun nombre_deCartaEsCorrecto() {
        assertEquals("As de oros", Carta(1, Palo.OROS).nombre)
        assertEquals("3 de oros", Carta(3, Palo.OROS).nombre)
        assertEquals("7 de copas", Carta(7, Palo.COPAS).nombre)
        assertEquals("Sota de copas", Carta(10, Palo.COPAS).nombre)
        assertEquals("Caballo de espadas", Carta(11, Palo.ESPADAS).nombre)
        assertEquals("Rey de bastos", Carta(12, Palo.BASTOS).nombre)
    }

    @Test
    fun color_esRojoParaOrosYCopasYNegroParaEspadasYBastos() {
        assertEquals(Carta.ROJO, Carta(1, Palo.OROS).color)
        assertEquals(Carta.ROJO, Carta(12, Palo.COPAS).color)
        assertEquals(Carta.NEGRO, Carta(10, Palo.ESPADAS).color)
        assertEquals(Carta.NEGRO, Carta(1, Palo.BASTOS).color)

        assertNotEquals(Carta.ROJO, Carta.NEGRO)
        assertNotEquals(Carta(1, Palo.OROS).color, Carta(1, Palo.ESPADAS).color)
    }

    @Test
    fun robar_devuelveUnaCartaDeLaBaraja() {
        repeat(1000) {
            val carta = Baraja.robar()
            assertTrue("Carta robada fuera de la baraja: $carta", carta in Baraja.cartas)
        }
    }

    @Test
    fun robar_noLanzaExcepcionesConMuchasExtracciones() {
        val extraidas = List(1000) { Baraja.robar() }

        assertEquals(1000, extraidas.size)
        assertTrue(extraidas.all { it in Baraja.cartas })
    }
}

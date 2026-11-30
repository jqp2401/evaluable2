package com.example.evaluable2.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChistesTest {

    @Test
    fun lista_tieneDiezChistesNoVaciosYDistintos() {
        assertEquals(10, Chistes.lista.size)
        assertTrue(Chistes.lista.all { it.isNotBlank() })
        assertEquals(Chistes.lista.size, Chistes.lista.distinct().size)
    }

    @Test
    fun aleatorio_devuelveUnChisteDeLaLista() {
        repeat(100) {
            assertTrue(Chistes.aleatorio() in Chistes.lista)
        }
    }
}

package com.example.evaluable2.util

import org.junit.Assert.assertTrue
import org.junit.Test

/** Prueba JVM de la API pública de [TtsManager]. */
class TtsManagerTest {

    @Test
    fun parar_existeComoMetodoPublico() {
        val metodos = TtsManager::class.java.methods.map { it.name }
        assertTrue("Falta TtsManager.parar()", "parar" in metodos)
    }
}

package com.example.evaluable2.data

data class Carta(val numero: Int, val palo: Palo) {
    val numeroTexto: String
        get() = when (numero) {
            1 -> "As"
            10 -> "Sota"
            11 -> "Caballo"
            12 -> "Rey"
            else -> numero.toString()
        }

    val nombre: String
        get() = "$numeroTexto de ${palo.name.lowercase()}"

    val color: Int
        get() = when (palo) {
            Palo.OROS, Palo.COPAS -> ROJO
            Palo.ESPADAS, Palo.BASTOS -> NEGRO
        }

    companion object {
        val ROJO: Int = 0xFFFF0000.toInt()
        val NEGRO: Int = 0xFF000000.toInt()
    }
}

enum class Palo(val simbodo: String) {
    OROS("♦"),
    COPAS("♥"),
    ESPADAS("♠"),
    BASTOS("♣")
}

object Baraja {
    val numeros: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7, 10, 11, 12)

    val cartas: List<Carta> = Palo.values().flatMap { palo ->
        numeros.map { numero -> Carta(numero, palo) }
    }

    fun robar(): Carta = cartas.random()
}

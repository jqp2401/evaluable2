package com.example.evaluable2.data

object Chistes {
    val lista: List<String> = listOf(
        "¿Qué le dice un jaguar a otro jaguar? Jaguar you?",
        "¿Por qué los pájaros no usan Facebook? Porque ya tienen Twitter.",
        "¿Qué hace una abeja en el gimnasio? Zumba.",
        "¿Cómo se llama el campeón de buceo más pequeño? Pulgarcito.",
        "¿Qué le dice un pato a otro pato? ¡Cuac!",
        "¿Por qué el libro de matemáticas estaba triste? Porque tenía muchos problemas.",
        "¿Qué le dijo el cero al ocho? ¡Bonito cinturón!",
        "¿Cómo se despiden los químicos? Ácido un placer.",
        "¿Cuál es el colmo de un electricista? No encontrar su corriente.",
        "¿Qué le dice una pared a otra? Nos vemos en la esquina."
    )

    fun aleatorio(): String = lista.random()
}

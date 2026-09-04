package com.example.beautystock

import com.example.beautystock.util.Security
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Garante que as palavras-passe não ficam legíveis e que a
 * verificação distingue mesmo o certo do errado.
 */
class SecurityTest {

    @Test
    fun `o resumo nao contem a palavra-passe`() {

        val sal = Security.gerarSal()
        val resumo = Security.resumir("beauty123", sal)

        assertFalse(resumo.contains("beauty123"))
        assertEquals(64, resumo.length)
    }

    @Test
    fun `a mesma palavra-passe com sais diferentes da resumos diferentes`() {

        val primeiro = Security.resumir("beauty123", Security.gerarSal())
        val segundo = Security.resumir("beauty123", Security.gerarSal())

        assertNotEquals(primeiro, segundo)
    }

    @Test
    fun `confere aceita a palavra-passe certa e recusa a errada`() {

        val sal = Security.gerarSal()
        val resumo = Security.resumir("beauty123", sal)

        assertTrue(Security.confere("beauty123", sal, resumo))
        assertFalse(Security.confere("beauty124", sal, resumo))
        assertFalse(Security.confere("", sal, resumo))
    }

    @Test
    fun `a resposta de seguranca ignora maiusculas e espacos`() {

        val sal = Security.gerarSal()

        val guardada = Security.resumir(Security.normalizar("  Bolinha "), sal)

        assertTrue(
            Security.confere(Security.normalizar("bolinha"), sal, guardada)
        )
        assertTrue(
            Security.confere(Security.normalizar("BOLINHA"), sal, guardada)
        )
        assertFalse(
            Security.confere(Security.normalizar("bolinhas"), sal, guardada)
        )
    }
}

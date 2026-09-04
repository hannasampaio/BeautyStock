package com.example.beautystock.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Guarda de palavras-passe e de respostas de segurança.
 *
 * Nada é gravado em texto simples: guarda-se apenas o resumo
 * (SHA-256) do que o utilizador escreveu, combinado com um "sal"
 * aleatório e diferente para cada conta. Assim, duas contas com a
 * mesma palavra-passe têm resumos diferentes e ninguém consegue ler
 * a palavra-passe a partir da base de dados.
 */
object Security {

    private const val ALGORITMO = "SHA-256"
    private const val BYTES_DO_SAL = 16

    /** Gera um sal novo, em hexadecimal. */
    fun gerarSal(): String {

        val bytes = ByteArray(BYTES_DO_SAL)

        SecureRandom().nextBytes(bytes)

        return paraHexadecimal(bytes)
    }

    /**
     * Resumo do texto com o sal indicado.
     *
     * O texto é limpo de espaços nas pontas; as respostas de
     * segurança são ainda passadas a minúsculas por [normalizar],
     * para não falharem por causa de maiúsculas.
     */
    fun resumir(texto: String, sal: String): String {

        val digest = MessageDigest.getInstance(ALGORITMO)

        return paraHexadecimal(digest.digest((sal + texto).toByteArray()))
    }

    /** Confirma um texto contra o resumo guardado. */
    fun confere(texto: String, sal: String, resumoGuardado: String): Boolean {

        val calculado = resumir(texto, sal)

        // Comparação de tempo constante: não revela quantos
        // caracteres estavam certos.
        if (calculado.length != resumoGuardado.length) {
            return false
        }

        var diferenca = 0

        for (i in calculado.indices) {
            diferenca = diferenca or (calculado[i].code xor resumoGuardado[i].code)
        }

        return diferenca == 0
    }

    /**
     * Forma normalizada de uma resposta de segurança: sem espaços
     * nas pontas nem diferenças de maiúsculas.
     */
    fun normalizar(resposta: String): String = resposta.trim().lowercase()

    private fun paraHexadecimal(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }
}

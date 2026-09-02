package com.example.beautystock.util

import com.example.beautystock.R

/**
 * Valida os dados introduzidos no formulário de produtos.
 *
 * A validação está separada do ecrã para poder ser testada sem
 * ser necessário arrancar a aplicação (ver os testes unitários).
 */
object ProductValidator {

    /** Campo do formulário onde o erro deve ser apresentado. */
    enum class Field { NAME, CATEGORY, PRICE, QUANTITY }

    /**
     * Resultado da validação: os dados já convertidos quando estão
     * corretos, ou o campo e a mensagem do primeiro erro encontrado.
     */
    sealed interface Result {

        data class Valid(
            val name: String,
            val category: String,
            val price: Double,
            val quantity: Int
        ) : Result

        data class Invalid(
            val field: Field,
            val messageRes: Int
        ) : Result
    }

    /**
     * Verifica os campos obrigatórios e converte o preço e a
     * quantidade. Devolve o primeiro erro encontrado, pela mesma
     * ordem em que os campos aparecem no ecrã.
     */
    fun validate(
        name: String,
        category: String,
        price: String,
        quantity: String
    ): Result {

        val nomeLimpo = name.trim()

        if (nomeLimpo.isEmpty()) {
            return Result.Invalid(Field.NAME, R.string.erro_nome_obrigatorio)
        }

        if (category.trim() !in Categories.LIST) {
            return Result.Invalid(
                Field.CATEGORY,
                R.string.erro_categoria_obrigatoria
            )
        }

        val precoTexto = price.trim().replace(",", ".")

        if (precoTexto.isEmpty()) {
            return Result.Invalid(Field.PRICE, R.string.erro_preco_obrigatorio)
        }

        val precoValor = precoTexto.toDoubleOrNull()

        if (precoValor == null || precoValor < 0) {
            return Result.Invalid(Field.PRICE, R.string.erro_preco_invalido)
        }

        val quantidadeTexto = quantity.trim()

        if (quantidadeTexto.isEmpty()) {
            return Result.Invalid(
                Field.QUANTITY,
                R.string.erro_quantidade_obrigatoria
            )
        }

        val quantidadeValor = quantidadeTexto.toIntOrNull()

        if (quantidadeValor == null || quantidadeValor < 0) {
            return Result.Invalid(
                Field.QUANTITY,
                R.string.erro_quantidade_invalida
            )
        }

        return Result.Valid(
            name = nomeLimpo,
            category = category.trim(),
            price = precoValor,
            quantity = quantidadeValor
        )
    }
}

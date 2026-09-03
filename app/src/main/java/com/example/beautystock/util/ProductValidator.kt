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
    enum class Field { NAME, CATEGORY, PRICE, COST, QUANTITY, MIN_STOCK }

    /**
     * Resultado da validação: os dados já convertidos quando estão
     * corretos, ou o campo e a mensagem do primeiro erro encontrado.
     */
    sealed interface Result {

        data class Valid(
            val name: String,
            val category: String,
            val price: Double,
            val costPrice: Double,
            val quantity: Int,
            val minStock: Int
        ) : Result

        data class Invalid(
            val field: Field,
            val messageRes: Int
        ) : Result
    }

    /** Converte um número escrito com vírgula ou ponto. */
    private fun toDecimal(texto: String): Double? =
        texto.trim().replace(",", ".").toDoubleOrNull()

    /**
     * Verifica os campos obrigatórios e converte os valores
     * numéricos. Devolve o primeiro erro encontrado, pela ordem em
     * que os campos aparecem no ecrã.
     */
    fun validate(
        name: String,
        category: String,
        price: String,
        cost: String,
        quantity: String,
        minStock: String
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

        if (price.isBlank()) {
            return Result.Invalid(Field.PRICE, R.string.erro_preco_obrigatorio)
        }

        val precoValor = toDecimal(price)

        if (precoValor == null || precoValor < 0) {
            return Result.Invalid(Field.PRICE, R.string.erro_preco_invalido)
        }

        // O preço de custo é opcional: em branco significa "não registado".
        val custoValor = if (cost.isBlank()) 0.0 else toDecimal(cost)

        if (custoValor == null || custoValor < 0) {
            return Result.Invalid(Field.COST, R.string.erro_custo_invalido)
        }

        if (custoValor > precoValor) {
            return Result.Invalid(Field.COST, R.string.erro_custo_acima_venda)
        }

        if (quantity.isBlank()) {
            return Result.Invalid(
                Field.QUANTITY,
                R.string.erro_quantidade_obrigatoria
            )
        }

        val quantidadeValor = quantity.trim().toIntOrNull()

        if (quantidadeValor == null || quantidadeValor < 0) {
            return Result.Invalid(
                Field.QUANTITY,
                R.string.erro_quantidade_invalida
            )
        }

        // Sem valor indicado assume-se o mínimo por omissão.
        val minimoValor = if (minStock.isBlank()) {
            StockLevel.DEFAULT_MIN
        } else {
            minStock.trim().toIntOrNull()
        }

        if (minimoValor == null || minimoValor < 0) {
            return Result.Invalid(
                Field.MIN_STOCK,
                R.string.erro_stock_minimo_invalido
            )
        }

        return Result.Valid(
            name = nomeLimpo,
            category = category.trim(),
            price = precoValor,
            costPrice = custoValor,
            quantity = quantidadeValor,
            minStock = minimoValor
        )
    }
}

package com.example.beautystock

import com.example.beautystock.util.StockLevel
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes à classificação das existências de um produto.
 */
class StockLevelTest {

    @Test
    fun `sem unidades o produto esta esgotado`() {
        assertEquals(StockLevel.Level.OUT, StockLevel.levelOf(0, 5))
    }

    @Test
    fun `ate ao minimo o stock esta em alerta`() {
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(1, 5))
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(5, 5))
    }

    @Test
    fun `acima do minimo o stock e suficiente`() {
        assertEquals(StockLevel.Level.OK, StockLevel.levelOf(6, 5))
        assertEquals(StockLevel.Level.OK, StockLevel.levelOf(250, 5))
    }

    @Test
    fun `cada produto usa o seu proprio minimo`() {
        // Doze unidades chegam para um mínimo de 5, mas não para 20.
        assertEquals(StockLevel.Level.OK, StockLevel.levelOf(12, 5))
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(12, 20))
    }

    @Test
    fun `sem minimo indicado usa o valor por omissao`() {
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(StockLevel.DEFAULT_MIN))
        assertEquals(StockLevel.Level.OK, StockLevel.levelOf(StockLevel.DEFAULT_MIN + 1))
    }
}

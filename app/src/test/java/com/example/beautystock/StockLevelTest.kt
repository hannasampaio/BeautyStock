package com.example.beautystock

import com.example.beautystock.util.StockLevel
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testes aos limites que classificam o nível de existências.
 */
class StockLevelTest {

    @Test
    fun `stock ate cinco unidades e critico`() {
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(0))
        assertEquals(StockLevel.Level.LOW, StockLevel.levelOf(5))
    }

    @Test
    fun `stock entre seis e dez unidades e reduzido`() {
        assertEquals(StockLevel.Level.MEDIUM, StockLevel.levelOf(6))
        assertEquals(StockLevel.Level.MEDIUM, StockLevel.levelOf(10))
    }

    @Test
    fun `acima de dez unidades o stock e suficiente`() {
        assertEquals(StockLevel.Level.AVAILABLE, StockLevel.levelOf(11))
        assertEquals(StockLevel.Level.AVAILABLE, StockLevel.levelOf(250))
    }
}

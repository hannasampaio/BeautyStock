package com.example.beautystock

import com.example.beautystock.util.Categories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes à lista de categorias usada em toda a aplicação.
 */
class CategoriesTest {

    @Test
    fun `a opcao Todas aparece em primeiro lugar no filtro`() {
        assertEquals(Categories.ALL, Categories.LIST_WITH_ALL.first())
    }

    @Test
    fun `a opcao Todas nao e uma categoria de produto`() {
        assertFalse(Categories.LIST.contains(Categories.ALL))
    }

    @Test
    fun `nao existem categorias repetidas`() {
        assertEquals(Categories.LIST.size, Categories.LIST.toSet().size)
    }

    @Test
    fun `o filtro tem uma opcao a mais do que as categorias`() {
        assertEquals(
            Categories.LIST.size + 1,
            Categories.LIST_WITH_ALL.size
        )
        assertTrue(Categories.LIST_WITH_ALL.containsAll(Categories.LIST))
    }
}

package com.example.beautystock

import com.example.beautystock.util.ProductValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes à validação do formulário de produtos.
 *
 * Como a validação está separada do ecrã, é possível testá-la
 * sem arrancar a aplicação nem usar um emulador.
 */
class ProductValidatorTest {

    private fun validar(
        name: String = "Batom Matte",
        category: String = "Maquilhagem",
        price: String = "6,90",
        quantity: String = "18"
    ) = ProductValidator.validate(name, category, price, quantity)

    @Test
    fun `dados corretos sao aceites`() {

        val resultado = validar()

        assertTrue(resultado is ProductValidator.Result.Valid)

        val valido = resultado as ProductValidator.Result.Valid

        assertEquals("Batom Matte", valido.name)
        assertEquals("Maquilhagem", valido.category)
        assertEquals(6.90, valido.price, 0.001)
        assertEquals(18, valido.quantity)
    }

    @Test
    fun `a virgula e aceite como separador decimal`() {

        val comVirgula = validar(price = "18,50")
        val comPonto = validar(price = "18.50")

        assertEquals(
            (comVirgula as ProductValidator.Result.Valid).price,
            (comPonto as ProductValidator.Result.Valid).price,
            0.001
        )
    }

    @Test
    fun `o nome nao pode ficar vazio`() {

        val resultado = validar(name = "   ")

        assertEquals(
            ProductValidator.Field.NAME,
            (resultado as ProductValidator.Result.Invalid).field
        )
    }

    @Test
    fun `a categoria tem de pertencer a lista`() {

        val resultado = validar(category = "Comida")

        assertEquals(
            ProductValidator.Field.CATEGORY,
            (resultado as ProductValidator.Result.Invalid).field
        )
    }

    @Test
    fun `o preco nao pode ser texto`() {

        val resultado = validar(price = "abc")

        assertEquals(
            ProductValidator.Field.PRICE,
            (resultado as ProductValidator.Result.Invalid).field
        )
    }

    @Test
    fun `a quantidade nao pode ser negativa`() {

        val resultado = validar(quantity = "-3")

        assertEquals(
            ProductValidator.Field.QUANTITY,
            (resultado as ProductValidator.Result.Invalid).field
        )
    }

    @Test
    fun `os espacos em volta do nome sao removidos`() {

        val resultado = validar(name = "  Sérum Facial  ")

        assertEquals(
            "Sérum Facial",
            (resultado as ProductValidator.Result.Valid).name
        )
    }
}

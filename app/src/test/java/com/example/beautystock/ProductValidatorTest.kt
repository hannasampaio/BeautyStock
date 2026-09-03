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
        cost: String = "3,10",
        quantity: String = "18",
        minStock: String = "6"
    ) = ProductValidator.validate(name, category, price, cost, quantity, minStock)

    private fun campoInvalido(resultado: ProductValidator.Result) =
        (resultado as ProductValidator.Result.Invalid).field

    @Test
    fun `dados corretos sao aceites`() {

        val resultado = validar()

        assertTrue(resultado is ProductValidator.Result.Valid)

        val valido = resultado as ProductValidator.Result.Valid

        assertEquals("Batom Matte", valido.name)
        assertEquals("Maquilhagem", valido.category)
        assertEquals(6.90, valido.price, 0.001)
        assertEquals(3.10, valido.costPrice, 0.001)
        assertEquals(18, valido.quantity)
        assertEquals(6, valido.minStock)
    }

    @Test
    fun `a virgula e aceite como separador decimal`() {

        val comVirgula = validar(price = "18,50") as ProductValidator.Result.Valid
        val comPonto = validar(price = "18.50") as ProductValidator.Result.Valid

        assertEquals(comVirgula.price, comPonto.price, 0.001)
    }

    @Test
    fun `o nome nao pode ficar vazio`() {
        assertEquals(ProductValidator.Field.NAME, campoInvalido(validar(name = "   ")))
    }

    @Test
    fun `a categoria tem de pertencer a lista`() {
        assertEquals(
            ProductValidator.Field.CATEGORY,
            campoInvalido(validar(category = "Comida"))
        )
    }

    @Test
    fun `o preco nao pode ser texto`() {
        assertEquals(ProductValidator.Field.PRICE, campoInvalido(validar(price = "abc")))
    }

    @Test
    fun `o custo nao pode ser superior ao preco de venda`() {
        assertEquals(
            ProductValidator.Field.COST,
            campoInvalido(validar(price = "10", cost = "12"))
        )
    }

    @Test
    fun `o custo e opcional`() {

        val resultado = validar(cost = "") as ProductValidator.Result.Valid

        assertEquals(0.0, resultado.costPrice, 0.001)
    }

    @Test
    fun `a quantidade nao pode ser negativa`() {
        assertEquals(
            ProductValidator.Field.QUANTITY,
            campoInvalido(validar(quantity = "-3"))
        )
    }

    @Test
    fun `stock zero e valido porque o produto pode estar esgotado`() {

        val resultado = validar(quantity = "0") as ProductValidator.Result.Valid

        assertEquals(0, resultado.quantity)
    }

    @Test
    fun `sem stock minimo indicado assume o valor por omissao`() {

        val resultado = validar(minStock = "") as ProductValidator.Result.Valid

        assertEquals(5, resultado.minStock)
    }

    @Test
    fun `os espacos em volta do nome sao removidos`() {

        val resultado = validar(name = "  Sérum Facial  ") as ProductValidator.Result.Valid

        assertEquals("Sérum Facial", resultado.name)
    }
}

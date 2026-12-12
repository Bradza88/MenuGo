package com.example.menugo.viewmodel

import com.example.menugo.data.memory.MemoryDataRepository
import com.example.menugo.domain.model.ProductCategory
import com.example.menugo.domain.model.ProductFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun combinesSearchCategoryPriceAndPromotionFilters() = runTest {
        val repository = MemoryDataRepository()
        val viewModel = CatalogViewModel(repository)

        viewModel.search(" FRIES ")
        viewModel.selectCategory(ProductCategory.SIDES)
        viewModel.setMinPrice(150000L)
        viewModel.setMaxPrice(200000L)
        viewModel.setOnlyPromotions(true)

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertNull(state.error)
        assertEquals(1, state.products.size)
        assertEquals("product-2", state.products.single().id)
    }

    @Test
    fun clearingFiltersRestoresTheCatalog() = runTest {
        val repository = MemoryDataRepository()
        val viewModel = CatalogViewModel(repository)

        advanceUntilIdle()

        val initialProducts = viewModel.uiState.value.products

        viewModel.search("missing-product")
        viewModel.setOnlyPromotions(true)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.clearFilters()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(ProductFilter(), state.filter)
        assertEquals(initialProducts, state.products)
        assertNull(state.error)
    }

    @Test
    fun refreshRemovesUnavailableProductsFromCustomerCatalog() = runTest {
        val repository = MemoryDataRepository()
        val viewModel = CatalogViewModel(repository)

        advanceUntilIdle()

        assertTrue(
            viewModel.uiState.value.products.any {
                it.id == "product-1"
            }
        )

        val product = requireNotNull(
            repository.getProductById("product-1")
        )

        repository.updateProduct(
            product.copy(isAvailable = false)
        )

        viewModel.refresh()

        advanceUntilIdle()

        assertTrue(
            viewModel.uiState.value.products.none {
                it.id == "product-1"
            }
        )

        assertEquals(
            false,
            repository.getProductById("product-1")?.isAvailable
        )
    }
}
package com.robin.v2exdemo.viewmodel

import com.robin.v2exdemo.data.model.bean.NodeInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShowViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun node(name: String) = NodeInfo(
        aliases = null,
        avatar_large = null,
        avatar_mini = null,
        avatar_normal = null,
        footer = null,
        header = "节点 $name",
        id = name.hashCode(),
        name = name,
        parent_node_name = null,
        root = false,
        stars = 0,
        title = name,
        title_alternative = null,
        topics = 0,
        url = "https://www.v2ex.com/go/$name"
    )

    @Test
    fun `all nodes loaded successfully`() = runTest(testDispatcher) {
        val viewModel = ShowViewModel(
            nodeSource = { name -> node(name) },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(ShowViewModel.NODE_NAMES.toSet(), state.nodes.keys)
        assertTrue(state.loaded)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `partial failure still exposes successful nodes`() = runTest(testDispatcher) {
        val viewModel = ShowViewModel(
            nodeSource = { name ->
                if (name == "android") {
                    throw IllegalStateException("boom")
                }
                node(name)
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(setOf("python", "ios"), state.nodes.keys)
        assertTrue(state.loaded)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `all nodes failure leaves empty map and error`() = runTest(testDispatcher) {
        val viewModel = ShowViewModel(
            nodeSource = { throw IllegalStateException("boom") },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.nodes.isEmpty())
        assertTrue(state.loaded)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `retry after failure loads nodes and clears error`() = runTest(testDispatcher) {
        var shouldFail = true
        val viewModel = ShowViewModel(
            nodeSource = { name ->
                if (shouldFail) {
                    throw IllegalStateException("boom")
                }
                node(name)
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.nodes.isEmpty())
        assertNotNull(viewModel.uiState.value.errorMessage)

        shouldFail = false
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(ShowViewModel.NODE_NAMES.toSet(), state.nodes.keys)
        assertNull(state.errorMessage)
    }

    @Test
    fun `refresh while request is running is ignored`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        var requestCount = 0
        val viewModel = ShowViewModel(
            nodeSource = { name ->
                requestCount++
                gate.await()
                node(name)
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(ShowViewModel.NODE_NAMES.size, requestCount)

        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(ShowViewModel.NODE_NAMES.size, requestCount)

        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(ShowViewModel.NODE_NAMES.toSet(), viewModel.uiState.value.nodes.keys)
    }

    @Test
    fun `consumeError clears error message`() = runTest(testDispatcher) {
        val viewModel = ShowViewModel(
            nodeSource = { throw IllegalStateException("boom") },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.consumeError()
        assertNull(viewModel.uiState.value.errorMessage)
    }
}

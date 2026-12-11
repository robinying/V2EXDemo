package com.robin.v2exdemo.viewmodel

import com.robin.v2exdemo.data.model.bean.HotBean
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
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
class TopicListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeTopicListViewModel(
        private val source: suspend () -> ArrayList<HotBean>,
        ioDispatcher: CoroutineDispatcher
    ) : TopicListViewModel(ioDispatcher) {
        override suspend fun fetchTopics(): ArrayList<HotBean> = source()
    }

    private fun topic(id: Int) = HotBean(
        content = null,
        content_rendered = null,
        created = 1_700_000_000,
        id = id,
        last_modified = 1_700_000_000L,
        last_reply_by = null,
        last_touched = 1_700_000_000L,
        member = null,
        node = null,
        replies = 0,
        title = "主题$id",
        url = "https://www.v2ex.com/t/$id"
    )

    @Test
    fun `initial load success exposes topics and clears loading`() = runTest(testDispatcher) {
        val viewModel = FakeTopicListViewModel(
            source = { arrayListOf(topic(1), topic(2)) },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        assertTrue(viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(1, 2), state.topics.map { it.id })
        assertTrue(state.loaded)
        assertFalse(state.isLoading)
        assertFalse(state.isRefreshing)
        assertNull(state.errorMessage)
    }

    @Test
    fun `initial load failure exposes error and empty list`() = runTest(testDispatcher) {
        val viewModel = FakeTopicListViewModel(
            source = { throw IllegalStateException("boom") },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.topics.isEmpty())
        assertTrue(state.loaded)
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `empty success marks list as loaded without error`() = runTest(testDispatcher) {
        val viewModel = FakeTopicListViewModel(
            source = { arrayListOf() },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.topics.isEmpty())
        assertTrue(state.loaded)
        assertNull(state.errorMessage)
    }

    @Test
    fun `user refresh shows refreshing state and replaces topics`() = runTest(testDispatcher) {
        var requestCount = 0
        val viewModel = FakeTopicListViewModel(
            source = {
                requestCount++
                if (requestCount == 1) {
                    arrayListOf(topic(1))
                } else {
                    arrayListOf(topic(2), topic(3))
                }
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        viewModel.refresh(isUserTriggered = true)
        assertTrue(viewModel.uiState.value.isRefreshing)
        assertFalse(viewModel.uiState.value.isLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(2, 3), state.topics.map { it.id })
        assertFalse(state.isRefreshing)
        assertNull(state.errorMessage)
    }

    @Test
    fun `refresh failure keeps previous topics and reports error`() = runTest(testDispatcher) {
        var requestCount = 0
        val viewModel = FakeTopicListViewModel(
            source = {
                requestCount++
                if (requestCount == 1) {
                    arrayListOf(topic(1))
                } else {
                    throw IllegalStateException("boom")
                }
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()

        viewModel.refresh(isUserTriggered = true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(1), state.topics.map { it.id })
        assertNotNull(state.errorMessage)
        assertFalse(state.isRefreshing)
        assertFalse(state.isLoading)
    }

    @Test
    fun `refresh while request is running is ignored`() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        var requestCount = 0
        val viewModel = FakeTopicListViewModel(
            source = {
                requestCount++
                gate.await()
                arrayListOf(topic(1))
            },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(1, requestCount)
        assertTrue(viewModel.uiState.value.isLoading)

        viewModel.refresh(isUserTriggered = true)
        advanceUntilIdle()
        assertEquals(1, requestCount)

        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.topics.size)
    }

    @Test
    fun `consumeError clears error message`() = runTest(testDispatcher) {
        val viewModel = FakeTopicListViewModel(
            source = { throw IllegalStateException("boom") },
            ioDispatcher = testDispatcher
        )

        viewModel.refresh()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.consumeError()
        assertNull(viewModel.uiState.value.errorMessage)
    }
}

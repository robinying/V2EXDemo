package com.robin.v2exdemo.viewmodel

import androidx.lifecycle.viewModelScope
import com.robin.v2exdemo.data.model.bean.HotBean
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.hgj.jetpackmvvm.base.viewmodel.BaseViewModel
import me.hgj.jetpackmvvm.network.ExceptionHandle

/**
 * 主题列表页面状态。与 Compose 直接对接，列表数据在刷新失败时仍然保留。
 */
data class TopicListUiState(
    val topics: List<HotBean> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val loaded: Boolean = false,
    val errorMessage: String? = null
)

/**
 * 热门/最新主题列表的公共逻辑，子类只需提供数据源。
 */
abstract class TopicListViewModel(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(TopicListUiState())
    val uiState: StateFlow<TopicListUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    /** 子类提供实际请求，例如 [HotViewModel] 请求热门主题。 */
    protected abstract suspend fun fetchTopics(): ArrayList<HotBean>

    /**
     * 拉取列表数据。
     * @param isUserTriggered 用户下拉刷新时为 true，用于展示下拉指示器
     */
    fun refresh(isUserTriggered: Boolean = false) {
        if (refreshJob?.isActive == true) {
            return
        }
        _uiState.update { state ->
            state.copy(
                isLoading = state.topics.isEmpty() && !isUserTriggered,
                isRefreshing = isUserTriggered,
                errorMessage = null
            )
        }
        refreshJob = viewModelScope.launch {
            runCatching {
                withContext(ioDispatcher) { fetchTopics() }
            }.onSuccess { topics ->
                _uiState.update { state ->
                    state.copy(
                        topics = topics,
                        isLoading = false,
                        isRefreshing = false,
                        loaded = true,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isRefreshing = false,
                        loaded = true,
                        errorMessage = ExceptionHandle.handleException(throwable).errorMsg
                    )
                }
            }
        }
    }

    /** 错误提示展示后调用，避免重复弹 Snackbar。 */
    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

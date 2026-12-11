package com.robin.v2exdemo.viewmodel

import androidx.lifecycle.viewModelScope
import com.robin.v2exdemo.app.network.apiService
import com.robin.v2exdemo.data.model.bean.NodeInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.hgj.jetpackmvvm.base.viewmodel.BaseViewModel
import me.hgj.jetpackmvvm.network.ExceptionHandle

/**
 * 节点页状态。三个节点并发请求，任一失败不影响其他节点展示。
 */
data class NodeUiState(
    val nodes: Map<String, NodeInfo> = emptyMap(),
    val isLoading: Boolean = false,
    val loaded: Boolean = false,
    val errorMessage: String? = null
)

class ShowViewModel(
    private val nodeSource: suspend (String) -> NodeInfo,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseViewModel() {

    constructor() : this({ name -> apiService.getNodeInfo(name) })

    companion object {
        val NODE_NAMES = listOf("python", "android", "ios")
    }

    private val _uiState = MutableStateFlow(NodeUiState())
    val uiState: StateFlow<NodeUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    fun refresh() {
        if (refreshJob?.isActive == true) {
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        refreshJob = viewModelScope.launch {
            val results = coroutineScope {
                NODE_NAMES.map { name ->
                    async {
                        name to runCatching {
                            withContext(ioDispatcher) { nodeSource(name) }
                        }
                    }
                }.awaitAll()
            }
            val newNodes = results.mapNotNull { (name, result) ->
                result.getOrNull()?.let { name to it }
            }.toMap()
            val error = results.firstNotNullOfOrNull { (_, result) ->
                result.exceptionOrNull()?.let { ExceptionHandle.handleException(it).errorMsg }
            }
            _uiState.update { state ->
                state.copy(
                    nodes = state.nodes + newNodes,
                    isLoading = false,
                    loaded = true,
                    errorMessage = error
                )
            }
        }
    }

    /** 错误提示展示后调用，避免重复弹 Snackbar。 */
    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

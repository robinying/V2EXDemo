package com.robin.v2exdemo.viewmodel

import com.robin.v2exdemo.app.network.apiService
import com.robin.v2exdemo.data.model.bean.HotBean

class LatestViewModel : TopicListViewModel() {
    override suspend fun fetchTopics(): ArrayList<HotBean> = apiService.getLatestList()
}

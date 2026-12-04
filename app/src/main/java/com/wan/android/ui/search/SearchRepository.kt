package com.wan.android.ui.search

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tencent.mmkv.MMKV
import com.wan.android.bean.HotSearchEntity
import com.wan.android.http.ApiService
import com.wan.core.mvvm.BaseRepository
import com.wan.core.mvvm.Result
import javax.inject.Inject

class SearchRepository @Inject constructor(private val apiService: ApiService) : BaseRepository() {

    companion object {
        private const val SEARCH_HISTORY_KEY = "search_history"
    }

    private val mmkv by lazy { MMKV.defaultMMKV() }
    private val gson by lazy { Gson() }

    fun queryAll(): List<String> {
        val json = mmkv.decodeString(SEARCH_HISTORY_KEY)
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSearchKey(key: String) {
        if (key.isBlank()) return
        val list = queryAll().toMutableList()
        list.remove(key)
        list.add(0, key)
        mmkv.encode(SEARCH_HISTORY_KEY, gson.toJson(list))
    }

    fun deleteByKey(key: String) {
        val list = queryAll().toMutableList()
        if (list.remove(key)) {
            mmkv.encode(SEARCH_HISTORY_KEY, gson.toJson(list))
        }
    }

    fun clearAll() {
        mmkv.remove(SEARCH_HISTORY_KEY)
    }

    suspend fun getHotSearchData(): Result<MutableList<HotSearchEntity>> {
        return safeApiCall { requestHotSearchData() }
    }

    private suspend fun requestHotSearchData(): Result<MutableList<HotSearchEntity>> {
        return executeResponse(apiService.getHotSearchData())
    }
}
package com.wan.core.router

import android.content.Context
import android.os.Bundle

/**
 * 路由请求数据包装类
 */
data class RouteRequest(
    val context: Context,
    val path: String,
    val params: Bundle = Bundle(),
    val flags: Int = 0,
    val requestCode: Int? = null,
    val options: Bundle? = null,
    val extras: MutableMap<String, Any> = mutableMapOf(),
    val interceptors: List<RouterInterceptor> = emptyList()
)

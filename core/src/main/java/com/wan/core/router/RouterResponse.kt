package com.wan.core.router

/**
 * 路由导航结果响应
 */
sealed class RouterResponse {
    object Success : RouterResponse()
    data class Intercepted(val reason: String? = null) : RouterResponse()
    data class Error(val throwable: Throwable) : RouterResponse()
}

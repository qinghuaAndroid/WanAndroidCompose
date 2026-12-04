package com.wan.core.router

/**
 * 路由拦截器接口（类似 OkHttp Interceptor）
 */
interface RouterInterceptor {
    fun intercept(chain: RouterChain): RouterResponse
}

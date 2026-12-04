package com.wan.core.router

/**
 * 路由责任链接口及实现
 */
interface RouterChain {
    val request: RouteRequest
    fun proceed(request: RouteRequest): RouterResponse
}

internal class RealRouterChain(
    private val interceptors: List<RouterInterceptor>,
    private val index: Int,
    override val request: RouteRequest,
    private val finalAction: (RouteRequest) -> RouterResponse
) : RouterChain {

    override fun proceed(request: RouteRequest): RouterResponse {
        if (index < interceptors.size) {
            val nextChain = RealRouterChain(interceptors, index + 1, request, finalAction)
            val interceptor = interceptors[index]
            return interceptor.intercept(nextChain)
        }
        return finalAction(request)
    }
}

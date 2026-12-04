package com.wan.core.router

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.fragment.app.Fragment

/**
 * 路由框架核心单例管理者
 */
object Router {
    private const val TAG = "Router"
    private val globalInterceptors = mutableListOf<RouterInterceptor>()

    fun register(path: String, clazz: Class<out Activity>) {
        RouteTable.register(path, clazz)
    }

    fun register(vararg pairs: Pair<String, Class<out Activity>>) {
        RouteTable.register(*pairs)
    }

    fun addGlobalInterceptor(interceptor: RouterInterceptor) {
        if (!globalInterceptors.contains(interceptor)) {
            globalInterceptors.add(interceptor)
        }
    }

    fun removeGlobalInterceptor(interceptor: RouterInterceptor) {
        globalInterceptors.remove(interceptor)
    }

    fun clearGlobalInterceptors() {
        globalInterceptors.clear()
    }

    fun with(context: Context): RouteBuilder {
        return RouteBuilder(context)
    }

    internal fun navigate(request: RouteRequest): RouterResponse {
        val allInterceptors = mutableListOf<RouterInterceptor>().apply {
            addAll(globalInterceptors)
            addAll(request.interceptors)
        }

        val chain = RealRouterChain(
            interceptors = allInterceptors,
            index = 0,
            request = request,
            finalAction = { req -> executeNavigation(req) }
        )

        return try {
            chain.proceed(request)
        } catch (e: Throwable) {
            Log.e(TAG, "Navigation error for path: ${request.path}", e)
            RouterResponse.Error(e)
        }
    }

    private fun executeNavigation(request: RouteRequest): RouterResponse {
        val targetClass = RouteTable.get(request.path)
            ?: return RouterResponse.Error(IllegalArgumentException("Route not found for path: ${request.path}"))

        val intent = Intent(request.context, targetClass).apply {
            putExtras(request.params)
            if (request.flags != 0) {
                flags = request.flags
            }
            if (request.context !is Activity && (flags and Intent.FLAG_ACTIVITY_NEW_TASK) == 0) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        val context = request.context
        if (context is Activity && request.requestCode != null) {
            context.startActivityForResult(intent, request.requestCode, request.options)
        } else {
            context.startActivity(intent, request.options)
        }

        return RouterResponse.Success
    }
}

// 扩展函数：便利的 routerTo 调用
fun Context.routerTo(path: String): RouteBuilder = Router.with(this).to(path)
fun Fragment.routerTo(path: String): RouteBuilder = Router.with(requireContext()).to(path)

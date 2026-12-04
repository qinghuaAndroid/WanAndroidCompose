package com.wan.core.router

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import java.io.Serializable

/**
 * 构建者模式：用于配置目标路由、携带参数、添加特定场景拦截器等
 */
class RouteBuilder(
    private val context: Context
) {
    private var path: String = ""
    private val params = Bundle()
    private var flags: Int = 0
    private var requestCode: Int? = null
    private var options: Bundle? = null
    private val extras = mutableMapOf<String, Any>()
    private val interceptors = mutableListOf<RouterInterceptor>()

    fun to(path: String): RouteBuilder = apply {
        this.path = path
    }

    fun withParam(key: String, value: Any?): RouteBuilder = apply {
        when (value) {
            is String -> params.putString(key, value)
            is Int -> params.putInt(key, value)
            is Boolean -> params.putBoolean(key, value)
            is Long -> params.putLong(key, value)
            is Float -> params.putFloat(key, value)
            is Double -> params.putDouble(key, value)
            is Parcelable -> params.putParcelable(key, value)
            is Serializable -> params.putSerializable(key, value)
            is Bundle -> params.putAll(value)
            null -> {}
            else -> throw IllegalArgumentException("Unsupported parameter type: ${value.javaClass.name}")
        }
    }

    fun withString(key: String, value: String?): RouteBuilder = apply {
        params.putString(key, value)
    }

    fun withInt(key: String, value: Int): RouteBuilder = apply {
        params.putInt(key, value)
    }

    fun withBoolean(key: String, value: Boolean): RouteBuilder = apply {
        params.putBoolean(key, value)
    }

    fun withParcelable(key: String, value: Parcelable?): RouteBuilder = apply {
        params.putParcelable(key, value)
    }

    fun withSerializable(key: String, value: Serializable?): RouteBuilder = apply {
        params.putSerializable(key, value)
    }

    fun withBundle(bundle: Bundle): RouteBuilder = apply {
        params.putAll(bundle)
    }

    fun withFlags(flags: Int): RouteBuilder = apply {
        this.flags = flags
    }

    fun addFlags(flags: Int): RouteBuilder = apply {
        this.flags = this.flags or flags
    }

    fun withRequestCode(requestCode: Int): RouteBuilder = apply {
        this.requestCode = requestCode
    }

    fun withOptions(options: Bundle?): RouteBuilder = apply {
        this.options = options
    }

    fun withExtra(key: String, value: Any): RouteBuilder = apply {
        this.extras[key] = value
    }

    fun withNeedLogin(needLogin: Boolean = true): RouteBuilder = apply {
        this.extras["needLogin"] = needLogin
    }

    fun addInterceptor(interceptor: RouterInterceptor): RouteBuilder = apply {
        this.interceptors.add(interceptor)
    }

    fun addInterceptors(interceptors: List<RouterInterceptor>): RouteBuilder = apply {
        this.interceptors.addAll(interceptors)
    }

    fun build(): RouteRequest {
        return RouteRequest(
            context = context,
            path = path,
            params = params,
            flags = flags,
            requestCode = requestCode,
            options = options,
            extras = extras,
            interceptors = interceptors.toList()
        )
    }

    fun navigation(): RouterResponse {
        return Router.navigate(build())
    }
}

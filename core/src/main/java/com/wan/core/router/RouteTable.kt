package com.wan.core.router

import android.app.Activity
import java.util.concurrent.ConcurrentHashMap

/**
 * 集中路由表，存放路由路径与 Activity Class 的映射
 */
object RouteTable {
    private val routes = ConcurrentHashMap<String, Class<out Activity>>()

    fun register(path: String, clazz: Class<out Activity>) {
        routes[path] = clazz
    }

    fun register(vararg pairs: Pair<String, Class<out Activity>>) {
        pairs.forEach { (path, clazz) ->
            routes[path] = clazz
        }
    }

    fun get(path: String): Class<out Activity>? = routes[path]

    fun contains(path: String): Boolean = routes.containsKey(path)

    fun clear() {
        routes.clear()
    }

    fun getAllRoutes(): Map<String, Class<out Activity>> = routes.toMap()
}

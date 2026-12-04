package com.wan.core.router

import android.app.Activity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TestActivity : Activity()

class RouterTest {

    @Before
    fun setup() {
        RouteTable.clear()
        Router.clearGlobalInterceptors()
    }

    @Test
    fun testRouteRegistration() {
        RouteTable.register(RoutePath.MAIN, TestActivity::class.java)
        assertTrue(RouteTable.contains(RoutePath.MAIN))
        assertEquals(TestActivity::class.java, RouteTable.get(RoutePath.MAIN))
    }

    @Test
    fun testRouteBuilderBuildsRequest() {
        val customInterceptor = object : RouterInterceptor {
            override fun intercept(chain: RouterChain): RouterResponse = chain.proceed(chain.request)
        }

        val request = RouteBuilder(TestActivity())
            .to(RoutePath.SEARCH)
            .withNeedLogin(true)
            .withExtra("customKey", "customValue")
            .addInterceptor(customInterceptor)
            .build()

        assertEquals(RoutePath.SEARCH, request.path)
        assertEquals(true, request.extras["needLogin"])
        assertEquals("customValue", request.extras["customKey"])
        assertEquals(1, request.interceptors.size)
        assertEquals(customInterceptor, request.interceptors[0])
    }

    @Test
    fun testGlobalAndSpecificInterceptors() {
        var globalInterceptorExecuted = false
        var specificInterceptorExecuted = false

        val globalInterceptor = object : RouterInterceptor {
            override fun intercept(chain: RouterChain): RouterResponse {
                globalInterceptorExecuted = true
                return chain.proceed(chain.request)
            }
        }

        val specificInterceptor = object : RouterInterceptor {
            override fun intercept(chain: RouterChain): RouterResponse {
                specificInterceptorExecuted = true
                return RouterResponse.Intercepted("Custom block")
            }
        }

        Router.addGlobalInterceptor(globalInterceptor)
        RouteTable.register(RoutePath.MAIN, TestActivity::class.java)

        val response = RouteBuilder(TestActivity())
            .to(RoutePath.MAIN)
            .addInterceptor(specificInterceptor)
            .navigation()

        assertTrue(globalInterceptorExecuted)
        assertTrue(specificInterceptorExecuted)
        assertTrue(response is RouterResponse.Intercepted)
        assertEquals("Custom block", (response as RouterResponse.Intercepted).reason)
    }
}

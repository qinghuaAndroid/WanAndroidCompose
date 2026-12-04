package com.wan.common.router.interceptor

import com.tencent.mmkv.MMKV
import com.wan.common.constant.Const
import com.wan.core.ext.showToast
import com.wan.core.router.RoutePath
import com.wan.core.router.Router
import com.wan.core.router.RouterChain
import com.wan.core.router.RouterInterceptor
import com.wan.core.router.RouterResponse

/**
 * 特定场景登录校验拦截器：使用构建者模式在特定跳转时通过 addInterceptor(LoginInterceptor()) 动态传入，
 * 触发时自动校验登录状态，未登录则提示并重定向至登录页。
 */
class LoginInterceptor : RouterInterceptor {
    override fun intercept(chain: RouterChain): RouterResponse {
        val request = chain.request
        val isLogin = MMKV.defaultMMKV().decodeBool(Const.IS_LOGIN, false)

        if (!isLogin) {
            showToast("请先登录")
            Router.with(request.context)
                .to(RoutePath.LOGIN)
                .navigation()
            return RouterResponse.Intercepted("Need login")
        }
        return chain.proceed(request)
    }
}

package com.wan.core.network.interceptor

import com.wan.core.utils.SettingUtil
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.Random

/**
 * 模拟弱网拦截器
 * 支持通过 SettingUtil 动态开关、配置延迟时间和随机失败率。
 */
class WeakNetworkInterceptor : Interceptor {

    private val random = Random()

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!SettingUtil.isWeakNetworkEnabled) {
            return chain.proceed(chain.request())
        }

        // 模拟随机失败 / 超时
        val currentFailureRate = SettingUtil.weakNetworkFailureRate
        if ((currentFailureRate > 0f) && (random.nextFloat() < currentFailureRate)) {
            throw IOException("Weak network simulation: Request timed out or failed randomly")
        }

        // 模拟网络延迟
        val delay = SettingUtil.weakNetworkDelay
        if (delay > 0) {
            try {
                Thread.sleep(delay)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
        }

        return chain.proceed(chain.request())
    }
}

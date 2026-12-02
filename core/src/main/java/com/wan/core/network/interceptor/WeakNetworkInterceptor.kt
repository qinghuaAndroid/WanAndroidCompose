package com.wan.core.network.interceptor

import com.tencent.mmkv.MMKV
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.Random

/**
 * 模拟弱网拦截器
 * 支持通过 MMKV 动态开关、配置延迟时间和随机失败率。
 */
class WeakNetworkInterceptor(
    private val defaultDelayMs: Long = 2000L,
    private val failureRate: Float = 0.0f
) : Interceptor {

    companion object {
        const val KEY_WEAK_NETWORK = "switch_weak_network"
        const val KEY_WEAK_NETWORK_DELAY = "weak_network_delay"
        const val KEY_WEAK_NETWORK_FAILURE_RATE = "weak_network_failure_rate"

        fun isEnabled(): Boolean {
            return try {
                MMKV.defaultMMKV().decodeBool(KEY_WEAK_NETWORK, false)
            } catch (_: Exception) {
                false
            }
        }

        fun setEnabled(enabled: Boolean) {
            try {
                MMKV.defaultMMKV().encode(KEY_WEAK_NETWORK, enabled)
            } catch (_: Exception) {
                // ignore
            }
        }
    }

    private val random = Random()

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!isEnabled()) {
            return chain.proceed(chain.request())
        }

        // 模拟随机失败 / 超时
        val currentFailureRate = try {
            MMKV.defaultMMKV().decodeFloat(KEY_WEAK_NETWORK_FAILURE_RATE, failureRate)
        } catch (_: Exception) {
            failureRate
        }

        if (currentFailureRate > 0f && random.nextFloat() < currentFailureRate) {
            throw IOException("Weak network simulation: Request timed out or failed randomly")
        }

        // 模拟网络延迟
        val delay = try {
            MMKV.defaultMMKV().decodeLong(KEY_WEAK_NETWORK_DELAY, defaultDelayMs)
        } catch (_: Exception) {
            defaultDelayMs
        }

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

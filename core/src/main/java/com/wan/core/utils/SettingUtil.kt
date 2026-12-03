package com.wan.core.utils

import android.graphics.Color
import com.tencent.mmkv.MMKV
import com.wan.core.R
import splitties.init.appCtx
import splitties.resources.color

/**
 * 设置与开发者配置工具类
 */
object SettingUtil {

    private const val KEY_COLOR = "color"
    private const val KEY_SWITCH_NIGHT_MODE = "switch_nightMode"
    private const val KEY_SWITCH_WEAK_NETWORK = "switch_weak_network"
    private const val KEY_WEAK_NETWORK_DELAY = "weak_network_delay"
    private const val KEY_WEAK_NETWORK_FAILURE_RATE = "weak_network_failure_rate"

    private val mmkv by lazy { MMKV.defaultMMKV() }

    // 主题颜色
    var color: Int
        get() {
            val defaultColor = appCtx.color(R.color.Blue)
            val c = mmkv.decodeInt(KEY_COLOR, defaultColor)
            return if ((c != 0) && (Color.alpha(c) != 255)) {
                defaultColor
            } else c
        }
        set(value) {
            mmkv.encode(KEY_COLOR, value)
        }

    // 夜间模式
    var isNightMode: Boolean
        get() = mmkv.decodeBool(KEY_SWITCH_NIGHT_MODE, false)
        set(value) {
            mmkv.encode(KEY_SWITCH_NIGHT_MODE, value)
        }

    // 弱网模拟配置
    var isWeakNetworkEnabled: Boolean
        get() = mmkv.decodeBool(KEY_SWITCH_WEAK_NETWORK, false)
        set(value) {
            mmkv.encode(KEY_SWITCH_WEAK_NETWORK, value)
        }

    var weakNetworkDelay: Long
        get() = mmkv.decodeLong(KEY_WEAK_NETWORK_DELAY, 2000L)
        set(value) {
            mmkv.encode(KEY_WEAK_NETWORK_DELAY, value)
        }

    var weakNetworkFailureRate: Float
        get() = mmkv.decodeFloat(KEY_WEAK_NETWORK_FAILURE_RATE, 0.0f)
        set(value) {
            mmkv.encode(KEY_WEAK_NETWORK_FAILURE_RATE, value)
        }
}

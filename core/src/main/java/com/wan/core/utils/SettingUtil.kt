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

    private val mmkv: MMKV
        get() = MMKV.defaultMMKV()

    // 主题颜色
    var color: Int
        get() {
            val defaultColor = appCtx.color(R.color.Blue)
            val c = mmkv.decodeInt("color", defaultColor)
            return if ((c != 0) && (Color.alpha(c) != 255)) {
                defaultColor
            } else c
        }
        set(value) {
            mmkv.encode("color", value)
        }

    // 夜间模式
    var isNightMode: Boolean
        get() = mmkv.decodeBool("switch_nightMode", false)
        set(value) {
            mmkv.encode("switch_nightMode", value)
        }

    // 弱网模拟配置
    var isWeakNetworkEnabled: Boolean
        get() = mmkv.decodeBool("switch_weak_network", false)
        set(value) {
            mmkv.encode("switch_weak_network", value)
        }

    var weakNetworkDelay: Long
        get() = mmkv.decodeLong("weak_network_delay", 2000L)
        set(value) {
            mmkv.encode("weak_network_delay", value)
        }

    var weakNetworkFailureRate: Float
        get() = mmkv.decodeFloat("weak_network_failure_rate", 0.0f)
        set(value) {
            mmkv.encode("weak_network_failure_rate", value)
        }
}

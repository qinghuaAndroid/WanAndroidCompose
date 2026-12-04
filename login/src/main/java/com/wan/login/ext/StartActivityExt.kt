package com.wan.login.ext

import android.app.Activity
import androidx.fragment.app.Fragment
import com.wan.core.router.RoutePath
import com.wan.core.router.Router

/**
 * @author cy
 * Create at 2020/4/13.
 */
internal fun Fragment.startActivity(clazz: Class<*>, needLogin: Boolean = false) {
    val context = activity ?: return
    Router.with(context)
        .to(RoutePath.LOGIN)
        .withNeedLogin(needLogin)
        .navigation()
}

internal fun Activity.startActivity(clazz: Class<*>, needLogin: Boolean = false) {
    Router.with(this)
        .to(RoutePath.LOGIN)
        .withNeedLogin(needLogin)
        .navigation()
}

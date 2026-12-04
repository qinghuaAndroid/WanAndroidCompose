package  com.wan.android.ui.system

import android.content.Intent
import android.view.View
import com.wan.android.bean.SystemListEntity
import com.wan.android.constant.Const
import com.wan.core.router.RoutePath
import com.wan.core.router.Router

/**
 * @author cy
 * Create at 2020/5/9.
 */
class SystemListPresenter {

    val clickLabel: (View, SystemListEntity.ChildrenBean) -> Unit = { view, childrenBean -> clickLabel(view, childrenBean) }

    private fun clickLabel(view: View, childrenBean: SystemListEntity.ChildrenBean) {
        val context = view.context ?: return
        val id = childrenBean.id
        val title = childrenBean.name
        Router.with(context)
            .to(RoutePath.SYSTEM)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .withInt(Const.SYSTEM_ID, id)
            .withString(Const.SYSTEM_TITLE, title)
            .navigation()
    }
}

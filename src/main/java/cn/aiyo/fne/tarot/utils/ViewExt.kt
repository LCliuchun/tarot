package cn.aiyo.fne.tarot.utils

import android.view.View

inline fun View.setOnSingleClickListener(
    clickDelayTime: Int = 1000,
    crossinline action: (view: View) -> Unit
) {
    var lastClickTime: Long = 0
    val onClickListener = View.OnClickListener { v ->
        val curClickTime = System.currentTimeMillis()
        if ((curClickTime - lastClickTime) >= clickDelayTime) {
            // 超过点击间隔后再将lastClickTime重置为当前点击时间
            lastClickTime = curClickTime
            action(v)
        }
    }
    setOnClickListener(onClickListener)
}
package cn.aiyo.fne.tarot.utils

import android.content.Context
import android.widget.Toast

object ToastUtils {
    fun showShort(context: Context,msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
}
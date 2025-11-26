package cn.aiyo.fne.tarot.utils

import android.util.Log

object Logger {
    fun i(tag: String, msg: String) {
        Log.i(tag, msg)
    }
    fun e(tag: String, msg: String) {
        Log.e(tag, msg)
    }
}
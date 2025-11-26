package cn.aiyo.fne.tarot.net

import androidx.annotation.Keep

@Keep
data class TarotBaseResponse<T>(
    val data: T?,
    val msg: String?,
    val code: Int = 0,
    val status: Int = 0
) {
    fun isSuccess(): Boolean{
        return code == 200 || status == 200
    }
}
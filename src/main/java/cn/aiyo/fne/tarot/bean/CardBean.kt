package cn.aiyo.fne.tarot.bean

import java.io.Serializable

data class CardBean(
    var id: String? = "",
    var showAdvertisement: Boolean = false,
    val lists: List<CardItemInfoBean>? = null
) : Serializable {
    var questionStr: String? = ""
    companion object {
        private const val serialVersionUID: Long = 1L
    }
}

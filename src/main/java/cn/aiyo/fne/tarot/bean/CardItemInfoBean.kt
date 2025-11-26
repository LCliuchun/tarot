package cn.aiyo.fne.tarot.bean

import java.io.Serializable

data class CardItemInfoBean(
    var cardId:String?="",
    var cardCategoryId:String?="",
    var name:String?="",
    var image:String?="",
    var plaques:Int=0,
    var plaquesText:String?="",
    var keywords:String?="",
    var pictureUnscramble:String?="",
    var meaningUnscramble:String?="",
): Serializable {
companion object{
    private const val serialVersionUID = 1L
}




}

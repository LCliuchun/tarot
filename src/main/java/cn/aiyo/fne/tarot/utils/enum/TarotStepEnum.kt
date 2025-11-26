package cn.aiyo.fne.tarot.utils.enum

import cn.aiyo.fne.tarot.R

enum class TarotStepEnum(
    val title:String,
    val leftSrc:Int,
    val rightSrc:Int,
    val width:Int,
    val height:Int,
    val rightWidth:Int,
    val rightHeight:Int
){
    Default("初始", R.drawable.tarot_icon_tarot_cards3, R.drawable.tarot_icon_tarot_cards2,154,69, 0, 0),
    Shuffle("洗牌", R.drawable.tarot_icon_tarot_cards4, R.drawable.tarot_icon_tarot_cards5,169,80, 149,80),
    ShuffleComplete("洗牌完成", R.drawable.tarot_icon_tarot_cards6, R.drawable.tarot_icon_tarot_cards7,169,69, 149,80),
    DrawCard("抽牌", R.drawable.tarot_icon_tarot_cards8, R.drawable.tarot_icon_tarot_cards9,158,69, 124,69),
    DrawCardComplete("抽牌完成", R.drawable.tarot_icon_tarot_cards10, R.drawable.tarot_icon_tarot_cards2,154,69, 0,0),
    cardComplete("翻牌完成", R.drawable.tarot_icon_tarot_cards11, R.drawable.tarot_icon_tarot_cards12,158,69, 131,69),
    analyzeComplete("分析完成", R.drawable.tarot_icon_tarot_cards13, R.drawable.tarot_icon_tarot_cards14,134,69, 134,69);
}
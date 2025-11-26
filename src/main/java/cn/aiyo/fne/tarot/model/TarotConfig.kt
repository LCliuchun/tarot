package cn.aiyo.fne.tarot.model

import androidx.annotation.Keep
import kotlin.random.Random

@Keep
data class TarotConfig(
    var questions: List<String>?,
    var advertQuestions: List<String>?,
    var dropQuestions: List<String>?,
    var menu: TarotConfigMenu?,
    var isOpen: Boolean = false,
    var maxFailNum: Int = 5,
    var topicId: String? = null,
    var topicName: String? = null
){
    fun randomQuestionsList():List<String>{
        val questionsList = questions.orEmpty()
        if (questionsList.isEmpty()){
            return mutableListOf()
        }

        if (questionsList.size<=3){
            return questionsList
        }
        return questionsList.shuffled().take(3)
    }
}

@Keep
data class TarotConfigMenu(
    var icon: String?,
    var title: String?,
    var isClick: Boolean = false,
)

fun TarotConfig?.isAvailable(): Boolean {
    return this != null && isOpen == true
}

// 新增方法：接收 questions 列表作为参数并返回随机问题
fun getRandomQuestionFromList(questionList: List<String>?): String? {
    return when {
        questionList == null -> null
        questionList.isEmpty() -> null
        else -> {
            val randomIndex = Random.nextInt(questionList.size)
            questionList[randomIndex]
        }
    }
}
package cn.aiyo.fne.tarot.net.ex

enum class AiErrorE(val serverFlag: String, val errorMsg: String) {
    AI_10018("ai-10018", "抱歉，这个问题我暂时无法回答，请允许我努力学习，争取下次给您满意的答案。"),
    AI_10019("ai-10019", "");
}
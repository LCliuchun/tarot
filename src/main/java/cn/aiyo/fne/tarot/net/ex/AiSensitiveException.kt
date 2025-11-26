package cn.aiyo.fne.tarot.net.ex

import java.lang.Exception

class AiSensitiveException(message: String, val chatId: String): Exception(message)
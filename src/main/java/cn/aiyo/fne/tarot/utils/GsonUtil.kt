package cn.aiyo.fne.tarot.utils

import com.google.gson.Gson

class GsonUtil private constructor(){
    companion object{
        val instance by lazy(mode = LazyThreadSafetyMode.SYNCHRONIZED) { Gson() }
    }
}
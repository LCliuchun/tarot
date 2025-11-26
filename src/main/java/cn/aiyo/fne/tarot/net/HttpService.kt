package cn.aiyo.fne.tarot.net

import android.util.Base64
import cn.aiyo.fne.tarot.TarotEngineHelper
import cn.aiyo.fne.tarot.bean.CardBean
import cn.aiyo.fne.tarot.model.AddChatResult
import cn.aiyo.fne.tarot.model.TarotConfig
import cn.aiyo.fne.tarot.net.ex.AiErrorE
import cn.aiyo.fne.tarot.net.ex.AiSensitiveException
import cn.aiyo.fne.tarot.net.ex.ServerTipException
import cn.aiyo.fne.tarot.utils.GsonUtil
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.HashMap

object HttpService {
    private val MEDIA_TYPE = "application/json; charset=utf-8".toMediaTypeOrNull()
    val api: ApiService = RetrofitClient.createApiService()
    private val TAG = "HttpService"

    private fun makeEmptyReqBody(): RequestBody {
        return GsonUtil.instance.toJson(mutableMapOf<String, Any>()).toRequestBody(
            MEDIA_TYPE
        )
    }

    private fun <T> checkBaseResponse(response: TarotBaseResponse<T>): T? {
        checkBaseResponseIsSuc(response)
        return response.data
    }

    private fun <T> checkBaseResponseIsSuc(response: TarotBaseResponse<T>): Boolean {
        if (response.isSuccess())
            return true
        throw RuntimeException(response.msg.orEmpty())
    }


    suspend fun loadOnlineArgument(): Any? {
        return checkBaseResponse(api.loadOnLineArgument(makeEmptyReqBody()))
    }

    suspend fun loadTarotConfig(): TarotConfig? {
        return  checkBaseResponse(api.loadTarotCardConfig(makeEmptyReqBody()))
    }
    suspend fun sendQuestion(msg:String): CardBean? {
        val paramMap = mutableMapOf(
            "msg" to msg,
            "appId" to TarotEngineHelper.instance.appId,
        )
        val body = Gson().toJson(paramMap).toRequestBody(MEDIA_TYPE)
        return  checkBaseResponse(api.sendQuestion(body))
    }

    //塔罗解读
    suspend fun loadTarotExplanation(paramMap: Map<String, String>): Flow<AddChatResult> = withContext(Dispatchers.IO) {
        flow{
            val reqBody = GsonUtil.instance.toJson(paramMap).toRequestBody(MEDIA_TYPE)
            val body = api.loadTarotExplanation(reqBody)
            val isStream = body.byteStream()
            //读取流数据
            val reader = BufferedReader(InputStreamReader(isStream, "UTF-8"))
            var lineStr: String?
            val ssb = StringBuffer()
            val lineStrSSb = StringBuffer()
            while (reader.readLine().also { lineStr = it } != null) {
                val tempLineStr = lineStr.orEmpty()
                if (tempLineStr.isNotBlank()) {
                    lineStrSSb.append(tempLineStr)
                    val result = try {
                        GsonUtil.instance.fromJson(tempLineStr, AddChatResult::class.java)
                    } catch (e: Exception) {
                        null
                    }
                    result?.also {
                        val tempAnswer = String(Base64.decode(result.answer, Base64.NO_WRAP))
                        when(tempAnswer) {
                            AiErrorE.AI_10018.serverFlag -> {//敏感词检查异常
                                throw AiSensitiveException(AiErrorE.AI_10018.errorMsg, result.chatId)
                            }
                            AiErrorE.AI_10019.serverFlag -> {//敏感词检查通过
                                val newAnswer = ssb.toString()
                                it.answer = newAnswer
//                                    .replace("\n", "  \n")
                                    .replace("###整体总结", "\r\n### 整体总结\r\n")
                                    .replace("###牌阵位置解读", "\r\n### 牌阵位置解读\r\n")
                                emit(it)
                            }
                            else -> { //敏感词处理后发送
                                val newAnswer = ssb.append(tempAnswer).toString()
                                it.answer = newAnswer
//                                    .replace("\n", "  \n")
                                    .replace("###整体总结", "\r\n### 整体总结\r\n")
                                    .replace("###牌阵位置解读", "\r\n### 牌阵位置解读\r\n")
                                emit(it)
                            }
                        }
                    }
                }
                LogUtil.e("ChatGPT", "str = $tempLineStr")
            }
            reader.close()
            LogUtil.e("ChatGPT", "allStr = ${lineStrSSb.toString()}")
            //尝试将所有str 转成 RespResult
            checkFlowThrowServerTipException(lineStrSSb.toString())
        }
    }


    private fun checkFlowThrowServerTipException(allStreamStr: String) {
        if(allStreamStr.isBlank())
            return
        val result = try { GsonUtil.instance.fromJson<TarotBaseResponse<Any>>(allStreamStr, object : TypeToken<TarotBaseResponse<Any>>(){}.type)
        }catch (e: Exception) {
            null
        }
        result ?: return
        if (result.code == 1001 || result.status == 201) {
            throw ServerTipException(result.msg.orEmpty())
        }
    }
}
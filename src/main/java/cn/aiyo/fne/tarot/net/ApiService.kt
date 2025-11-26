package cn.aiyo.fne.tarot.net

import cn.aiyo.fne.tarot.bean.CardBean
import cn.aiyo.fne.tarot.model.TarotConfig
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Streaming

interface ApiService {

    @POST("/api/Config/ListAll")
    suspend fun loadOnLineArgument(@Body info: RequestBody): TarotBaseResponse<Any>

    @POST("/api/TarotCard/GetTarotCardConfig")
    suspend fun loadTarotCardConfig(@Body info: RequestBody): TarotBaseResponse<TarotConfig>

    @POST("/api/TarotCard/SendQuestion")
    suspend fun sendQuestion(@Body info: RequestBody): TarotBaseResponse<CardBean>

    @Streaming
    @POST("/api/TarotCard/GetMsgStream")
    suspend fun loadTarotExplanation(@Body info: RequestBody): ResponseBody
}
package cn.aiyo.fne.tarot.net

import android.text.TextUtils
import cn.aiyo.fne.tarot.utils.GsonUtil
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.internal.platform.Platform
import okio.Buffer
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.nio.charset.Charset
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RetrofitClient {
    private const val HTTP_CONNECT_TIMEOUT = 30000
    private val TAG:String = RetrofitClient::class.java.simpleName
    private val MEDIA_TYPE_FORM_JSON = "application/x-www-form-urlencoded; charset=UTF-8".toMediaTypeOrNull()
    private const val BASE_URL: String = "https://tarotsdk-api-test.aiyouaiyou.cn"
    private val retrofit by lazy {
        Retrofit.Builder().client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create(GsonUtil.instance))
            .baseUrl(BASE_URL)
            .build()
    }

    fun createApiService(): ApiService = retrofit.create(ApiService::class.java)

    private fun getOkHttpClient(): OkHttpClient{
        //添加多个url
//        val moreBaseUrlInterceptor = Interceptor { chain ->
//            val originalRequest: Request = chain.request()
//            val oldUrl: HttpUrl = originalRequest.url
//            val builder: Request.Builder = originalRequest.newBuilder()
//            val urlNameList: List<String> = originalRequest.headers("urlname")
//            if (urlNameList.isNotEmpty()) {
//                builder.removeHeader("urlname")
//                val baseURL = BASE_URL.toHttpUrlOrNull()
//                //重建新的HttpUrl，需要重新设置的url部分
//                val newHttpUrl = oldUrl.newBuilder()
//                    .scheme(baseURL!!.scheme) //http协议如：http或者https
//                    .host(baseURL.host) //主机地址
//                    .port(baseURL.port) //端口
//                    .build()
//                //获取处理后的新newRequest
//                val newRequest: Request = builder.url(newHttpUrl).build()
//                chain.proceed(newRequest)
//            } else {
//                chain.proceed(originalRequest)
//            }
//        }

        //添加头
        val interceptorParam: Interceptor = object : Interceptor {
            @Throws(IOException::class)
            override fun intercept(chain: Interceptor.Chain): Response {
                val request1 = chain.request()
                val headerBuilder = request1.headers.newBuilder()
                val hm = commonHeaders()
                if(hm.isNotEmpty()){
                    val hmJsonStr = GsonUtil.instance.toJson(hm)
                    val hmEncryData = RSAUtil.encryptNewPublicWithBase64(hmJsonStr)
                    if (hmEncryData != null) {
                        headerBuilder.add("commonParams", hmEncryData)
                    }
                }

                var request = request1.newBuilder()
                    .headers(headerBuilder.build())
                    .build()
                var charset = Charset.forName("UTF-8")
                val url = request.url
                val method = request.method.lowercase(Locale.getDefault()).trim { it <= ' ' } //请求方式例如：get delete put post

                //图片下载 单独用的啊里云接口 过滤掉加密
                if (!url.toString().startsWith(BASE_URL)) {
                    return chain.proceed(request)
                }

                val baseRequest = BaseBodyRequest()
                val requestBody = request.body
                val contentType = requestBody!!.contentType()
                if (contentType != null) {
                    charset = contentType.charset(charset)
                    /*如果是二进制上传  则不进行加密*/if (contentType.type.lowercase() == "multipart") {
                        return chain.proceed(request)
                    }
                }
                /** */
                val buffer = Buffer()
                requestBody.writeTo(buffer)
                val requestData = buffer.readString(charset!!).trim { it <= ' ' }
                LogUtil.e(TAG,"ok加密前的$requestData")
                var encryptData: String? = null
                try {
                    encryptData = if (!TextUtils.isEmpty(requestData.trim { it <= ' ' })) {
                        val jsonObject = JSONObject(requestData)
                        jsonObject.put("uuid", UUID.randomUUID().toString().replace("-", ""))
                        jsonObject.put("timestamp", System.currentTimeMillis() / 1000)
                        LogUtil.d(TAG,"encryptDatajsondata---- ${jsonObject.toString()}")
                        RSAUtil.encryptNewPublicWithBase64(jsonObject.toString().trim { it <= ' ' })
                    } else {
                        RSAUtil.encryptNewPublicWithBase64(Gson().toJson(BaseBodyRequest()))
                    }
                    LogUtil.e(TAG,"ok加密后的$encryptData")

                } catch (e: Exception) {
                    LogUtil.e(TAG,"加密失败---------------"+"${e.toString()}")
                    e.printStackTrace()
                }
                baseRequest.data = encryptData!!.trim { it <= ' ' }
                LogUtil.e(TAG,"请求的数据--" + GsonBuilder().disableHtmlEscaping().create().toJson(baseRequest))
                val newRequestBody = RequestBody.create("application/json; charset=utf-8".toMediaTypeOrNull(), GsonBuilder().disableHtmlEscaping().create().toJson(baseRequest))
                val newRequestBuilder = request.newBuilder()
                when (method) {
                    "post" -> newRequestBuilder.post(newRequestBody)
                    "put" -> newRequestBuilder.put(newRequestBody)
                    else -> {
                    }
                }
                request = newRequestBuilder.build()
                return chain.proceed(request)
            }
        }

        return OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .also {
                createSSLSocketFactory()?.let { factory ->
                    it.sslSocketFactory(factory, Platform.get().platformTrustManager())
                }
            }
            .hostnameVerifier { hostname, session ->  true }
            .addInterceptor(interceptorParam)
//            .addInterceptor(moreBaseUrlInterceptor) // .addInterceptor(interceptorResponseParam)
            .retryOnConnectionFailure(true)
            .connectTimeout(HTTP_CONNECT_TIMEOUT.toLong(), TimeUnit.MILLISECONDS)
            .readTimeout(HTTP_CONNECT_TIMEOUT.toLong(), TimeUnit.MILLISECONDS) //读取超时
            .writeTimeout(HTTP_CONNECT_TIMEOUT.toLong(), TimeUnit.MILLISECONDS) //写超时
//            .cache(cache)
            //.proxy(Proxy.NO_PROXY)  //设置代理 不能进行抓包
            .build()
    }

    private fun commonHeaders(): MutableMap<String, String?> {
        val mp = mutableMapOf<String, String?>()

        return mp
    }

    private fun createSSLSocketFactory(): SSLSocketFactory? {
        var ssf: SSLSocketFactory? = null
        try {
            val sc = SSLContext.getInstance("TLS")
            sc.init(null, arrayOf<TrustManager>(TrustAllManager()), SecureRandom())
            ssf = sc.socketFactory
        } catch (e: Exception) {
        }
        return ssf
    }

    private class TrustAllManager : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        }

        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> {
            return arrayOf()
        }
    }
}
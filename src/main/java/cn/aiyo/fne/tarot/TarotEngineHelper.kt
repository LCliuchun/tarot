package cn.aiyo.fne.tarot

import android.content.Context
import android.content.Intent
import cn.aiyo.fne.tarot.model.TarotEngineInitParam
import cn.aiyo.fne.tarot.ui.TarotGameActivity
import cn.aiyo.fne.tarot.utils.ToastUtils
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class TarotEngineHelper private constructor(){
    companion object{
        // 提供全局单例实例
        val instance: TarotEngineHelper by lazy(mode = LazyThreadSafetyMode.SYNCHRONIZED){
            TarotEngineHelper()
        }
    }

    private var mTarotEngineInvokeImpl: TarotEngineInvokeImpl? = null
    fun registerTarotEngineInvokeImpl(tarotEngineInvokeImpl: TarotEngineInvokeImpl) = apply {
        this.mTarotEngineInvokeImpl = tarotEngineInvokeImpl
    }

    var appId:String = ""
    private val initState = AtomicBoolean(false)
    fun init(appId: String) = apply{
        initState.set(true)
        this.appId = appId
    }

    private var lookExplanationCoroutine: Continuation<Boolean>? = null
    suspend fun noticeTarotLookExplanationOpera(): Boolean = suspendCoroutine{
        lookExplanationCoroutine = it
        //通知接入端开始查看解读
        this.mTarotEngineInvokeImpl?.onTarotLookExplanationHook()
    }


    //暴露给原生端调用，通知是否可以查看解读
    fun submitTarotLookExplanationOpera(canLookExplanationState: Boolean){
        lookExplanationCoroutine?.resume(canLookExplanationState)
        lookExplanationCoroutine = null
    }

    //进入塔罗牌游戏
    fun startTarotGame(context: Context) {
        if(!initState.get()) {
            ToastUtils.showShort(context,"请先初始化引擎")
            return
        }
        context.startActivity(Intent(context, TarotGameActivity::class.java))
    }
}
package cn.aiyo.fne.tarot.ui

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.OnClickListener
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import cn.aiyo.fne.tarot.R
import cn.aiyo.fne.tarot.TarotEngineHelper
import cn.aiyo.fne.tarot.bean.CardBean
import cn.aiyo.fne.tarot.bean.CardItemInfoBean
import cn.aiyo.fne.tarot.databinding.ActivityTarotGameBinding
import cn.aiyo.fne.tarot.net.HttpService
import cn.aiyo.fne.tarot.net.LogUtil
import cn.aiyo.fne.tarot.net.RetrofitClient
import cn.aiyo.fne.tarot.utils.GsonUtil
import cn.aiyo.fne.tarot.utils.ImageLoaderUtil
import cn.aiyo.fne.tarot.utils.KeyboardUtils
import cn.aiyo.fne.tarot.utils.KeyboardUtils.OnSoftInputChangedListener
import cn.aiyo.fne.tarot.utils.Logger
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.ToastUtils
import cn.aiyo.fne.tarot.utils.enum.TarotStepEnum
import cn.aiyo.fne.tarot.widget.TarotShuffleLayout.OnTarotCallback
import com.google.gson.GsonBuilder
import kotlinx.coroutines.launch


class TarotGameActivity : TarotBaseBindingActivity<ActivityTarotGameBinding>(), OnClickListener {
    override fun targetBinding(): ActivityTarotGameBinding {
        return ActivityTarotGameBinding.inflate(layoutInflater)
    }

    private val haloAnimator by lazy {
        ObjectAnimator.ofFloat(mBinding.ivHalo, "rotation", 0f, 360f)
    }

    private val planetAnimator by lazy {
        ObjectAnimator.ofPropertyValuesHolder(
            mBinding.ivPlanet,
            PropertyValuesHolder.ofFloat("scaleX", 0f, 1f),
            PropertyValuesHolder.ofFloat("scaleY", 0f, 1f)
        )
    }

    //默认步骤
    var tarotStepEnum: TarotStepEnum = TarotStepEnum.Default

    //继续占卜
    private lateinit var continueOuijaLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        continueOuijaLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result ->
            if(result.resultCode == RESULT_OK) {
                mBinding.tarotDrawCardV.reset()
                mBinding.tarotShuffleLayout.setInputProblemStr("")
                mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.Default,"在测一次")
            }
        }

        val constraintSet = ConstraintSet()
        constraintSet.clone(mBinding.constraintLayout)
        constraintSet.setMargin(R.id.ivFin, ConstraintSet.TOP, getStatusBarHeight())
        constraintSet.applyTo(mBinding.constraintLayout)
        initAlphaAnim()
        initListener()
        executeFlipAnimationItemClick()
        //请求配置
        loadTarotConfig()
    }

    private fun initListener() {
        mBinding.ivFin.setOnClickListener(this)
        mBinding.tarotShuffleLayout.setTarotCallbackLinear(object : OnTarotCallback {
            override fun onSend(str: String, tarotStepEnum: TarotStepEnum) {
                this@TarotGameActivity.tarotStepEnum = tarotStepEnum
                KeyboardUtils.hideSoftInput(this@TarotGameActivity)
                sendQuestion(str)
            }

            override fun onSelectedItem() {
                KeyboardUtils.hideSoftInput(this@TarotGameActivity)
            }
            override fun onTarotStepEnum(tarotStepEnum: TarotStepEnum) {
                super.onTarotStepEnum(tarotStepEnum)
                this@TarotGameActivity.tarotStepEnum = tarotStepEnum
                //更新塔罗牌View
                updateTarotDecorationView()
            }
        })

        //在测一次
        mBinding.tarotDrawCardV.repeatTestCallback = {
            mBinding.tarotDrawCardV.reset()
            mBinding.tarotShuffleLayout.setInputProblemStr("")
            mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.Default,"在测一次")
        }

        //查看解读
        mBinding.tarotDrawCardV.lookTarotExplanationCallback = {
            mainScope.launch {
                val canLookState = TarotEngineHelper.instance.noticeTarotLookExplanationOpera()
                if(canLookState) {
                    if(cardBean != null && cardBean?.id.orEmpty().isNotEmpty()) {
                        val mIntent = TarotInterpretResultActivity.createIntent(this@TarotGameActivity,
                            cardBean!!
                        )
                        continueOuijaLauncher.launch(mIntent)
                    }else {
                        ToastUtils.showShort(this@TarotGameActivity, "暂不能查看解读")
                    }
                }else {
                    ToastUtils.showShort(this@TarotGameActivity, "暂不能查看解读")
                }
            }
        }
//        KeyboardUtils.registerSoftInputChangedListener(this,object : OnSoftInputChangedListener{
//            override fun onSoftInputChanged(height: Int) {
//                Logger.e("liuchun " ,"height ${height}")
//                mBinding.clTarot.translationY = -height.toFloat()
//            }
//
//        })
    }

    override fun onDestroy() {
        super.onDestroy()
       // KeyboardUtils.unregisterSoftInputChangedListener(this.window)
    }


    private fun initAlphaAnim() {
        haloAnimator.setDuration(5000)
        haloAnimator.repeatCount = ValueAnimator.INFINITE
        haloAnimator.interpolator = LinearInterpolator()

        planetAnimator.setDuration(1800)
        planetAnimator.repeatCount = ValueAnimator.INFINITE
        planetAnimator.repeatMode = ValueAnimator.REVERSE
        planetAnimator.interpolator = LinearInterpolator()
    }

    override fun onResume() {
        super.onResume()
        if (!haloAnimator.isRunning) {
            haloAnimator.start()
            planetAnimator.start()
        }
    }

    override fun onClick(v: View?) {
        if (v == null) return
        val id = v.id
        when (id) {
            R.id.ivFin -> {
                KeyboardUtils.hideSoftInput(this@TarotGameActivity)
                finish()
            }
        }
    }

    fun updateTarotDecorationView() {
        //更新洗牌UI
        mBinding.tarotShuffleLayout.updateTarotView()
        //开启动画
        mBinding.tarotShuffleLayout.startTarotAnimation()
        //更新行星
         mBinding.wtchLayout.setTarotStepEnum(this.tarotStepEnum)
        when {
            this.tarotStepEnum == TarotStepEnum.Default ||
                    this.tarotStepEnum == TarotStepEnum.Shuffle ||
                    this.tarotStepEnum == TarotStepEnum.ShuffleComplete -> {
                mBinding.tarotDrawCardV.visibility = View.GONE
                mBinding.tarotShuffleLayout.visibility = View.VISIBLE
            }

            else -> {
                mBinding.tarotShuffleLayout.visibility = View.GONE
                mBinding.tarotDrawCardV.visibility = View.VISIBLE
            }
        }

        if (this.tarotStepEnum == TarotStepEnum.Default || this.tarotStepEnum == TarotStepEnum.ShuffleComplete) {
            mBinding.ivRightcandleFins.visibility = View.GONE
            mBinding.ivLeftBasin.visibility = View.VISIBLE
            mBinding.ivRightYycandleBasin.visibility = View.VISIBLE
            mBinding.ivRightYycandleFins.visibility = View.VISIBLE
        } else {
            mBinding.ivLeftBasin.visibility = View.GONE
            mBinding.ivRightYycandleBasin.visibility = View.GONE
            mBinding.ivRightYycandleFins.visibility = View.GONE
            mBinding.ivRightcandleFins.visibility = View.VISIBLE
        }


    }

    //动画是否进行中
    private var annotationIng = false

    //翻转动画结束标识
    private var backWithEndAction = false

    // 是否可点击
    private var cardCanOnclick = true
    private var targetTranslationX = 0f
    private var targetTranslationY = 0f
    private var targetTranslationStartX = 0f
    private var targetTranslationStartY = 0f
    private var flopCardCount = 0
    private var cardInfo= CardItemInfoBean()
    private var onAnimationFinishCallback: (() -> Unit)? = null
    /**
     * 翻牌的回调执行
     */
    private fun executeFlipAnimationItemClick() {
        mBinding.tarotDrawCardV.onCardItemClickListener = { position, card, backImg, frontImg,cardItem ->
            if (!backWithEndAction&&cardCanOnclick) {
                cardCanOnclick=false
                cardInfo=cardItem
                // 获取 card 在屏幕上的绝对位置
                val location = IntArray(2)
                card.getLocationOnScreen(location)
                val x = location[0]  // X坐标
                val y = location[1]  // Y坐标
//            获取card 的屏幕位置 设置给mBinding.card
                mBinding.cardFlop.x = (x).toFloat()
                mBinding.cardFlop.y = (y).toFloat()
                Log.d(
                    "targetTranslationX",
                    " position:${position} x:$x y:$y ${GsonUtil.instance.toJson(cardItem)}"
                )
                targetTranslationX = 0f
                targetTranslationY = -SizeUtils.dp2px(50f).toFloat()
                // 初始位置
                targetTranslationStartX = (mBinding.cardFlop.x - mBinding.cardFlop.left)
                targetTranslationStartY = (mBinding.cardFlop.y - mBinding.cardFlop.top)
                scaleFlipAnimation(
                    mBinding.cardFlop,
                    mBinding.cardFlopBack,
                    mBinding.cardFlopFront,
                    cardItem
                )
                onAnimationFinishCallback = {
                    resetAnimation(position, cardItem)
                }
            }
        }
        mBinding.cardFlop.setOnClickListener {
            if (backWithEndAction) {
//                Log.d("onAnimationFinishCallback", "setOnClickListener:imgUrl: ${cardInfo.image?:""}")
                executeFlipAnimation(
                    mBinding.cardFlop, mBinding.cardFlopBack, mBinding.cardFlopFront,
                    cardInfo
                )
            }
        }
    }

    /**
     * 执行翻牌动画
     */
    private fun executeFlipAnimation(
        card: View,
        back: ImageView,
        front: ImageView,
        cardInfo: CardItemInfoBean
    ) {
        if (annotationIng ) return
        card.cameraDistance = 8000 * resources.displayMetrics.density
        annotationIng = true
        // 设置到最上层
        card.bringToFront()
        var isShowFront = false
        card.apply {
            scaleX = if (backWithEndAction) 2.68f else 1.0f
            scaleY = if (backWithEndAction) 2.68f else 1.0f
            translationX = if (backWithEndAction) targetTranslationX else targetTranslationStartX
            translationY = if (backWithEndAction) targetTranslationY else targetTranslationStartY
        }.animate()
            .scaleX(if (backWithEndAction) 1.0f else 2.68f)
            .scaleY(if (backWithEndAction) 1.0f else 2.68f)
            .translationX(if (backWithEndAction) targetTranslationStartX else targetTranslationX)
            .translationY(if (backWithEndAction) targetTranslationStartY else targetTranslationY)
            .setDuration(800)
            .withStartAction {
                mBinding.maskedView.isVisible = true
                mBinding.cardFlop.isVisible = true
                mBinding.tvCardName.isInvisible = true
            }
            .withEndAction {
                if (!backWithEndAction) {
                    card
                        .animate()
                        .rotationY(180f)
                        .setDuration(800)
                        .setUpdateListener {
                            if (it.animatedFraction >= 0.5 && !isShowFront) {
                                front.isVisible = false
                                back.isVisible = true
                                isShowFront = true
                            }
                        }
                        .withEndAction {
                            mBinding.tvCardName.text=cardInfo.name?:""
                            mBinding.tvCardName.isInvisible = false
                            backWithEndAction = true
                            annotationIng = false
                        }
                        .start()
                } else {
                    mBinding.maskedView.isVisible = false
                    // 调用自定义回调
                    onAnimationFinishCallback?.invoke()

                }
            }
            .start()

    }

    private fun scaleFlipAnimation(
        card: View,
        back: ImageView,
        front: ImageView,
        cardInfo: CardItemInfoBean
    ) {
        ImageLoaderUtil.loadCornerPathImage(
            cardInfo.image?:"",
            back,
            SizeUtils.dp2px(8f)
        )
        executeFlipAnimation(
            card,
            back,
            front,
            cardInfo
        )
    }


    /**
     * 重置翻牌动画状态
     */
    private fun resetAnimation(position: Int, cardInfo: CardItemInfoBean) {
        cardCanOnclick = true
        annotationIng = false
        mBinding.cardFlop.rotationY = 0f
        mBinding.cardFlop.isVisible = false
        backWithEndAction = false
        mBinding.cardFlopFront.isVisible = true
        mBinding.cardFlopBack.isVisible = false
        mBinding.tarotDrawCardV.setupCardBeanWhenFlippingDone("单次翻牌完成", position, cardInfo)
        mBinding.tarotDrawCardV.refreshAdapter()
        flopCardCount++
        if (flopCardCount == 3) {
            flopCardCount=0
            mBinding.tarotShuffleLayout.setTarotStepEnumFun(
                TarotStepEnum.cardComplete,
                "翻牌完成"
            )
            mBinding.tarotDrawCardV.showLookReadingLayout()
        }
    }

    private var startTime = System.currentTimeMillis()

    private var cardBean:CardBean?=null
    //发送问题
    fun sendQuestion(str:String){
        startTime = System.currentTimeMillis()
        launchStart({
            HttpService.sendQuestion(str)?.also {
                it.questionStr = str
            }
        }, {cardBean ->
            this.cardBean = cardBean
        }, error = {
            it.printStackTrace()
          ToastUtils.showShort(this,"能量球异常~")
        }, pre = {
            //设置状态
            mBinding.tarotShuffleLayout.setTarotStepEnumFun(tarotStepEnum, "发送")
        }, complete = {
            val endTime = System.currentTimeMillis()
            val deffTime = endTime-startTime;
            if (null==cardBean){
                if (deffTime>=3000){
                    //设置状态
                    mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.Default, "发送问题异常~")
                }else{
                  mBinding.tarotShuffleLayout.postDelayed({
                      //设置状态
                      mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.Default, "发送问题异常~")
                  },3000-deffTime)
                }
            }else{
                mBinding.tarotDrawCardV.setServerCardBean(cardBean!!)
                //设置状态
                if (deffTime>=3000){
                    //设置状态
                    mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.ShuffleComplete, "洗牌完成~")
                }else{
                    mBinding.tarotShuffleLayout.postDelayed({
                        mBinding.tarotShuffleLayout.setTarotStepEnumFun(TarotStepEnum.ShuffleComplete, "洗牌完成~")
                    },3000-deffTime)
                }
            }
        })
    }

    //获取配置
    private fun loadTarotConfig(){
        launchStart({
            HttpService.loadTarotConfig()
        }, {config ->
            val list = config?.randomQuestionsList()
            mBinding.tarotShuffleLayout.setTarotList(list.orEmpty())
        },{
            it.printStackTrace()
            LogUtil.e(RetrofitClient::class.java.simpleName,"获取配置异常--${it.message}:" + GsonBuilder().disableHtmlEscaping().create().toJson(it))
        })
    }
}
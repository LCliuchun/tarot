package cn.aiyo.fne.tarot.widget

import android.animation.ObjectAnimator
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import cn.aiyo.fne.tarot.R
import cn.aiyo.fne.tarot.adapter.TarotProblemAdapter
import cn.aiyo.fne.tarot.bean.TarotCardsBean
import cn.aiyo.fne.tarot.databinding.LayoutTarotShuffleBinding
import cn.aiyo.fne.tarot.utils.Logger
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.ToastUtils
import cn.aiyo.fne.tarot.utils.enum.TarotStepEnum
import java.util.Random

class TarotShuffleLayout @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attr, defStyle) {

    companion object {
        //总共的牌
        private val totalNum = 55;
        //动画时间
        private val durationValue:Long = 800
        //叠牌的数量
        private val stackingCardsQuantity= 16
    }

    val tarotCardsList = mutableListOf<TarotCardsBean>()


    lateinit var alphaAnim:ObjectAnimator
    private var binding: LayoutTarotShuffleBinding =
        LayoutTarotShuffleBinding.inflate(LayoutInflater.from(context),this,true)

    private lateinit var tarotProblemAdapter:TarotProblemAdapter

    var tarotCallback:OnTarotCallback?=null
    interface OnTarotCallback {
        //发送
        fun onSend(str:String,tarotStepEnum: TarotStepEnum)
        //选中item
        fun onSelectedItem()
        //枚举状态
        fun onTarotStepEnum(tarotStepEnum: TarotStepEnum){}
    }

    fun setTarotCallbackLinear(tarotCallback:OnTarotCallback){
        this.tarotCallback = tarotCallback
    }

    //默认步骤
    var tarotStepEnum:TarotStepEnum = TarotStepEnum.Default
    val tarotList = mutableListOf<String>()

    //Y轴移动范围
    private var yMinNumber = -SizeUtils.dp2px(60f)
    private var yMaxNumber = SizeUtils.dp2px(60f)

    //X轴移动范围
    private var xMinNumber = -SizeUtils.dp2px(80f)
    private var xMaxNumber = SizeUtils.dp2px(80f)
    init {
        initView()
        initListener()
        initAnimator()
    }


    fun initView(){
        //卡片大小
        val cardWidth = SizeUtils.dp2px(44f)
        val cardHeight = SizeUtils.dp2px(78f)
        val deffValue = totalNum-stackingCardsQuantity
        for (i in 0 until totalNum) {
            val imageView = ImageView(context)
            imageView.id = i
            imageView.setImageResource(R.drawable.tarot_icon_shuffle)
            val layoutParams = LayoutParams(cardWidth, cardHeight)
            layoutParams.gravity = Gravity.CENTER
            if (i>=deffValue){
                val iValue = i-deffValue;
                val valuePx= iValue*SizeUtils.dp2px(1.5f)
                layoutParams.bottomMargin = valuePx
            }
            imageView.layoutParams = layoutParams
            binding.flTarotShuffle.addView(imageView)
        }
        tarotProblemAdapter = TarotProblemAdapter(tarotList,onItemClick={
            tarotCallback?.onSelectedItem()
            setInputProblemStr(it)
        })
        binding.recyclerView.adapter = tarotProblemAdapter
    }


    fun setTarotList(list: List<String>){
        tarotList.clear()
        tarotList.addAll(list)
        tarotProblemAdapter.notifyDataSetChanged()
    }

    fun initListener(){
        //重新提问
        binding.tvAgainQuestion.setOnClickListener {
            setInputProblemStr("")
            setTarotStepEnumFun(TarotStepEnum.Default,"重新提问")
        }
        //开始抽牌
        binding.tvStartDrawCard.setOnClickListener {
            setTarotStepEnumFun(TarotStepEnum.DrawCard,"抽牌")
        }
        //发送问题
        binding.ivSend.setOnClickListener {
            val str = binding.etInputProblem.text.toString()
            if (str.isEmpty()){
                ToastUtils.showShort(context,"问题不能为空~")
                return@setOnClickListener
            }
            tarotCallback?.onSend(str,TarotStepEnum.Shuffle)
        }
        //监听输入
        binding.etInputProblem.addTextChangedListener(object :TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val finalInput = s?.toString().orEmpty()
                if (finalInput.isNotEmpty()){
                    binding.ivSend.setImageResource(R.drawable.tarot_icon_problem_send_y)
                }else{
                    binding.ivSend.setImageResource(R.drawable.tarot_icon_problem_send)
                }
            }

        })

    }

    fun initAnimator() {
        alphaAnim =ObjectAnimator.ofFloat(binding.tvAlpha, "alpha",  1.0f)
        alphaAnim.addUpdateListener { animatorValue->
            val fraction = animatorValue.animatedFraction
            if (fraction==1f){
                if (this.tarotStepEnum == TarotStepEnum.ShuffleComplete){
                    setTarotStepEnumFun(TarotStepEnum.ShuffleComplete,"洗牌完成")
                }else{
                    binding.flTarotShuffle.postDelayed({
                        startTarotAnimation()
                    },300)
                }
            }
            updateViewtranslation(fraction)
        }
    }

    fun updateViewtranslation(fraction:Float){
        for (i in 0 until totalNum) {
            val tarotCardsBean = tarotCardsList[i]
            val diffXValue = tarotCardsBean.xValue - tarotCardsBean.lastTimeXValue
            val targetX = diffXValue * fraction +  tarotCardsBean.lastTimeXValue

            val diffYValue = tarotCardsBean.yValue - tarotCardsBean.lastTimeYValue
            val targetY = diffYValue * fraction +  tarotCardsBean.lastTimeYValue

            val diffRValue = tarotCardsBean.rotationValue - tarotCardsBean.lastTimeRotationValue
            val targetR = diffRValue * fraction +  tarotCardsBean.lastTimeRotationValue

            val imageView = findViewById<ImageView>(i)
            imageView.translationX = targetX
            imageView.translationY = targetY
            imageView.rotation =targetR
        }
    }

    val random: Random = Random()
    fun getRandomInt(min: Int, max: Int): Int {
        var vMin = min
        var vMax = max
        if (min > max) {
            // 非法输入，交换 min 和 max（避免异常）
            val temp = min
            vMin = max
            vMax = temp
        }
        // 公式：random.nextInt(n) 生成 [0, n-1]，所以 +min 偏移到 [min, max]
        return random.nextInt(vMax - vMin + 1) + vMin
    }

    /**
     * 设置塔罗牌状态
     */
    fun setTarotStepEnumFun(tarotEnum:TarotStepEnum,from:String) {
        Logger.e("liuchun","from ${from}")
        this.tarotStepEnum = tarotEnum
        tarotCallback?.onTarotStepEnum(tarotEnum)
    }
    /**
     * 开始洗牌
     */
    fun startTarotAnimation() {
        if (tarotStepEnum == TarotStepEnum.Shuffle || tarotStepEnum == TarotStepEnum.ShuffleComplete || tarotStepEnum == TarotStepEnum.Default){
            tarotCardsList.clear()
            for (i in 0 until  totalNum) {
                val tarotCardsBean = TarotCardsBean()
                if (this.tarotStepEnum == TarotStepEnum.Shuffle){
                    tarotCardsBean.xValue = getRandomInt(xMinNumber,xMaxNumber).toFloat()
                    tarotCardsBean.yValue = getRandomInt(yMinNumber,yMaxNumber).toFloat()
                    tarotCardsBean.rotationValue = random.nextFloat()* 360f
                }
                val imageView = findViewById<ImageView>(i)
                if (null!=imageView) {
                    tarotCardsBean.lastTimeXValue = imageView.translationX
                    tarotCardsBean.lastTimeYValue = imageView.translationY;
                    tarotCardsBean.lastTimeRotationValue = imageView.rotation
                }
                tarotCardsList.add(tarotCardsBean)
            }
            alphaAnim.setDuration(durationValue)
            alphaAnim.start()
        }
    }

    //输入的内容
    fun setInputProblemStr(str:String){
        binding.etInputProblem.setText(str)
    }
    fun updateTarotView(){
        when{
            tarotStepEnum == TarotStepEnum.Default->{
                binding.clAgainQuestion.visibility = View.GONE
                binding.clStartQuestion.visibility = View.VISIBLE
                binding.flBottomView.visibility = View.VISIBLE
                binding.ivButtonShadow.visibility = View.VISIBLE
            }
            tarotStepEnum == TarotStepEnum.Shuffle->{
                binding.clAgainQuestion.visibility = View.GONE
                binding.clStartQuestion.visibility = View.GONE
                binding.flBottomView.visibility = View.INVISIBLE
                binding.ivButtonShadow.visibility = View.GONE
            }
            tarotStepEnum == TarotStepEnum.ShuffleComplete->{
                binding.clStartQuestion.visibility = View.GONE
                binding.clAgainQuestion.visibility = View.VISIBLE
                binding.flBottomView.visibility = View.VISIBLE
                binding.ivButtonShadow.visibility = View.VISIBLE
            }
            else->{

            }
        }
    }
}
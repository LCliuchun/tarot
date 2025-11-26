package cn.aiyo.fne.tarot.widget

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.animation.doOnEnd
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import cn.aiyo.fne.tarot.R
import cn.aiyo.fne.tarot.bean.CardBean
import cn.aiyo.fne.tarot.bean.CardItemInfoBean
import cn.aiyo.fne.tarot.databinding.LayoutTarotDrawCardBinding
import cn.aiyo.fne.tarot.databinding.LayoutTarotDrawCardItemBinding
import cn.aiyo.fne.tarot.net.LogUtil
import cn.aiyo.fne.tarot.utils.ImageLoaderUtil
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.ToastUtils
import kotlin.collections.mutableMapOf
import kotlin.collections.set
import kotlin.math.roundToInt

@SuppressLint("NotifyDataSetChanged")
class TarotDrawCardView @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attr, defStyle) {
    companion object{
        private const val TAG = "TarotDrawCardView"
    }

    private val mBinding by lazy {
        LayoutTarotDrawCardBinding.inflate(LayoutInflater.from(context), this, true)
    }
    private var extraCount = 0                                                                      //选取数量
    private val mAdapter = DrawCardAdapter()
    var repeatTestCallback: (() -> Unit)? = null                                                    //再测一次
    var lookTarotExplanationCallback: (() -> Unit)? = null                                          //查看解读
    private val extractCardFlipMapping = mutableMapOf<Int, CardItemInfoBean?>()                     //抽取的卡牌映射关系
    var onCardItemClickListener: ((
        position: Int, view:FrameLayout, back:ImageView,
        front:ImageView, cardItem: CardItemInfoBean) -> Unit)? = null                               //卡牌点击事件

    private var serverCardBean: CardBean? = null
    fun setServerCardBean(cardBean: CardBean) {
        serverCardBean = cardBean
        mBinding.circleCardLayout.cardCanExtractState.set(true)
    }

    fun setupCardBeanWhenFlippingDone(from: String, position: Int, cardBean: CardItemInfoBean) {
        LogUtil.e(TAG, "setupCardBeanWhenFlippingDone from: $from")
        extractCardFlipMapping[position] = cardBean
    }
    init {
        mBinding.cardRv.adapter = mAdapter
        mBinding.circleCardLayout.onCardExtractCall = { extractMapping, loc, rotation ->
            mBinding.circleCardLayout.cardCanExtractState.set(false)
            executeExtractAnimation(loc, rotation){
                mBinding.circleCardLayout.cardCanExtractState.set(true)
                extraCount++
                //设置状态为未翻转, 对象为null表示未翻转
                extractCardFlipMapping[extraCount - 1] = null
                mAdapter.notifyDataSetChanged()
            }
        }

        //重新测试
        mBinding.repeatTestTv.setOnClickListener {
            repeatTestCallback?.invoke()
        }

        //查看解读
        mBinding.lookReading.setOnClickListener {
            lookTarotExplanationCallback?.invoke()
        }
    }

    fun reset() {
        extraCount = 0
        extractCardFlipMapping.clear()
        serverCardBean = null
        mBinding.circleCardLayout.cardCanExtractState.set(false)
        mAdapter.notifyDataSetChanged()
        showCircleCardLayout()
        mBinding.circleCardLayout.reset()
    }

    fun showLookReadingLayout() {
        ConstraintSet().also {
            it.clone(mBinding.root)
            it.setVisibility(mBinding.lookReadingRootLayout.id, View.VISIBLE)
            it.setVisibility(mBinding.circleCardLayout.id, View.GONE)
            it.setVisibility(mBinding.tipTv.id, View.GONE)
            it.clear(mBinding.cardRv.id, ConstraintSet.BOTTOM)
            it.connect(mBinding.cardRv.id, ConstraintSet.BOTTOM, mBinding.lookReadingRootLayout.id, ConstraintSet.TOP)
            it.applyTo(mBinding.root)
        }
    }

    private fun showCircleCardLayout() {
        ConstraintSet().also {
            it.clone(mBinding.root)
            it.setVisibility(mBinding.lookReadingRootLayout.id, View.GONE)
            it.setVisibility(mBinding.circleCardLayout.id, View.VISIBLE)
            it.setVisibility(mBinding.tipTv.id, View.VISIBLE)
            it.clear(mBinding.cardRv.id, ConstraintSet.BOTTOM)
            it.connect(mBinding.cardRv.id, ConstraintSet.BOTTOM, mBinding.tipTv.id, ConstraintSet.TOP)
            it.applyTo(mBinding.root)
        }
    }

    private fun executeExtractAnimation(copyViewLoc: IntArray, initR: Float, onAnimEnd: () -> Unit) {
        //动态添加一个执行动画的view
        val tempAnimV = ImageView(context)
        val tempAnimW = SizeUtils.dp2px(50f)
        val tempAnimH = SizeUtils.dp2px(88f)

        val tartW = SizeUtils.dp2px(85f)
        val tartH = SizeUtils.dp2px(150f)
        val llp = LayoutParams(tempAnimW, tempAnimH)
        tempAnimV.x = copyViewLoc[0].toFloat()
        tempAnimV.y = copyViewLoc[1].toFloat()
        tempAnimV.rotation = initR
        tempAnimV.pivotX = tempAnimW / 2f
        tempAnimV.pivotY = tempAnimH / 2f
        tempAnimV.setImageResource(R.drawable.tarot_card_flag)
        addView(tempAnimV, llp)

        post {
            mBinding.cardRv.layoutManager?.findViewByPosition(extraCount)?.findViewById<View>(R.id.cardItemLayout)?.also { targetV ->
                val targetLoc = IntArray(2)
                targetV.getLocationOnScreen(targetLoc)
                val rotationValue = initR - 360f
                val xValue = targetLoc[0] - copyViewLoc[0]

                ValueAnimator.ofFloat(copyViewLoc[1].toFloat() - top, targetLoc[1].toFloat() - top).apply {
                    duration = 500
                    addUpdateListener {
                        tempAnimV.translationY = it.animatedValue as Float
                        val tempFractionVal = it.animatedFraction
                        val tempXValue = copyViewLoc[0] + xValue * tempFractionVal
                        tempAnimV.translationX = tempXValue
                        val tempRotation = rotationValue - (rotationValue * tempFractionVal)
                        tempAnimV.rotation = tempRotation
                        tempAnimV.layoutParams = tempAnimV.layoutParams.also { llp ->
                            llp.width = (tempAnimW + (tartW - tempAnimW) * tempFractionVal).roundToInt()
                            llp.height = (tempAnimH + (tartH - tempAnimH) * tempFractionVal).roundToInt()
                        }
                    }
                    doOnEnd {
                        removeView(tempAnimV)
                        onAnimEnd.invoke()
                    }
                }.start()
            }
        }
    }

    fun refreshAdapter() {
        mAdapter.notifyDataSetChanged()
    }

    private inner class DrawCardAdapter :
        RecyclerView.Adapter<DrawCardAdapter.DrawCardViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DrawCardViewHolder {
            return DrawCardViewHolder(
                LayoutTarotDrawCardItemBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
            )
        }

        override fun onBindViewHolder(holder: DrawCardViewHolder, position: Int) {
            val llp = holder.mBinding.cardItemIv.layoutParams as FrameLayout.LayoutParams
//            val screenW = ScreenUtils.getScreenWidth(context)
//            val dp30 = SizeUtils.dp2px(30f)
//            val dp12 = SizeUtils.dp2px(12f)
//            val itemWidth = (screenW - dp30 * 2 - dp12) / 3f
            if (position == extraCount) {
                holder.mBinding.cardItemIv.setImageResource(R.drawable.tarot_icon_extract_card_none_s)
                llp.width = SizeUtils.dp2px(120f)
                llp.height = SizeUtils.dp2px(190f)
                holder.mBinding.cardNameTv.text = "未翻牌"
            } else {
                llp.width = SizeUtils.dp2px(85f)
                llp.height = SizeUtils.dp2px(150f)
                if (position < extraCount) {//已抽取卡牌
                    //查看卡牌的翻转状态
                    val cardBean = extractCardFlipMapping[position]
                    if (cardBean != null) {
                        //翻转后的资源
                        holder.mBinding.cardNameTv.text = cardBean.name
                        ImageLoaderUtil.loadCornerPathImage(
                            cardBean.image.orEmpty(),
                            holder.mBinding.cardItemIv,
                            SizeUtils.dp2px(8f)
                        )
                    } else {
                        holder.mBinding.cardNameTv.text = "请翻牌"
                        holder.mBinding.cardItemIv.setImageResource(R.drawable.tarot_card_flag)
                    }
                    Log.d("TarotDrawCardView", "extraCount: $extraCount")
                    // 为 cardItemLayout 添加点击回调
                    holder.mBinding.cardItemLayout.setOnClickListener {
                        //cardBean 为null 说明是未翻牌的卡牌
                        if (extraCount >= 3 && cardBean == null){
                            val realNoNullCardBean = serverCardBean?.lists?.getOrNull(position)
                            if(realNoNullCardBean != null) {
                                holder.mBinding.cardItemIv.setImageResource(R.drawable.tarot_icon_extract_card_none_n)
                                onCardItemClickListener?.invoke(position,holder.mBinding.cardItemLayout,holder.mBinding.back,holder.mBinding.cardItemIv, realNoNullCardBean)
                            }else {
                                ToastUtils.showShort(context,"数据异常～")
                            }
                        }
                    }
                } else {
                    holder.mBinding.cardItemIv.setImageResource(R.drawable.tarot_icon_extract_card_none_n)
                }
            }
            holder.mBinding.cardItemIv.layoutParams = llp
        }

        override fun getItemCount(): Int {
            return 3
        }

        inner class DrawCardViewHolder(
            val mBinding: LayoutTarotDrawCardItemBinding
        ) : RecyclerView.ViewHolder(mBinding.root)
    }
}
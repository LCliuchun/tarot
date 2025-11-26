package cn.aiyo.fne.tarot.widget

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import cn.aiyo.fne.tarot.R
import cn.aiyo.fne.tarot.databinding.LayoutWitchBinding
import cn.aiyo.fne.tarot.utils.ImageLoaderUtil
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.enum.TarotStepEnum
import java.util.Random

class WitchLayout @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attr, defStyle) {

    private var binding: LayoutWitchBinding =
        LayoutWitchBinding.inflate(LayoutInflater.from(context),this,true)

    //组合缩放气泡
    val animatorSet = AnimatorSet()
    private var tarotStepEnum: TarotStepEnum = TarotStepEnum.Default
    val witchList = listOf(R.drawable.tarot_home_cat_anim1_wink,R.drawable.tarot_home_cat_anim2_blink,
        R.drawable.tarot_home_cat_anim3_breathing,R.drawable.tarot_home_cat_anim4_ball,
        R.drawable.tarot_home_cat_anim5_ponder,R.drawable.tarot_home_cat_anim6_wave)
    init {
        // 创建一个 Random 实例
        val randomIndex = Random().nextInt(witchList.size)
        // 随机女巫
        ImageLoaderUtil.loadGifImage(witchList[randomIndex],binding.ivGif)
        initAnimator()
    }
    fun initAnimator() {
        //缩放动画
        val alphaAnim = ObjectAnimator.ofPropertyValuesHolder(
            binding.ivLeft,
            PropertyValuesHolder.ofFloat("scaleX", 0f, 1f), // X轴缩放：1.0→1.5
            PropertyValuesHolder.ofFloat("scaleY", 0f, 1f),
        )

        val rightAlphaAnim = ObjectAnimator.ofPropertyValuesHolder(
            binding.ivRifht,
            PropertyValuesHolder.ofFloat("scaleX", 0f, 1f), // X轴缩放：1.0→1.5
            PropertyValuesHolder.ofFloat("scaleY", 0f, 1f)  // Y轴缩放：1.0→1.5
        )
        animatorSet.setDuration(300)
        animatorSet.play(alphaAnim).with(rightAlphaAnim)
    }
    //设置模式
    fun setTarotStepEnum(tarotStep: TarotStepEnum){
        tarotStepEnum = tarotStep

        var rightWidth = SizeUtils.dp2px(tarotStepEnum.rightWidth.toFloat())
        var rightHeight = SizeUtils.dp2px(tarotStepEnum.rightHeight.toFloat())
        if (tarotStep==TarotStepEnum.Default || tarotStep==TarotStepEnum.DrawCardComplete){
            binding.ivRifht.setImageBitmap(null)
            rightWidth = 0
            rightHeight = 0
        }else{
            binding.ivRifht.setImageResource(tarotStep.rightSrc)
        }
        val layoutParamsRight = binding.ivRifht.layoutParams as ConstraintLayout.LayoutParams
        layoutParamsRight.width = rightWidth
        layoutParamsRight.height = rightHeight
        binding.ivRifht.layoutParams = layoutParamsRight

        binding.ivLeft.setImageResource(tarotStep.leftSrc)
        val leftWidth = SizeUtils.dp2px(tarotStepEnum.width.toFloat())
        val leftHeight = SizeUtils.dp2px(tarotStepEnum.height.toFloat())



        val layoutParams = binding.ivLeft.layoutParams as ConstraintLayout.LayoutParams
        layoutParams.width = leftWidth
        layoutParams.height = leftHeight
        binding.ivLeft.layoutParams = layoutParams

        binding.ivLeft.pivotX = leftWidth.toFloat()
        binding.ivLeft.pivotY = leftHeight.toFloat()
        binding.ivRifht.pivotX = 0f
        binding.ivRifht.pivotY = rightHeight.toFloat()
        animatorSet.start()
    }


}
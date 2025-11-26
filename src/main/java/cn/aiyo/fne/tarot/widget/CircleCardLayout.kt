package cn.aiyo.fne.tarot.widget

import android.content.Context
import android.util.AttributeSet
import android.util.Size
import android.view.MotionEvent
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.children
import androidx.core.view.isGone
import cn.aiyo.fne.tarot.R
import cn.aiyo.fne.tarot.utils.SizeUtils
import cn.aiyo.fne.tarot.utils.ToastUtils
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class CircleCardLayout @JvmOverloads constructor(
    context: Context,
    attr: AttributeSet? = null,
    defStyle: Int = 0
) : ViewGroup(context, attr, defStyle), OnClickListener {

    companion object {
        private const val CARD_COUNT = 78
        private const val ANGLE_RANGE = 270f
        private const val START_ANGLE = 135f
        private const val MIN_OFFSET = 40f
        private const val MAX_OFFSET = 235f
    }

    val cardCanExtractState = AtomicBoolean(true)
    private var lastX = 0f
    private var currentOffset = START_ANGLE
    private val cardSize = Size(SizeUtils.dp2px(50f), SizeUtils.dp2px(88f))
    private val touchSlow by lazy { ViewConfiguration.get(context).scaledTouchSlop }
    init {
        // 添加子View
        repeat(CARD_COUNT) {index ->
            val imageView = ImageView(context).apply {
                setImageResource(R.drawable.tarot_card_flag)
                layoutParams = LayoutParams(cardSize.width, cardSize.height)
            }
            imageView.tag = index
            imageView.setOnClickListener(this)
            addView(imageView)
        }
    }

    fun reset() {
        lastX = 0f
        currentOffset = START_ANGLE
        lastClickIndex = -1
        for (entry in extractMapping.entries) {
            (getChildAt(entry.key) as ImageView).also { tempIv ->
                tempIv.setImageResource(R.drawable.tarot_card_flag)
                tempIv.visibility = View.VISIBLE
            }
        }
        requestLayout()
        extractMapping.clear()
    }

    var onCardExtractCall: ((Map<Int, String>, IntArray, Float) -> Unit)? = null
    private var lastClickIndex = -1
    private val extractMapping = mutableMapOf<Int, String>()
    override fun onClick(v: View?) {
        when(v) {
            is ImageView -> {
                if(!cardCanExtractState.get()) {
                    return
                }
                if(extractMapping.size >= 3) {
                    ToastUtils.showShort(context,"最多只能选取3张卡牌噢～")
                    return
                }
                val index = v.tag as Int
                if(extractMapping.containsKey(index)) {
//                    ToastUtils.showShort(context,"已被选取${index}")
                    return
                }
                if(lastClickIndex == index) {//二次选取 = 确认选中
//                    ToastUtils.showShort(context,"确认选取${lastClickIndex}")
                    extractMapping[lastClickIndex] = ""
                    val loc = IntArray(2)
                    v.getLocationOnScreen(loc)
                    onCardExtractCall?.invoke(extractMapping, loc, v.rotation)
                    v.setImageBitmap(null)
                    v.visibility = View.GONE
                    lastClickIndex = -1
                    requestLayout()
                    return
                }
//                ToastUtils.showShort(context,index.toString())
                lastClickIndex = index
                requestLayout()
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val radius = width * 0.6f
//        val height = (radius * 2 + cardSize.height).toInt()
        val height = width * 0.5f
        setMeasuredDimension(width, height.toInt())

        // 测量子View
        children.forEach { child ->
            measureChild(child, widthMeasureSpec, heightMeasureSpec)
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val centerX = width / 2f
//        val centerY = height * 0.65f
        val centerY = width * 0.75f
        val radius = width * 0.58f

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if(child.isGone) {
                continue
            }
            val angle = i * (ANGLE_RANGE / CARD_COUNT) + currentOffset
            var x = centerX + radius * cos(Math.toRadians(angle.toDouble())).toFloat()
            var y = centerY + radius * sin(Math.toRadians(angle.toDouble())).toFloat()
            if(i == lastClickIndex) {
                x = centerX + radius* 1.05f * cos(Math.toRadians(angle.toDouble())).toFloat()
                y = centerY + radius  * 1.05f * sin(Math.toRadians(angle.toDouble())).toFloat()
            }

            child.layout(
                (x - cardSize.width / 2).toInt(),
                (y - cardSize.height / 2).toInt(),
                (x + cardSize.width / 2).toInt(),
                (y + cardSize.height / 2).toInt()
            )
            child.rotation = angle + 90
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        when(ev?.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = ev.x
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - lastX
                if (abs(dx) > touchSlow) {
                    return true
                }
            }
        }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastClickIndex = -1
                requestLayout()
                lastX = event.x
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - lastX
                currentOffset += dx * 0.5f
                currentOffset = currentOffset.coerceIn(MIN_OFFSET, MAX_OFFSET)
                lastX = event.x
                requestLayout()
                return true
            }
//            MotionEvent.ACTION_UP -> {
//                checkCardClick(event.x, event.y)
//                return true
//            }
        }
        return super.onTouchEvent(event)
    }

}
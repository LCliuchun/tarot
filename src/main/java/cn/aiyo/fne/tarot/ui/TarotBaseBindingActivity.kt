package cn.aiyo.fne.tarot.ui

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import cn.aiyo.fne.tarot.utils.KtHttpRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import androidx.core.graphics.toColorInt


abstract class TarotBaseBindingActivity<T: ViewBinding>: AppCompatActivity(), KtHttpRequest {
    override val mainScope: CoroutineScope = lifecycleScope

    protected abstract fun targetBinding(): T

    protected val mBinding: T by lazy { targetBinding() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(mBinding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val window = window
            // 1. 让布局延伸到状态栏
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE) // 可选，但推荐
            // 2. 设置状态栏完全透明
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = "#0f0f0e".toColorInt()
        }
        ViewCompat.setOnApplyWindowInsetsListener(mBinding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)

            insets
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mainScope.cancel()
    }
    protected fun handNotchWidget(v: View) {
        val statusBarHeight = getStatusBarHeight()
        if(statusBarHeight > 0) {
            setLayoutParamsByPX(v, ViewGroup.LayoutParams.MATCH_PARENT, statusBarHeight)
        }
    }

    fun getStatusBarHeight():Int{
        var statusBarHeight = 0
        // 尝试获取状态栏高度的资源 ID
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            // 根据资源 ID 获取尺寸
            statusBarHeight = resources.getDimensionPixelSize(resourceId)
        }
        return statusBarHeight
    }
    open fun setLayoutParamsByPX(iv: View, widthPX: Int, heightPX: Int) {
        var lp = iv.layoutParams
        var needSet = true
        if (lp == null) {
            lp = ViewGroup.LayoutParams(widthPX, heightPX)
        } else {
            if (lp.width == widthPX && lp.height == heightPX) {
                needSet = false
            } else {
                lp.width = widthPX
                lp.height = heightPX
            }
        }
        if (needSet) {
            iv.layoutParams = lp
        }
    }
}
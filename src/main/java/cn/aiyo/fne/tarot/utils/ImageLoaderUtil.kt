package cn.aiyo.fne.tarot.utils

import android.R
import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.ImageView
import androidx.annotation.Nullable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.ImageViewTarget


/**
 * @Description 图片加载
 * @Author zxs
 * @CreateTime 2025年11月18日 15:39:32
 */
object ImageLoaderUtil {
    fun loadCornerPathImage(path: String, iv: ImageView, corners: Int) {
        if (isNotValid(iv)) {
            return
        }
        Log.d("ImageLoaderUtil", "loadCornerPathImage: path:$path")
        //设置图片圆角角度
        val roundedCorners = RoundedCorners(corners)
        //通过RequestOptions扩展功能,override:采样率,因为ImageView就这么大,可以压缩图片,降低内存消耗
        val options = RequestOptions.bitmapTransform(roundedCorners)
        Glide.with(iv.context).load(path)
            //                .apply(options)
            .transform(
                CenterCrop(),
                RoundedCorners(corners)
            ) // .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
            .into(iv)
    }

    fun loadGifImage(path: Int, iv: ImageView) {
        if (isNotValid(iv)) {
            return
        }
        Glide.with(iv.context)
            .asGif()
            .load(path)
            .into(object : ImageViewTarget<GifDrawable?>(iv) {
                override fun setResource(@Nullable resource: GifDrawable?) {
                    iv.setImageDrawable(resource);
                    if (resource != null) {
                        // 设置为无限循环
                        resource.setLoopCount(GifDrawable.LOOP_FOREVER)
                        // 开始播放
                        resource.start()
                    }
                }
            })
    }

    private fun isNotValid(iv: ImageView?): Boolean {
        if (iv == null || iv.context == null) {
            return true
        }
        return isNotValidContext(iv.context)
    }

    //Activity 销毁时也为无效
    fun isNotValidContext(context: Context?): Boolean {
        if (context is Activity) {
            val activity = context
            if (activity.isDestroyed || activity.isFinishing) {
                return true
            }
        }
        return false
    }
}
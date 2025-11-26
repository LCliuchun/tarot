package cn.aiyo.fne.tarot.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import cn.aiyo.fne.tarot.databinding.ItemTarotProblemAdapterBinding
import cn.aiyo.fne.tarot.utils.SizeUtils

class TarotProblemAdapter(private val tarotList: List<String>,private val onItemClick: (String) -> Unit): RecyclerView.Adapter<TarotProblemAdapter.TarotViewHolder>() {
    // 1. 自定义 ViewHolder（使用视图绑定，避免 findViewById）
    inner class TarotViewHolder(val binding: ItemTarotProblemAdapterBinding) : RecyclerView.ViewHolder(binding.root) {
        // 绑定数据到视图的方法（可选，简化 onBindViewHolder 逻辑）
        fun bind(tarotCard: String,position: Int) {
            binding.tvContent.text = tarotCard
            val layoutParams = binding.tvContent.layoutParams as LinearLayout.LayoutParams
            if (position==0){
                layoutParams.marginStart = SizeUtils.dp2px(15f)
                layoutParams.marginEnd = SizeUtils.dp2px(3f)
            }else if (position == tarotList.size-1){
                layoutParams.marginEnd = SizeUtils.dp2px(15f)
                layoutParams.marginStart = SizeUtils.dp2px(3f)
            }else{
                layoutParams.marginEnd = SizeUtils.dp2px(3f)
                layoutParams.marginStart = SizeUtils.dp2px(3f)
            }
            binding.tvContent.layoutParams = layoutParams
            // 列表项点击事件
            binding.root.setOnClickListener {onItemClick.invoke(tarotCard) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarotViewHolder {
        // 使用视图绑定加载布局（需启用 View Binding）
        val binding = ItemTarotProblemAdapterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false // 不立即附加到父布局（由 RecyclerView 管理）
        )
        return TarotViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return tarotList.size
    }

    override fun onBindViewHolder(holder: TarotViewHolder, position: Int) {
        val tarotCard = tarotList[position] // 获取当前位置的数据
        holder.bind(tarotCard,position) // 调
    }
}
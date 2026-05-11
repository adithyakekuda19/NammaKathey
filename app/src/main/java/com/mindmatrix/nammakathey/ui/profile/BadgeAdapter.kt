package com.mindmatrix.nammakathey.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammakathey.R
import com.mindmatrix.nammakathey.databinding.ItemBadgeBinding
import com.mindmatrix.nammakathey.model.District

class BadgeAdapter(
    private var districts: List<District>,
    private var earned: Set<String>,
    private var isKannada: Boolean
) : RecyclerView.Adapter<BadgeAdapter.VH>() {

    fun update(d: List<District>, e: Set<String>, kn: Boolean) {
        districts = d; earned = e; isKannada = kn
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemBadgeBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemBadgeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = districts[position]
        val isEarned = earned.contains(d.id)
        holder.b.tvBadgeDistrict.text = d.displayName(isKannada)
        holder.b.tvBadgeHero.text = d.hero.displayName(isKannada)
        holder.b.tvBadgeIcon.text = if (isEarned) "🏅" else "🔒"
        val ctx = holder.b.root.context
        holder.b.cardRoot.setCardBackgroundColor(
            ContextCompat.getColor(ctx, if (isEarned) R.color.badge_earned else R.color.badge_locked)
        )
        holder.b.tvBadgeDistrict.alpha = if (isEarned) 1f else 0.55f
        holder.b.tvBadgeHero.alpha = if (isEarned) 1f else 0.55f
    }

    override fun getItemCount() = districts.size
}

package com.mindmatrix.nammakathey.ui.map

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammakathey.databinding.ItemDistrictCardBinding
import com.mindmatrix.nammakathey.model.District

class DistrictGridAdapter(
    private var items: List<District>,
    private var isKannada: Boolean,
    private val onClick: (District) -> Unit
) : RecyclerView.Adapter<DistrictGridAdapter.VH>() {

    fun update(newItems: List<District>, kn: Boolean) {
        items = newItems
        isKannada = kn
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemDistrictCardBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemDistrictCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = items[position]
        holder.b.tvDistrictName.text = d.displayName(isKannada)
        holder.b.tvHeroName.text = d.hero.displayName(isKannada)
        holder.b.tvDistrictInitial.text = d.displayName(isKannada).take(1)
        holder.b.root.setOnClickListener { onClick(d) }
    }

    override fun getItemCount() = items.size
}

package com.mindmatrix.nammakathey.ui.storybook

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammakathey.databinding.ItemStoryPageBinding
import com.mindmatrix.nammakathey.model.StoryPage

class StoryPageAdapter(
    private var pages: List<StoryPage> = emptyList()
) : RecyclerView.Adapter<StoryPageAdapter.VH>() {

    fun update(newPages: List<StoryPage>) {
        pages = newPages
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemStoryPageBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemStoryPageBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = pages[position]
        holder.b.tvHeroName.text = p.heroName
        holder.b.tvHeroTitle.text = p.heroTitle
        holder.b.tvHeroEra.text = p.heroEra
        holder.b.tvStory.text = p.text
        holder.b.tvPageIndicator.text = "${p.pageNumber} / ${p.totalPages}"
        // Show hero header big on first page only
        val firstPageHeader = if (p.isFirstPage) android.view.View.VISIBLE else android.view.View.GONE
        holder.b.heroHeader.visibility = firstPageHeader
    }

    override fun getItemCount() = pages.size
}

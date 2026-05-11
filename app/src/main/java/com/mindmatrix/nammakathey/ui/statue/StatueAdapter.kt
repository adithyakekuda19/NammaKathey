package com.mindmatrix.nammakathey.ui.statue

import android.location.Location
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammakathey.databinding.ItemStatueBinding
import com.mindmatrix.nammakathey.model.District

class StatueAdapter(
    private var districts: List<District>,
    private var isKannada: Boolean,
    private var userLocation: Location?,
    private val onMapClick: (District) -> Unit
) : RecyclerView.Adapter<StatueAdapter.VH>() {

    fun update(d: List<District>, kn: Boolean, loc: Location?) {
        districts = d
        isKannada = kn
        userLocation = loc
        // Sort by distance if we have location
        if (loc != null) {
            districts = districts.sortedBy { distanceTo(it) }
        }
        notifyDataSetChanged()
    }

    private fun distanceTo(d: District): Float {
        val u = userLocation ?: return Float.MAX_VALUE
        val r = FloatArray(1)
        Location.distanceBetween(u.latitude, u.longitude, d.hero.statue_lat, d.hero.statue_lng, r)
        return r[0]
    }

    inner class VH(val b: ItemStatueBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemStatueBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val d = districts[position]
        holder.b.tvStatueName.text = d.hero.displayStatueName(isKannada)
        holder.b.tvDistrictName.text = d.displayName(isKannada)
        holder.b.tvHeroName.text = d.hero.displayName(isKannada)
        val u = userLocation
        holder.b.tvDistance.text = if (u != null) {
            val d_m = distanceTo(d)
            if (d_m < 1000) "${d_m.toInt()} m"
            else "${"%.1f".format(d_m / 1000)} km"
        } else "—"
        holder.b.btnOpenMap.setOnClickListener { onMapClick(d) }
    }

    override fun getItemCount() = districts.size
}

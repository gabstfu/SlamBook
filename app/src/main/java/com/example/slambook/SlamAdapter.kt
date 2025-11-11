package com.example.slambook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SlamAdapter(
    private val slamList: List<SlamEntry>,
    private val onItemClick: (Int) -> Unit,
    private val onOptionsClick: (Int) -> Unit
) : RecyclerView.Adapter<SlamAdapter.SlamViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlamViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slam_entry, parent, false)
        return SlamViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlamViewHolder, position: Int) {
        val entry = slamList[position]
        holder.name.text = entry.firstname
        holder.nickname.text = "@${entry.nickname}"
        holder.message.text = entry.message
        holder.favoriteIcon.visibility = if (entry.isFavorite) View.VISIBLE else View.INVISIBLE

        holder.itemView.setOnClickListener { onItemClick(position) }
        holder.btnOptions.setOnClickListener { onOptionsClick(position) }
    }

    override fun getItemCount() = slamList.size

    class SlamViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvName)
        val nickname: TextView = view.findViewById(R.id.tvNickname)
        val message: TextView = view.findViewById(R.id.tvMessage)
        val favoriteIcon: ImageView = view.findViewById(R.id.ivFavorite)
        val btnOptions: ImageView = view.findViewById(R.id.btnOptions)
    }
}

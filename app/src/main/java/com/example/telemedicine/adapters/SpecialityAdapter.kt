package com.example.telemedicine.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.telemedicine.R

class SpecialityAdapter(private val specialities: List<String>, private val onSelect: (String) -> Unit) :
    RecyclerView.Adapter<SpecialityAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvSpecialityName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_speciality, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvName.text = specialities[position]
        holder.itemView.setOnClickListener { onSelect(specialities[position]) }
    }

    override fun getItemCount() = specialities.size
}

package com.example.telemedicine.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.telemedicine.R
import com.example.telemedicine.models.Consultation
import com.google.android.material.button.MaterialButton

class ConsultationRequestAdapter(
    private var requests: List<Consultation>,
    private val onAccept: (Consultation) -> Unit,
    private val onDecline: (Consultation) -> Unit
) : RecyclerView.Adapter<ConsultationRequestAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvPatientName)
        val tvAge: TextView = view.findViewById(R.id.tvPatientAge)
        val btnAccept: MaterialButton = view.findViewById(R.id.btnAccept)
        val btnDecline: MaterialButton = view.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_consultation_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]
        holder.tvName.text = request.patientName
        holder.tvAge.text = "Age: ${request.age}"
        holder.btnAccept.setOnClickListener { onAccept(request) }
        holder.btnDecline.setOnClickListener { onDecline(request) }
    }

    override fun getItemCount() = requests.size

    fun updateData(newRequests: List<Consultation>) {
        requests = newRequests
        notifyDataSetChanged()
    }
}

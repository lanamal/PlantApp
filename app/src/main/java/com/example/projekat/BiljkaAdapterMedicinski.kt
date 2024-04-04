package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class BiljkaAdapterMedicinski(var biljke: List<Biljka>) :
    RecyclerView.Adapter<BiljkaViewHolderMedicinski>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiljkaViewHolderMedicinski {
        val inflater = LayoutInflater.from(parent.context)
        return BiljkaViewHolderMedicinski(inflater, parent)
    }

    override fun onBindViewHolder(holder: BiljkaViewHolderMedicinski, position: Int) {
        val biljka = biljke[position]
        holder.bind(biljka)
    }

    override fun getItemCount(): Int = biljke.size

    @SuppressLint("NotifyDataSetChanged")
    fun postaviBiljke(biljke: List<Biljka>) {
        this.biljke = biljke
        notifyDataSetChanged()
    }
}
package com.example.projekat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class BiljkaAdapterKuharski(val biljke: List<Biljka>) :
    RecyclerView.Adapter<BiljkaViewHolderKuharski>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiljkaViewHolderKuharski {
        val inflater = LayoutInflater.from(parent.context)
        return BiljkaViewHolderKuharski(inflater, parent)
    }

    override fun onBindViewHolder(holder: BiljkaViewHolderKuharski, position: Int) {
        val biljka = biljke[position]
        holder.bind(biljka)
    }

    override fun getItemCount(): Int = biljke.size
}
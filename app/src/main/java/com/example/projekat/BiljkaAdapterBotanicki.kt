package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class BiljkaAdapterBotanicki(var biljke: List<Biljka>) :
    RecyclerView.Adapter<BiljkaViewHolderBotanicki>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiljkaViewHolderBotanicki {
        val inflater = LayoutInflater.from(parent.context)
        return BiljkaViewHolderBotanicki(inflater, parent)
    }

    override fun onBindViewHolder(holder: BiljkaViewHolderBotanicki, position: Int) {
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
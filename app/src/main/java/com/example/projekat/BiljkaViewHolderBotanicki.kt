package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BiljkaViewHolderBotanicki(private val inflater: LayoutInflater, parent: ViewGroup) :
    RecyclerView.ViewHolder(inflater.inflate(R.layout.botanicki, parent, false)) {

    private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
    private var porodicaItem: TextView = itemView.findViewById(R.id.porodicaItem)
    private var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
    private val klimatskiTipItem: TextView = itemView.findViewById(R.id.klimatskiTipItem)
    private val zemljisniTipItem: TextView = itemView.findViewById(R.id.zemljisniTipItem)

    @SuppressLint("DiscouragedApi")
    fun bind(biljka: Biljka) {
        nazivItem.text = biljka.naziv
        porodicaItem.text = biljka.porodica
        val context = itemView.context
        val resourceId = context.resources.getIdentifier("biljke", "drawable", context.packageName)
        slikaItem.setImageResource(resourceId)
        klimatskiTipItem.text = biljka.klimatskiTipovi.firstOrNull()?.opis ?: ""
        zemljisniTipItem.text = biljka.zemljisniTipovi.firstOrNull()?.naziv ?: ""
    }
}
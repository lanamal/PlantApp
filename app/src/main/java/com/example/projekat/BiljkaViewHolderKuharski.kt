package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BiljkaViewHolderKuharski(private val inflater: LayoutInflater, parent: ViewGroup) :
    RecyclerView.ViewHolder(inflater.inflate(R.layout.kuharski, parent, false)) {

    private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
    private var profilOkusaItem: TextView = itemView.findViewById(R.id.profilOkusaItem)
    private var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
    private val jelo1Item: TextView = itemView.findViewById(R.id.jelo1Item)
    private val jelo2Item: TextView = itemView.findViewById(R.id.jelo2Item)
    private val jelo3Item: TextView = itemView.findViewById(R.id.jelo3Item)

    @SuppressLint("DiscouragedApi")
    fun bind(biljka: Biljka) {
        nazivItem.text = biljka.naziv
        profilOkusaItem.text = biljka.profilOkusa.opis
        val context = itemView.context
        val resourceId = context.resources.getIdentifier("biljke", "drawable", context.packageName)
        slikaItem.setImageResource(resourceId)
        jelo1Item.text = (biljka.jela.getOrNull(0) ?: "").toString()
        jelo2Item.text = (biljka.jela.getOrNull(1) ?: "").toString()
        jelo3Item.text = (biljka.jela.getOrNull(2) ?: "").toString()
    }
}
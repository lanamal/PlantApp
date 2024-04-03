package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BiljkaViewHolderMedicinski(private val inflater: LayoutInflater, parent: ViewGroup) :
    RecyclerView.ViewHolder(inflater.inflate(R.layout.medicinski, parent, false)) {

    private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
    private var upozorenjeItem: TextView = itemView.findViewById(R.id.upozorenjeItem)
    private var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
    private val korist1Item: TextView = itemView.findViewById(R.id.korist1Item)
    private val korist2Item: TextView = itemView.findViewById(R.id.korist2Item)
    private val korist3Item: TextView = itemView.findViewById(R.id.korist3Item)

    @SuppressLint("DiscouragedApi")
    fun bind(biljka: Biljka) {
        nazivItem.text = biljka.naziv
        upozorenjeItem.text = biljka.medicinskoUpozorenje
        val context = itemView.context
        val resourceId = context.resources.getIdentifier("biljke", "drawable", context.packageName)
        slikaItem.setImageResource(resourceId)
        korist1Item.text = (biljka.medicinskeKoristi.getOrNull(0) ?: "").toString()
        korist2Item.text = (biljka.medicinskeKoristi.getOrNull(1) ?: "").toString()
        korist3Item.text = (biljka.medicinskeKoristi.getOrNull(2) ?: "").toString()
    }
}
package com.example.projekat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

class BiljkaAdapterMedicinski(var biljke: List<Biljka>, private val trefleDAO: TrefleDAO) :
    RecyclerView.Adapter<BiljkaAdapterMedicinski.BiljkaViewHolderMedicinski>(), CoroutineScope {

    private val job = Job()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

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

    //dodajem kao inner class zbog lakse implementacije korutine
    inner class BiljkaViewHolderMedicinski(inflater: LayoutInflater, parent: ViewGroup) :
        RecyclerView.ViewHolder(inflater.inflate(R.layout.medicinski, parent, false)) {

        private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
        private var upozorenjeItem: TextView = itemView.findViewById(R.id.upozorenjeItem)
        var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
        private val korist1Item: TextView = itemView.findViewById(R.id.korist1Item)
        private val korist2Item: TextView = itemView.findViewById(R.id.korist2Item)
        private val korist3Item: TextView = itemView.findViewById(R.id.korist3Item)

        fun bind(biljka: Biljka) {
            nazivItem.text = biljka.naziv
            upozorenjeItem.text = biljka.medicinskoUpozorenje
            launch {
                val bitmap = withContext(Dispatchers.IO) {
                    trefleDAO.getImage(biljka)
                }
                withContext(Dispatchers.Main) {
                    Glide.with(itemView.context)
                        .load(bitmap)
                        .centerCrop()
                        .placeholder(R.drawable.biljke)
                        .into(slikaItem)
                }
            }
            korist1Item.text = (biljka.medicinskeKoristi.getOrNull(0) ?: "").toString()
            korist2Item.text = (biljka.medicinskeKoristi.getOrNull(1) ?: "").toString()
            korist3Item.text = (biljka.medicinskeKoristi.getOrNull(2) ?: "").toString()
        }
    }
}
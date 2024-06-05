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

class BiljkaAdapterKuharski(var biljke: List<Biljka>, private val trefleDAO: TrefleDAO) :
    RecyclerView.Adapter<BiljkaAdapterKuharski.BiljkaViewHolderKuharski>(), CoroutineScope {

    private val job = Job()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiljkaViewHolderKuharski {
        val inflater = LayoutInflater.from(parent.context)
        return BiljkaViewHolderKuharski(inflater, parent)
    }
    override fun onBindViewHolder(holder: BiljkaViewHolderKuharski, position: Int) {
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
    inner class BiljkaViewHolderKuharski(inflater: LayoutInflater, parent: ViewGroup) :
        RecyclerView.ViewHolder(inflater.inflate(R.layout.kuharski, parent, false)) {

        private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
        private var profilOkusaItem: TextView = itemView.findViewById(R.id.profilOkusaItem)
        var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
        private val jelo1Item: TextView = itemView.findViewById(R.id.jelo1Item)
        private val jelo2Item: TextView = itemView.findViewById(R.id.jelo2Item)
        private val jelo3Item: TextView = itemView.findViewById(R.id.jelo3Item)

        @SuppressLint("DiscouragedApi")
        fun bind(biljka: Biljka) {
            nazivItem.text = biljka.naziv
            profilOkusaItem.text = biljka.profilOkusa.opis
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
            jelo1Item.text = (biljka.jela.getOrNull(0) ?: "").toString()
            jelo2Item.text = (biljka.jela.getOrNull(1) ?: "").toString()
            jelo3Item.text = (biljka.jela.getOrNull(2) ?: "").toString()
        }
    }
}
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

class BiljkaAdapterBotanicki(var biljke: List<Biljka>, private val trefleDAO: TrefleDAO) :
    RecyclerView.Adapter<BiljkaAdapterBotanicki.BiljkaViewHolderBotanicki>(), CoroutineScope {

    private val job = Job()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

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

    //dodajem kao inner class zbog lakse implementacije korutine
    inner class BiljkaViewHolderBotanicki(inflater: LayoutInflater, parent: ViewGroup) :
        RecyclerView.ViewHolder(inflater.inflate(R.layout.botanicki, parent, false)) {

        private var nazivItem: TextView = itemView.findViewById(R.id.nazivItem)
        private var porodicaItem: TextView = itemView.findViewById(R.id.porodicaItem)
        var slikaItem: ImageView = itemView.findViewById(R.id.slikaItem)
        private val klimatskiTipItem: TextView = itemView.findViewById(R.id.klimatskiTipItem)
        private val zemljisniTipItem: TextView = itemView.findViewById(R.id.zemljisniTipItem)

        @SuppressLint("DiscouragedApi")
        fun bind(biljka: Biljka) {
            nazivItem.text = biljka.naziv
            porodicaItem.text = biljka.porodica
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
            klimatskiTipItem.text = biljka.klimatskiTipovi.firstOrNull()?.opis ?: ""
            zemljisniTipItem.text = biljka.zemljisniTipovi.firstOrNull()?.naziv ?: ""
        }
    }
}
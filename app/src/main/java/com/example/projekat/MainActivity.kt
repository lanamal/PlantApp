package com.example.projekat

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapterBotanicki: BiljkaAdapterBotanicki
    private lateinit var adapterKuharski: BiljkaAdapterKuharski
    private lateinit var adapterMedicinski: BiljkaAdapterMedicinski
    private lateinit var originalBiljke: List<Biljka>
    private var moda: String = "Medicinski"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.biljkeRV)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapterBotanicki = BiljkaAdapterBotanicki(BiljkeData.biljke)
        adapterKuharski = BiljkaAdapterKuharski(BiljkeData.biljke)
        adapterMedicinski = BiljkaAdapterMedicinski(BiljkeData.biljke)

        originalBiljke = BiljkeData.biljke.toList()

        recyclerView.adapter = adapterMedicinski

        val spinner: Spinner = findViewById(R.id.modSpinner)
        ArrayAdapter.createFromResource(
            this,
            R.array.modovi,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
        }

        spinner.setSelection(0)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                moda = parent.getItemAtPosition(position) as String
                refreshRecyclerView()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                //nije potrebno ovdje
            }
        }

        recyclerView.addOnItemTouchListener(
            RecyclerItemClickListener(this, recyclerView, object : RecyclerItemClickListener.OnItemClickListener {
                override fun onItemClick(view: View, position: Int) {
                    val biljka = BiljkeData.biljke[position]
                    filterBiljke(biljka)
                }

                override fun onLongItemClick(view: View?, position: Int) {
                    //nije potrebno ovdje
                }
            })
        )

        val resetBtn: Button = findViewById(R.id.resetBtn)
        resetBtn.setOnClickListener {
            when (moda) {
                "Medicinski" -> {
                    adapterMedicinski = BiljkaAdapterMedicinski(originalBiljke)
                    recyclerView.adapter = adapterMedicinski
                }
                "Kuharski" -> {
                    adapterKuharski = BiljkaAdapterKuharski(originalBiljke)
                    recyclerView.adapter = adapterKuharski
                }
                "Botanički" -> {
                    adapterBotanicki = BiljkaAdapterBotanicki(originalBiljke)
                    recyclerView.adapter = adapterBotanicki
                }
            }
        }
        refreshRecyclerView()
    }

    private fun refreshRecyclerView() {
        when (moda) {
            "Botanički" -> {
                recyclerView.adapter = adapterBotanicki
            }
            "Kuharski" -> {
                recyclerView.adapter = adapterKuharski
            }
            else -> {
                recyclerView.adapter = adapterMedicinski
            }
        }
    }

    private fun filterBiljke(biljka: Biljka) {
        when (moda) {
            "Medicinski" -> {
                val filteredList = BiljkeData.biljke.filter { it.medicinskeKoristi.intersect(biljka.medicinskeKoristi).isNotEmpty() }
                adapterMedicinski = BiljkaAdapterMedicinski(filteredList)
                recyclerView.adapter = adapterMedicinski
            }
            "Kuharski" -> {
                val filteredList = BiljkeData.biljke.filter { it.profilOkusa == biljka.profilOkusa || it.jela.intersect(biljka.jela).isNotEmpty() }
                adapterKuharski = BiljkaAdapterKuharski(filteredList)
                recyclerView.adapter = adapterKuharski
            }
            "Botanički" -> {
                val filteredList = BiljkeData.biljke.filter { it.porodica == biljka.porodica && it.klimatskiTipovi.intersect(biljka.klimatskiTipovi).isNotEmpty() && it.zemljisniTipovi.intersect(biljka.zemljisniTipovi).isNotEmpty() }
                adapterBotanicki = BiljkaAdapterBotanicki(filteredList)
                recyclerView.adapter = adapterBotanicki
            }
        }
    }
}


package com.example.projekat

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

class MainActivity : AppCompatActivity(), CoroutineScope {
    private lateinit var recyclerView: RecyclerView
    private lateinit var biljkeData: BiljkeData
    private lateinit var adapterBotanicki: BiljkaAdapterBotanicki
    private lateinit var adapterKuharski: BiljkaAdapterKuharski
    private lateinit var adapterMedicinski: BiljkaAdapterMedicinski
    private var originalBiljke: List<Biljka> = listOf()
    private lateinit var filtriraneBiljke: List<Biljka>
    private var moda: String = "Medicinski"
    private lateinit var trefleDAO: TrefleDAO
    private lateinit var pretragaET: EditText
    private lateinit var bojaSPIN: Spinner
    private lateinit var brzaPretraga: Button
    private lateinit var odabranaBoja: String

    private val job = Job()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        biljkeData = BiljkeData.getInstance()
        trefleDAO = TrefleDAO(this)

        recyclerView = findViewById(R.id.biljkeRV)
        recyclerView.layoutManager = LinearLayoutManager(this)
        pretragaET = findViewById(R.id.pretragaET)
        bojaSPIN = findViewById(R.id.bojaSPIN)
        brzaPretraga = findViewById(R.id.brzaPretraga)

        originalBiljke = biljkeData.dobaviBiljke()

        adapterBotanicki = BiljkaAdapterBotanicki(originalBiljke, trefleDAO)
        adapterKuharski = BiljkaAdapterKuharski(originalBiljke, trefleDAO)
        adapterMedicinski = BiljkaAdapterMedicinski(originalBiljke, trefleDAO)

        filtriraneBiljke = originalBiljke.toList()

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

        ArrayAdapter.createFromResource(
            this,
            R.array.boje,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            bojaSPIN.adapter = adapter
        }

        bojaSPIN.setSelection(0)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                moda = parent.getItemAtPosition(position) as String
                refreshRecyclerView()
                handleVisibility()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                //nije potrebno ovdje
            }
        }

        bojaSPIN.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                odabranaBoja = parent?.getItemAtPosition(position).toString()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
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
            originalBiljke = biljkeData.dobaviBiljke()
            filtriraneBiljke = originalBiljke.toList()
            spinner.setSelection(0)
            refreshRecyclerView()
        }

        val novaBiljkaBtn: Button = findViewById(R.id.novaBiljkaBtn)
        novaBiljkaBtn.setOnClickListener {
            val intent = Intent(this, NovaBiljkaActivity::class.java)
            startActivity(intent)
        }

        brzaPretraga.setOnClickListener {
            val flowerColor = bojaSPIN.selectedItem.toString()
            val searchString = pretragaET.text.toString()
            if (searchString.isNotEmpty() && flowerColor != "color") {
                launch {
                    val biljke = withContext(Dispatchers.IO) {
                        trefleDAO.getPlantsWithFlowerColor(flowerColor, searchString)
                    }
                    adapterBotanicki = BiljkaAdapterBotanicki(biljke, trefleDAO)
                    recyclerView.adapter = adapterBotanicki
                }
            }
        }

        refreshRecyclerView()
    }

    fun refreshRecyclerView() {
        when (moda) {
            "Botanički" -> {
                adapterBotanicki.postaviBiljke(filtriraneBiljke)
                recyclerView.adapter = adapterBotanicki
                resetBotanickiUnos()
            }
            "Kuharski" -> {
                adapterKuharski.postaviBiljke(filtriraneBiljke)
                recyclerView.adapter = adapterKuharski
            }
            else -> {
                adapterMedicinski.postaviBiljke(filtriraneBiljke)
                recyclerView.adapter = adapterMedicinski
            }
        }
    }
    private fun filterBiljke(biljka: Biljka) {
        filtriraneBiljke = when (moda) {
            "Medicinski" -> {
                originalBiljke.filter { it.medicinskeKoristi.intersect(biljka.medicinskeKoristi).isNotEmpty() }
            }
            "Kuharski" -> {
                originalBiljke.filter { it.profilOkusa == biljka.profilOkusa || it.jela.intersect(biljka.jela).isNotEmpty() }
            }
            "Botanički" -> {
                originalBiljke.filter { it.porodica == biljka.porodica && it.klimatskiTipovi.intersect(biljka.klimatskiTipovi).isNotEmpty() && it.zemljisniTipovi.intersect(biljka.zemljisniTipovi).isNotEmpty() }
            }
            else -> originalBiljke
        }
        refreshRecyclerView()
    }
    private fun handleVisibility() {
        if (moda == "Medicinski" || moda == "Kuharski") {
            pretragaET.visibility = View.GONE
            bojaSPIN.visibility = View.GONE
            brzaPretraga.visibility = View.GONE
        } else {
            pretragaET.visibility = View.VISIBLE
            bojaSPIN.visibility = View.VISIBLE
            brzaPretraga.visibility = View.VISIBLE
        }
    }
    override fun onResume() {
        super.onResume()
        originalBiljke = biljkeData.dobaviBiljke()
        filtriraneBiljke = originalBiljke.toList()
        refreshRecyclerView()
    }
    private fun resetBotanickiUnos() {
        pretragaET.text.clear()
        bojaSPIN.setSelection(0)
    }
}

package com.example.projekat

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

class NovaBiljkaActivity : AppCompatActivity(), CoroutineScope {
    private lateinit var nazivET: EditText
    private lateinit var porodicaET: EditText
    private lateinit var medicinskoUpozorenjeET: EditText
    private lateinit var jeloET: EditText
    private lateinit var medicinskaKoristLV: ListView
    private lateinit var klimatskiTipLV: ListView
    private lateinit var zemljisniTipLV: ListView
    private lateinit var profilOkusaLV: ListView
    private lateinit var jelaLV: ListView
    private lateinit var dodajJeloBtn: Button
    private lateinit var dodajBiljkuBtn: Button
    private lateinit var uslikajBiljkuBtn: Button
    private lateinit var slikaIV: ImageView
    private lateinit var biljkeData: BiljkeData
    private val jelaList = mutableListOf<String>()
    private lateinit var trefleDAO: TrefleDAO
    private lateinit var slikaBiljke: Bitmap
    private lateinit var biljkaDao: BiljkaDAO
    private lateinit var databaseBiljke: BiljkaDatabase

    companion object {
        const val REQUEST_IMAGE_CAPTURE = 1
    }
    private val job = Job()
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

    @SuppressLint("QueryPermissionsNeeded")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dodaj_biljku)
        biljkeData = BiljkeData.getInstance()
        trefleDAO = TrefleDAO(this)
        databaseBiljke = BiljkaDatabase.getDatabase(this)
        biljkaDao = databaseBiljke.biljkaDao()

        val uslikajBiljkuBtn: Button = findViewById(R.id.uslikajBiljkuBtn)
        uslikajBiljkuBtn.setOnClickListener {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (takePictureIntent.resolveActivity(packageManager) != null) {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
            }
        }

        val dodajBiljkuBtn: Button = findViewById(R.id.dodajBiljkuBtn)
        dodajBiljkuBtn.setOnClickListener {
            kreirajNovuBiljku()
        }

        initViews()
        setupListViewAdapters()
        implementFunctionality()
    }
    private fun initViews() {
        nazivET = findViewById(R.id.nazivET)
        porodicaET = findViewById(R.id.porodicaET)
        medicinskoUpozorenjeET = findViewById(R.id.medicinskoUpozorenjeET)
        jeloET = findViewById(R.id.jeloET)
        medicinskaKoristLV = findViewById(R.id.medicinskaKoristLV)
        klimatskiTipLV = findViewById(R.id.klimatskiTipLV)
        zemljisniTipLV = findViewById(R.id.zemljisniTipLV)
        profilOkusaLV = findViewById(R.id.profilOkusaLV)
        jelaLV = findViewById(R.id.jelaLV)
        dodajJeloBtn = findViewById(R.id.dodajJeloBtn)
        dodajBiljkuBtn = findViewById(R.id.dodajBiljkuBtn)
        uslikajBiljkuBtn = findViewById(R.id.uslikajBiljkuBtn)
        slikaIV = findViewById(R.id.slikaIV)
    }
    private fun kreirajNovuBiljku() {
        if (validateFields()) {
            val naziv = nazivET.text.toString()
            val porodica = porodicaET.text.toString()
            val medicinskoUpozorenje = medicinskoUpozorenjeET.text.toString()
            val jela = jelaList.toList()
            val selectedMedicinskaKorist = getMedicinskaKorist(medicinskaKoristLV)
            val selectedKlimatskiTip = getKlimatski(klimatskiTipLV)
            val selectedZemljisniTip = getZemljisni(zemljisniTipLV)
            val selectedProfilOkusa = getProfilOkusa(profilOkusaLV)

            val novaBiljka = Biljka(
                naziv = naziv,
                family = porodica,
                medicinskoUpozorenje = medicinskoUpozorenje,
                medicinskeKoristi = selectedMedicinskaKorist,
                profilOkusa = selectedProfilOkusa,
                jela = jela,
                klimatskiTipovi = selectedKlimatskiTip,
                zemljisniTipovi = selectedZemljisniTip,
                onlineChecked = false
            )
            //korutina za dodavanje i spasavanje
            CoroutineScope(Dispatchers.IO).launch {
                val fixedBiljka = withContext(Dispatchers.IO) {
                    trefleDAO.fixData(novaBiljka)
                }
                biljkaDao.saveBiljka(fixedBiljka)
                if(::slikaBiljke.isInitialized){
                    Log.d("NovaBiljkaActivity", "${biljkaDao.addImage(biljkaDao.getAllBiljkas().last().id, slikaBiljke)}")
                }
                finish()
            }
        }
    }
    private fun getProfilOkusa(profilOkusaLV: ListView): ProfilOkusaBiljke {
        val adapter = profilOkusaLV.adapter
        if (adapter is ArrayAdapter<*>) {
            for (i in 0 until adapter.count) {
                if (profilOkusaLV.isItemChecked(i)) {
                    return when (i) {
                        0 -> ProfilOkusaBiljke.MENTA
                        1 -> ProfilOkusaBiljke.CITRUSNI
                        2 -> ProfilOkusaBiljke.SLATKI
                        3 -> ProfilOkusaBiljke.BEZUKUSNO
                        4 -> ProfilOkusaBiljke.LJUTO
                        5 -> ProfilOkusaBiljke.KORIJENASTO
                        6 -> ProfilOkusaBiljke.AROMATICNO
                        7 -> ProfilOkusaBiljke.GORKO
                        else -> ProfilOkusaBiljke.LJUTO
                    }
                }
            }
        }
        return ProfilOkusaBiljke.LJUTO
    }
    private fun getZemljisni(zemljisniTipLV: ListView): List<Zemljiste> {
        val odabraneVrijednosti = ArrayList<Zemljiste>()
        val adapter = zemljisniTipLV.adapter
        if (adapter is ArrayAdapter<*>) {
            for (i in 0 until adapter.count) {
                if (zemljisniTipLV.isItemChecked(i)) {
                    val item: Zemljiste = when (i) {
                        0 -> Zemljiste.PJESKOVITO
                        1 -> Zemljiste.GLINENO
                        2 -> Zemljiste.ILOVACA
                        3 -> Zemljiste.CRNICA
                        4 -> Zemljiste.SLJUNKOVITO
                        5 -> Zemljiste.KRECNJACKO
                        else -> Zemljiste.CRNICA
                    }
                    odabraneVrijednosti.add(item)
                }
            }
        }
        return odabraneVrijednosti
    }
    private fun getKlimatski(klimatskiTipLV: ListView): List<KlimatskiTip> {
        val odabraneVrijednosti = ArrayList<KlimatskiTip>()
        val adapter = klimatskiTipLV.adapter
        if (adapter is ArrayAdapter<*>) {
            for (i in 0 until adapter.count) {
                if (klimatskiTipLV.isItemChecked(i)) {
                    val item: KlimatskiTip = when (i) {
                        0 -> KlimatskiTip.SREDOZEMNA
                        1 -> KlimatskiTip.TROPSKA
                        2 -> KlimatskiTip.SUBTROPSKA
                        3 -> KlimatskiTip.UMJERENA
                        4 -> KlimatskiTip.SUHA
                        5 -> KlimatskiTip.PLANINSKA
                        else -> KlimatskiTip.TROPSKA
                    }
                    odabraneVrijednosti.add(item)
                }
            }
        }
        return odabraneVrijednosti
    }
    private fun getMedicinskaKorist(medicinskaKoristLV: ListView): List<MedicinskaKorist> {
        val odabraneVrijednosti = ArrayList<MedicinskaKorist>()
        val adapter = medicinskaKoristLV.adapter
        if (adapter is ArrayAdapter<*>) {
            for (i in 0 until adapter.count) {
                if (medicinskaKoristLV.isItemChecked(i)) {
                    val item: MedicinskaKorist = when (i) {
                        0 -> MedicinskaKorist.SMIRENJE
                        1 -> MedicinskaKorist.PROTUUPALNO
                        2 -> MedicinskaKorist.PROTIVBOLOVA
                        3 -> MedicinskaKorist.REGULACIJAPRITISKA
                        4 -> MedicinskaKorist.REGULACIJAPROBAVE
                        5 -> MedicinskaKorist.PODRSKAIMUNITETU
                        else -> MedicinskaKorist.REGULACIJAPRITISKA
                    }
                    odabraneVrijednosti.add(item)
                }
            }
        }
        return odabraneVrijednosti
    }
    private fun setupListViewAdapters() {
        val medicinskaKoristAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            MedicinskaKorist.entries.map { it.opis }
        )
        medicinskaKoristLV.adapter = medicinskaKoristAdapter

        val klimatskiTipAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            KlimatskiTip.entries.map { it.opis }
        )
        klimatskiTipLV.adapter = klimatskiTipAdapter

        val zemljisniTipAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_multiple_choice,
            Zemljiste.entries.map { it.naziv }
        )
        zemljisniTipLV.adapter = zemljisniTipAdapter

        val profilOkusaAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            ProfilOkusaBiljke.entries.map { it.opis }
        )
        profilOkusaLV.adapter = profilOkusaAdapter

        val jelaAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, jelaList)
        jelaLV.adapter = jelaAdapter
    }
    private fun implementFunctionality() {
        jelaLV.setOnItemClickListener { parent, view, position, id ->
            jeloET.setText(jelaList[position])
            dodajJeloBtn.text = "Izmijeni jelo"
            dodajJeloBtn.tag = position
        }

        dodajJeloBtn.setOnClickListener {
            val novoJelo = jeloET.text.toString().trim()
            val tag = dodajJeloBtn.tag
            if (tag != null && tag is Int && tag != -1) {
                if (novoJelo.isNotEmpty()) {
                    jelaList[tag] = novoJelo
                } else {
                    jelaList.removeAt(tag)
                }
                jeloET.text.clear()
                dodajJeloBtn.tag = -1
                dodajJeloBtn.text = "Dodaj jelo"
            } else {
                if (novoJelo.isNotEmpty()) {
                    val novoJeloPom = novoJelo.toLowerCase()
                    if (!jelaList.any { it.toLowerCase() == novoJeloPom }) {
                        jelaList.add(novoJelo)
                        jeloET.text.clear()
                    } else {
                        Toast.makeText(this, "Jelo već postoji", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                } else {
                    Toast.makeText(this, "Unesite naziv jela", Toast.LENGTH_SHORT).show()
                }
            }
            (jelaLV.adapter as ArrayAdapter<*>).notifyDataSetChanged()
        }

        dodajBiljkuBtn.setOnClickListener {
            kreirajNovuBiljku()
        }

        uslikajBiljkuBtn.setOnClickListener {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
        }
    }
    private fun validateFields(): Boolean {
        var isValid = true

        if (nazivET.text.length !in 2..40) {
            nazivET.error = "Naziv mora biti između 2 i 40 znakova"
            isValid = false
        }

        if (porodicaET.text.length !in 2..20) {
            porodicaET.error = "Naziv porodice mora biti između 2 i 20 znakova"
            isValid = false
        }

        if (medicinskoUpozorenjeET.text.length !in 2..20) {
            medicinskoUpozorenjeET.error = "Medicinsko upozorenje mora biti između 2 i 20 znakova"
            isValid = false
        }

        if (jelaList.isEmpty()) {
            Toast.makeText(this, "Dodajte barem jedno jelo", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        val selectedMedicinskaKorist = medicinskaKoristLV.checkedItemCount
        val selectedKlimatskiTip = klimatskiTipLV.checkedItemCount
        val selectedZemljisniTip = zemljisniTipLV.checkedItemCount
        val selectedProfilOkusa = profilOkusaLV.checkedItemCount

        if (selectedMedicinskaKorist == 0 || selectedKlimatskiTip == 0 || selectedZemljisniTip == 0 || selectedProfilOkusa == 0) {
            Toast.makeText(this, "Odaberite barem jednu vrijednost u svim listama", Toast.LENGTH_SHORT).show()
            isValid = false
        }

        return isValid
    }
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            slikaBiljke = data?.extras?.get("data") as Bitmap
            slikaIV = findViewById(R.id.slikaIV)
            slikaIV.setImageBitmap(slikaBiljke)
        }
    }
}
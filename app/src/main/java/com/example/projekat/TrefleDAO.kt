package com.example.projekat

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.HttpURLConnection
import java.net.URL

class TrefleDAO() {
    private lateinit var context: Context
    private lateinit var biljkaDao: BiljkaDAO
    private lateinit var databaseBiljke: BiljkaDatabase

    constructor(context: Context) : this() {
        this.context = context
        databaseBiljke = BiljkaDatabase.getDatabase(context)
        biljkaDao = databaseBiljke.biljkaDao()
    }

    private val retrofit: TApiService by lazy {
        Retrofit.Builder().baseUrl("http://trefle.io/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TApiService::class.java)
    }

    private val trefleApi: TApiService = retrofit
    private val apiKey: String = BuildConfig.TREFLE_API_KEY
    private val defaultBitmap: Bitmap by lazy {
        BitmapFactory.decodeResource(context.resources, R.drawable.biljke)
    }

    private fun extractLatinName(naziv: String): String {
        val regex = "\\(([^)]+)\\)".toRegex()
        val matchResult = regex.find(naziv)
        return if (matchResult != null) {
            val matchedText = matchResult.groupValues[1]
            matchedText.replace(" ", "-").lowercase()
        } else {
            ""
        }
    }

    suspend fun getImage(biljka: Biljka): Bitmap {
        return try {
            //provjera da li vec postoji BiljkaBitmap za biljku
            val existingBitmap = withContext(Dispatchers.IO) {
                if (biljkaDao.existsBitmapByIdBiljka(biljka.id) == 1) {
                    biljkaDao.getBitmapById(biljka.id)
                } else {
                    null
                }
            }

            if (existingBitmap != null) {
                //ako da vrati bitmapu
                existingBitmap
            } else {
                //ako ne trazi od servisa sliku
                val latinName = extractLatinName(biljka.naziv)
                val plantResponse = trefleApi.pretraziBiljke(latinName, apiKey)

                if (plantResponse.plant.image_url.isNotEmpty()) {
                    val imageUrl = URL(plantResponse.plant.image_url)
                    val connection = imageUrl.openConnection() as HttpURLConnection
                    connection.doInput = true
                    connection.connect()
                    BitmapFactory.decodeStream(connection.inputStream)
                } else {
                    // Ako nema slike vrati defaultnu bitmapu
                    defaultBitmap
                }
            }
        } catch (e: Exception) {
            Log.e("TrefleDAO", "Error: ${e.message}")
            defaultBitmap
        }
    }

    private fun odrediKlimatskiTip(light: Int, humidity: Int): List<KlimatskiTip> {
        val tipKlime = mutableListOf<KlimatskiTip>()
        if (light in 6..9 && humidity in 1..5) tipKlime.add(KlimatskiTip.SREDOZEMNA)
        if (light in 8..10 && humidity in 7..10) tipKlime.add(KlimatskiTip.TROPSKA)
        if (light in 6..9 && humidity in 5..8) tipKlime.add(KlimatskiTip.SUBTROPSKA)
        if (light in 4..7 && humidity in 3..7) tipKlime.add(KlimatskiTip.UMJERENA)
        if (light in 7..9 && humidity in 1..2) tipKlime.add(KlimatskiTip.SUHA)
        if (light in 0..5 && humidity in 3..7) tipKlime.add(KlimatskiTip.PLANINSKA)
        return tipKlime
    }

    private fun odrediTipZemljista(tekstura: Int): List<Zemljiste> {
        val tipZemljista = mutableListOf<Zemljiste>()
        if (tekstura == 9) tipZemljista.add(Zemljiste.SLJUNKOVITO)
        if (tekstura == 10) tipZemljista.add(Zemljiste.KRECNJACKO)
        if (tekstura in 1..2) tipZemljista.add(Zemljiste.GLINENO)
        if (tekstura in 3..4) tipZemljista.add(Zemljiste.PJESKOVITO)
        if (tekstura in 5..6) tipZemljista.add(Zemljiste.ILOVACA)
        if (tekstura in 7..8) tipZemljista.add(Zemljiste.CRNICA)
        return tipZemljista
    }

    suspend fun fixData(biljka: Biljka): Biljka{
        try{
            val latinName = extractLatinName(biljka.naziv)
            val plantResponse = trefleApi.pretraziBiljke(latinName, apiKey)
            if (plantResponse.plant.image_url.isNotEmpty()){
                val plantDetails = plantResponse.plant
                if (biljka.family != plantDetails.family.name){
                    biljka.family = plantDetails.family.name
                }else {
                    Log.e("TrefleDAO","porodica: " + plantDetails.family.name)
                }

                if (!plantDetails.mainSpecies.edible!! && plantDetails.mainSpecies.edible != null){
                    biljka.jela = emptyList()
                    biljka.medicinskoUpozorenje = biljka.medicinskoUpozorenje?.let {
                        if (!it.contains("NIJE JESTIVO")) "$it NIJE JESTIVO" else it
                    } ?: "NIJE JESTIVO"
                }
                if (plantDetails.mainSpecies.specifications.toxicity?.firstOrNull() != "none" && plantDetails.mainSpecies.specifications.toxicity != null) {
                    biljka.medicinskoUpozorenje = biljka.medicinskoUpozorenje?.let {
                        if (!it.contains("TOKSIČNO")) "$it TOKSIČNO" else it
                    } ?: "TOKSIČNO"
                }
                if (plantDetails.mainSpecies.growth.soilTexture != null){
                    val noviZemljisniTipovi = odrediTipZemljista(plantDetails.mainSpecies.growth.soilTexture?:0)
                    biljka.zemljisniTipovi = noviZemljisniTipovi.toMutableList()
                }
                if (plantDetails.mainSpecies.growth.light != null && plantDetails.mainSpecies.growth.atmosphericHumidity != null){
                    val noviKlimatskiTip = odrediKlimatskiTip(
                        plantDetails.mainSpecies.growth.light ?: 0,
                        plantDetails.mainSpecies.growth.atmosphericHumidity?: 0)
                    biljka.klimatskiTipovi = noviKlimatskiTip.toMutableList()
                }
            }
            return biljka
        } catch (e: Exception){
            Log.e("TrefleDAO klasa", "Error: ${e.message}")
            return biljka
        }
    }

    suspend fun getPlantsWithFlowerColor(flowerColor: String, substr: String): List<Biljka> {
        return try {
            val biljke = mutableListOf<Biljka>()
            var stranica = 1
            try{
                while (true) {
                    val plantResponse =
                        trefleApi.getPlantsByFlowerColor(flowerColor, apiKey, stranica)
                    stranica += 1

                    for (plant in plantResponse.plants) {
                        var naziv: String = plant.common_name + "(${plant.scientific_name})"
                        if (naziv.contains(substr, ignoreCase = true)) {
                            val plantDetail = trefleApi.pretraziBiljke(plant.slug, apiKey)
                            if (plantDetail.plant.mainSpecies.flower.color != null){
                                biljke.add(
                                    Biljka(
                                        naziv = "${plantDetail.plant.common_name} (${plantDetail.plant.scientific_name})",
                                        family = plantDetail.plant.family.name,
                                        medicinskoUpozorenje = "",
                                        medicinskeKoristi = emptyList(),
                                        profilOkusa = ProfilOkusaBiljke.AROMATICNO,
                                        jela = emptyList(),
                                        klimatskiTipovi = odrediKlimatskiTip(
                                            plantDetail.plant.mainSpecies.growth.light ?: 0,
                                            plantDetail.plant.mainSpecies.growth.atmosphericHumidity
                                                ?: 0
                                        ),
                                        zemljisniTipovi = odrediTipZemljista(
                                            plantDetail.plant.mainSpecies.growth.soilTexture ?: 0
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }catch (_: Exception){ }
            biljke
        } catch (_: Exception) {
            emptyList()
        }
    }
}
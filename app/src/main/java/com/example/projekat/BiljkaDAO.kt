package com.example.projekat

import android.graphics.Bitmap
import android.util.Log
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Dao
interface BiljkaDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBiljka(biljka: Biljka): Long


    @Transaction
    suspend fun fixOfflineBiljka(): Int {
        val offlineBiljke = getAllBiljkas()
        var updatedCount = 0
        val novaListaBiljaka: MutableList<Biljka> = mutableListOf()
        val trefleDAO = TrefleDAO()
        for (biljka in offlineBiljke) {
            if (!biljka.onlineChecked) {
                try {
                    val original = withContext(Dispatchers.IO) {
                        trefleDAO.fixData(biljka)
                    }
                    if (original != biljka) {
                        updatedCount++
                    }
                    novaListaBiljaka.add(original)
                } catch (e: Exception) {
                    Log.e("fixOfflineBiljka", "Error: ${e.message}")
                    novaListaBiljaka.add(biljka)
                }
            } else {
                novaListaBiljaka.add(biljka)
            }
        }

        clearBiljke()
        insertAll(novaListaBiljaka)
        return updatedCount
    }

    @Query("SELECT * FROM Biljka")
    suspend fun getAllBiljkas(): List<Biljka>

    @Query("DELETE FROM Biljka")
    fun clearBiljke()

    @Query("DELETE FROM BiljkaBitmap")
    fun clearBiljkeBitmap()

    @Transaction
    fun clearData() {
        clearBiljke()
        clearBiljkeBitmap()
    }

    @Query("SELECT COUNT(*) FROM Biljka")
    suspend fun getBiljkaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(biljke: List<Biljka>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBiljkaBitmap(biljkaBitmap: BiljkaBitmap): Long

    @Transaction
    suspend fun addImage(idBiljke: Long?, bitmap: Bitmap): Boolean {
        //provjera da li vec postoji biljka
        val biljkaExists = existsById(idBiljke) == 1
        Log.d("BiljkaDAO", "Biljka postoji: $biljkaExists")
        if (!biljkaExists) {
            Log.d("BiljkaDAO", "Plant does not exist with id: $idBiljke")
            return false
        }

        //provjera da li vec postoji slika
        val existingBitmap = getBitmapById(idBiljke)
        Log.d("BiljkaDAO", "Postojeca slika: $existingBitmap")
        if (existingBitmap != null) {
            Log.d("BiljkaDAO", "Slika vec postoji: $idBiljke")
            return false
        }

        // Add the image
        val bitmapConverter = BitmapConverter()
        val biljkaBitmap = BiljkaBitmap(idBiljke = idBiljke, bitmap = bitmapConverter.fromBitmap(bitmap))
        val result = insertBiljkaBitmap(biljkaBitmap)
        Log.d("BiljkaDAO", "Umetnuta slika s id-em: $result")
        return true
    }

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM Biljka WHERE id = :id) THEN 1 ELSE 0 END")
    suspend fun existsById(id: Long?): Int

    @Query("SELECT CASE WHEN EXISTS (SELECT 1 FROM BiljkaBitmap WHERE idBiljke = :id) THEN 1 ELSE 0 END")
    suspend fun existsBitmapByIdBiljka(id: Long?): Int

    @Query("SELECT bitmap FROM BiljkaBitmap WHERE idBiljke = :idBiljke")
    suspend fun getBitmapById(idBiljke: Long?): Bitmap?
}
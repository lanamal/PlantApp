package com.example.projekat

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TApiService {
    @GET("plants/{slug}")
    suspend fun pretraziBiljke(
        @Path("slug") latinskiNaziv: String,
        @Query("token") token: String
    ): PlantResponse

    @GET("plants")
    suspend fun getPlantsByFlowerColor(
        @Query("filter[flower_color]") flowerColor: String,
        @Query("token") token: String,
        @Query("page") stranice: Int
    ): PlantListResponse
}
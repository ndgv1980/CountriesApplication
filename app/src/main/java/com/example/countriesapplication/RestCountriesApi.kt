package com.example.countriesapplication

import retrofit2.Call
import retrofit2.http.GET

interface RestCountriesApi {
    @GET("all?fields=name,flags")
    fun getAllCountries(): Call<List<CountryResponse>>
}


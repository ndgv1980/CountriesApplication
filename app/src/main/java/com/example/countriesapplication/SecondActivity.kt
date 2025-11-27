package com.example.countriesapplication

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.countriesapplication.databinding.ActivitySecondBinding
import com.squareup.picasso.Picasso
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SecondActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondBinding
    private lateinit var adapter: CountryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar RecyclerView
        binding.rvCountries.layoutManager = LinearLayoutManager(this)

        // Inicializar Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://restcountries.com/v3.1/") // URL base
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = retrofit.create(RestCountriesApi::class.java)

        Log.d("DEBUG_REST", "Iniciando llamada a la API de países")

        // Llamar al servicio REST
        service.getAllCountries().enqueue(object : Callback<List<CountryResponse>> {
            override fun onResponse(
                call: Call<List<CountryResponse>>,
                response: Response<List<CountryResponse>>
            ) {
                Log.d("DEBUG_REST", "Código de respuesta: ${response.code()}")

                if (response.isSuccessful) {
                    val allCountries = response.body()
                    Log.d("DEBUG_REST", "Cantidad de países recibidos: ${allCountries?.size}")
                    Log.d(
                        "DEBUG_REST",
                        "Primer país recibido: ${allCountries?.firstOrNull()?.name?.common}"
                    )

                    // Filtrar solo los países que nos interesan
                    val filtered = allCountries?.filter {
                        it.name.common in listOf("Guatemala", "El Salvador", "Honduras", "Uruguay")
                    }?.map {
                        Country(it.name.common, it.flags.png)
                    } ?: emptyList()

                    Log.d("DEBUG_REST", "Cantidad de países filtrados: ${filtered.size}")
                    filtered.forEach { Log.d("DEBUG_REST", "País filtrado: ${it.name}") }

                    // Asignar adapter al RecyclerView
                    adapter = CountryAdapter(filtered)
                    binding.rvCountries.adapter = adapter
                } else {
                    Log.e("DEBUG_REST", "Error en la respuesta: ${response.errorBody()?.string()}")
                    Toast.makeText(
                        this@SecondActivity,
                        "Error al cargar datos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<List<CountryResponse>>, t: Throwable) {
                Log.e("DEBUG_REST", "Fallo en la llamada a la API", t)
                Toast.makeText(this@SecondActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

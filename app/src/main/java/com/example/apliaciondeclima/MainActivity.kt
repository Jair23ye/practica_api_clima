package com.example.apliaciondeclima

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etCity       = findViewById<EditText>(R.id.etCity)
        val btnSearch    = findViewById<Button>(R.id.btnSearch)
        val progressBar  = findViewById<ProgressBar>(R.id.progressBar)
        val cardResult   = findViewById<LinearLayout>(R.id.cardResult)
        val layoutResults= findViewById<LinearLayout>(R.id.layoutResults)
        val tvCityName   = findViewById<TextView>(R.id.tvCityName)
        val tvTemp       = findViewById<TextView>(R.id.tvTemp)
        val tvDesc       = findViewById<TextView>(R.id.tvDescription)
        val tvHumidity   = findViewById<TextView>(R.id.tvHumidity)
        val tvWind       = findViewById<TextView>(R.id.tvWind)
        val tvError      = findViewById<TextView>(R.id.tvError)

        // Buscar al presionar Enter en el teclado
        etCity.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                buscarCiudad(etCity, progressBar, layoutResults, cardResult,
                    tvCityName, tvTemp, tvDesc, tvHumidity, tvWind, tvError)
                true
            } else false
        }

        btnSearch.setOnClickListener {
            buscarCiudad(etCity, progressBar, layoutResults, cardResult,
                tvCityName, tvTemp, tvDesc, tvHumidity, tvWind, tvError)
        }

        // Cargar Tuxtla por defecto al abrir
        fetchWeather(16.7521, -93.1152, "Tuxtla Gutiérrez, Chiapas 🇲🇽",
            progressBar, cardResult, tvCityName, tvTemp, tvDesc, tvHumidity, tvWind, tvError)
    }

    private fun buscarCiudad(
        etCity: EditText,
        progressBar: ProgressBar,
        layoutResults: LinearLayout,
        cardResult: LinearLayout,
        tvCityName: TextView,
        tvTemp: TextView,
        tvDesc: TextView,
        tvHumidity: TextView,
        tvWind: TextView,
        tvError: TextView
    ) {
        val query = etCity.text.toString().trim()
        if (query.isEmpty()) {
            Toast.makeText(this, "Escribe una ciudad", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility  = View.VISIBLE
        layoutResults.visibility = View.GONE
        cardResult.visibility   = View.GONE
        tvError.visibility      = View.GONE

        lifecycleScope.launch {
            try {
                val geoResponse = RetrofitClient.geoApi.searchCity(query)
                progressBar.visibility = View.GONE

                val results = geoResponse.body()?.results
                if (!results.isNullOrEmpty()) {

                    // Si solo hay un resultado, cargar directo
                    if (results.size == 1) {
                        val city = results[0]
                        val label = "${city.name}, ${city.admin1 ?: ""} ${city.country}"
                        fetchWeather(city.latitude, city.longitude, label,
                            progressBar, cardResult, tvCityName, tvTemp, tvDesc,
                            tvHumidity, tvWind, tvError)
                        return@launch
                    }

                    // Mostrar lista de resultados para elegir
                    layoutResults.removeAllViews()
                    layoutResults.visibility = View.VISIBLE

                    for (city in results) {
                        val label = "${city.name}, ${city.admin1 ?: ""} ${city.country}"
                        val btn = TextView(this@MainActivity).apply {
                            text = "📍 $label"
                            textSize = 14f
                            setPadding(32, 24, 32, 24)
                            isClickable = true
                            isFocusable = true
                            setBackgroundResource(android.R.drawable.list_selector_background)
                        }
                        // Línea separadora
                        val divider = View(this@MainActivity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, 1)
                            setBackgroundColor(0xFFEEEEEE.toInt())
                        }
                        btn.setOnClickListener {
                            layoutResults.visibility = View.GONE
                            etCity.setText(city.name)
                            fetchWeather(city.latitude, city.longitude, label,
                                progressBar, cardResult, tvCityName, tvTemp, tvDesc,
                                tvHumidity, tvWind, tvError)
                        }
                        layoutResults.addView(btn)
                        layoutResults.addView(divider)
                    }

                } else {
                    tvError.text       = "❌ Ciudad no encontrada."
                    tvError.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvError.text       = "⚠️ Error: ${e.message}"
                tvError.visibility = View.VISIBLE
            }
        }
    }

    private fun fetchWeather(
        lat: Double,
        lon: Double,
        cityLabel: String,
        progressBar: ProgressBar,
        cardResult: LinearLayout,
        tvCityName: TextView,
        tvTemp: TextView,
        tvDesc: TextView,
        tvHumidity: TextView,
        tvWind: TextView,
        tvError: TextView
    ) {
        progressBar.visibility = View.VISIBLE
        cardResult.visibility  = View.GONE
        tvError.visibility     = View.GONE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getWeather(
                    lat      = lat,
                    lon      = lon,
                    current  = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
                    timezone = "auto"
                )
                progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!.current
                    tvCityName.text = cityLabel
                    tvTemp.text     = "${data.temperature_2m.toInt()}°C"
                    tvDesc.text     = getWeatherDescription(data.weather_code)
                    tvHumidity.text = "💧 Humedad: ${data.relative_humidity_2m}%"
                    tvWind.text     = "💨 Viento: ${data.wind_speed_10m} km/h"
                    cardResult.visibility = View.VISIBLE
                } else {
                    tvError.text       = "❌ Error al obtener datos."
                    tvError.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                tvError.text       = "⚠️ Error: ${e.message}"
                tvError.visibility = View.VISIBLE
            }
        }
    }

    private fun getWeatherDescription(code: Int): String {
        return when (code) {
            0          -> "☀️ Despejado"
            1, 2, 3    -> "⛅ Parcialmente nublado"
            45, 48     -> "🌫️ Neblina"
            51, 53, 55 -> "🌦️ Llovizna"
            61, 63, 65 -> "🌧️ Lluvia"
            71, 73, 75 -> "❄️ Nieve"
            80, 81, 82 -> "🌧️ Chubascos"
            95         -> "⛈️ Tormenta eléctrica"
            96, 99     -> "⛈️ Tormenta con granizo"
            else       -> "🌡️ Sin datos"
        }
    }
}
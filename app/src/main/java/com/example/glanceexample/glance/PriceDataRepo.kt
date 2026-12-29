package com.example.glanceexample.glance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random
import android.content.Context
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.*

data class PriceData(
    val ticker: String = "GOOGL",
    val price: Float = 0f,
    val change: Float = 0f
)

object PriceDataRepo {

    private val _priceData = MutableStateFlow(PriceData())
    val priceData = _priceData.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default)
    private var updateJob: Job? = null

    fun updatePrice() {
        val oldPrice = _priceData.value.price
        val newPrice = Random.nextInt(20, 35) + Random.nextFloat()

        val change = if (oldPrice != 0f) {
            (newPrice - oldPrice) / oldPrice * 100
        } else {
            0f
        }
            _priceData.value = PriceData(
                ticker = "GOOGL",
                price = newPrice,
                change = change
            )
        }

        fun startUpdates(context: Context) {
            if (updateJob?.isActive == true) return

            val appContext = context.applicationContext

            updateJob = scope.launch {
                while (isActive) {
                    delay(10_000)
                    updatePrice()
                    StockAppWidget().updateAll(appContext)
                }
            }
        }

        fun stopUpdates() {
            updateJob?.cancel()
            updateJob = null
        }


    }
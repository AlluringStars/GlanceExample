package com.example.glanceexample.glance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class PriceData(
    val ticker: String = "GOOGL",
    val price: Float = 0f,
    val change: Float = 0f
)

object PriceDataRepo {

    private val _priceData = MutableStateFlow(PriceData())
    val priceData = _priceData.asStateFlow()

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
}
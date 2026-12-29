package com.example.glanceexample.glance

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.text.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class StockAppWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent {
            GlanceContent()
        }
    }

    @Composable
    fun GlanceContent() {
        val priceData by PriceDataRepo.priceData.collectAsState()

        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            Text(text = priceData.ticker)
            Text(text = priceData.price.toString())
        }
    }
}
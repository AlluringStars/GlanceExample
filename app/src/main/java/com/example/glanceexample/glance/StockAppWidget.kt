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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceTheme
import androidx.glance.background
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import java.util.Locale

class StockAppWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        if (PriceDataRepo.priceData.value.price == 0f) {
            PriceDataRepo.updatePrice()
        }

        PriceDataRepo.startUpdates(context)

        provideContent {
            GlanceTheme {
                GlanceContent()
            }
        }
    }

    @Composable
    fun GlanceContent() {
        val priceData by PriceDataRepo.priceData.collectAsState()

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .padding(8.dp)
        ) {
            StockDisplay(priceData)
        }
    }

    @Composable
    fun StockDisplay(data: PriceData) {

        val changeColor = if (data.change >= 0f) {
            GlanceTheme.colors.primary
        } else {
            GlanceTheme.colors.error
        }

        Column {
            Text(
                text = data.ticker,
                style = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.onSurface
                )
            )

            Text(
                text = String.format(Locale.US, "\$%.2f", data.price),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlanceTheme.colors.onSurface
                )
            )

            Text(
                text = String.format(Locale.US, "%+.2f%%", data.change),
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = changeColor
                )
            )
        }
    }

}
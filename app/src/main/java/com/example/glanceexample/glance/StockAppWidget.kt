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
import androidx.compose.ui.unit.DpSize
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import com.example.glanceexample.R
import androidx.glance.action.clickable
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.updateAll

class StockAppWidget : GlanceAppWidget() {

    companion object {
        private val smallMode = DpSize(100.dp, 80.dp)
        private val mediumMode = DpSize(120.dp, 120.dp)
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(smallMode, mediumMode)
    )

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
        val size = LocalSize.current

        when (size) {
            mediumMode -> Medium(priceData)
            else -> Small(priceData)
        }
    }

    @Composable
    private fun StockDisplay(data: PriceData) {
        val color = if (data.change >= 0f) {
            GlanceTheme.colors.primary
        } else {
            GlanceTheme.colors.error
        }

        val textStyle = TextStyle(
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = data.ticker,
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            text = String.format(Locale.getDefault(), "%.2f", data.price),
            style = textStyle
        )

        Text(
            text = String.format(Locale.getDefault(), "%.2f %%", data.change),
            style = textStyle
        )
    }

    @Composable
    private fun Small(data: PriceData) {
        Column(
            modifier = GlanceModifier
                .clickable(actionRunCallback<RefreshPriceAction>())
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .padding(8.dp)
        ) {
            StockDisplay(data)
        }
    }

    @Composable
    private fun Medium(data: PriceData) {
        Column(
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            modifier = GlanceModifier
                .clickable(actionRunCallback<RefreshPriceAction>())
                .fillMaxSize()
                .cornerRadius(15.dp)
                .background(GlanceTheme.colors.background)
                .padding(8.dp)
        ) {
            StockDisplay(data)

            Image(
                provider = ImageProvider(
                    if (data.change > 0) {
                        R.drawable.up_arrow
                    } else {
                        R.drawable.down_arrow
                    }
                ),
                contentDescription = "Arrow Image",
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(20.dp)
            )
        }
    }

}

class RefreshPriceAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        PriceDataRepo.updatePrice()
        StockAppWidget().updateAll(context)
    }
}
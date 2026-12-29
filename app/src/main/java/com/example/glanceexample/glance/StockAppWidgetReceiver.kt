package com.example.glanceexample.glance

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class StockAppWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = StockAppWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        PriceDataRepo.updatePrice()
        PriceDataRepo.startUpdates(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        PriceDataRepo.stopUpdates()
    }

}
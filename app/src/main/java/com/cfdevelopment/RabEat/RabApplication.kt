package com.cfdevelopment.RabEat

import android.app.Application
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

class RabApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // inicializa revenuecat solo si hay clave configurada
        if (BuildConfig.REVENUECAT_API_KEY.isNotBlank()) {
            Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.INFO
            Purchases.configure(
                PurchasesConfiguration.Builder(this, BuildConfig.REVENUECAT_API_KEY).build()
            )
        }
    }
}
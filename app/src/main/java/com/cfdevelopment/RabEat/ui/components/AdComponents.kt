package com.cfdevelopment.RabEat.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdmobBanner() {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp), // Un poco de margen abajo
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                // ID DE PRUEBA DE GOOGLE PARA BANNERS.
                // CAMBIALO POR TU ID REAL CUANDO PUBLIQUES LA APP.
                adUnitId = "ca-app-pub-3940256099942544/6300978111"
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
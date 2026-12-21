package com.cfdevelopment.RabEat.ui.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.PurchaseCallback
import com.revenuecat.purchases.models.StoreTransaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PaywallViewModel : ViewModel() {

    private val _offerings = MutableStateFlow<List<Package>>(emptyList())
    val offerings: StateFlow<List<Package>> = _offerings.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        fetchOfferings()
    }

    private fun fetchOfferings() {
        _isLoading.value = true
        Purchases.sharedInstance.getOfferingsWith(
            onError = { error ->
                _isLoading.value = false
                _errorMessage.value = "Error al cargar planes: ${error.message}"
                Log.e("PaywallViewModel", "Error fetching offerings: ${error.message}")
            },
            onSuccess = { offerings ->
                _isLoading.value = false
                val currentOffering = offerings.current
                if (currentOffering != null) {
                    _offerings.value = currentOffering.availablePackages
                } else {
                    _errorMessage.value = "No hay planes disponibles en este momento."
                }
            }
        )
    }

    fun purchasePackage(activity: Activity, packageToPurchase: Package, onSuccess: () -> Unit) {
        _isLoading.value = true
        val purchaseParams = PurchaseParams.Builder(activity, packageToPurchase).build()
        Purchases.sharedInstance.purchase(
            purchaseParams,
            object : PurchaseCallback {
                override fun onCompleted(storeTransaction: StoreTransaction, customerInfo: CustomerInfo) {
                    _isLoading.value = false
                    // CORREGIDO: "pro_acces" (coincide con tu RevenueCat)
                    if (customerInfo.entitlements["pro_acces"]?.isActive == true) {
                        onSuccess()
                    } else {
                        _errorMessage.value = "La compra se completó pero el estado Premium no se activó."
                    }
                }

                override fun onError(error: PurchasesError, userCancelled: Boolean) {
                    _isLoading.value = false
                    if (!userCancelled) {
                        _errorMessage.value = error.message
                    }
                }
            }
        )
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
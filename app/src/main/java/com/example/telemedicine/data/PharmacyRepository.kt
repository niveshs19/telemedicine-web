package com.example.telemedicine.data

import androidx.compose.runtime.mutableStateListOf
import com.example.telemedicine.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

data class PharmacyOrder(
    val id: String,
    @com.google.gson.annotations.SerializedName("patient_name") val patientName: String,
    val medicines: String,
    val status: String = "Pending"
)

object PharmacyRepository {
    val pendingOrders = mutableStateListOf<PharmacyOrder>()

    suspend fun fetchOrders() {
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.getPharmacyOrders()
                if (response.isSuccessful) {
                    val orders = response.body() ?: emptyList()
                    withContext(Dispatchers.Main) {
                        pendingOrders.clear()
                        pendingOrders.addAll(orders)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun addOrder(payload: PharmacyOrderPayload): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.submitPharmacyOrder(payload)
                if (response.isSuccessful) {
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) { fetchOrders() }
                    true
                } else false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun confirmOrder(orderId: String) {
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.confirmPharmacyOrder(ConfirmStockRequest(orderId))
                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        val idx = pendingOrders.indexOfFirst { it.id == orderId }
                        if (idx != -1) pendingOrders[idx] = pendingOrders[idx].copy(status = "Confirmed")
                    }
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) { fetchOrders() }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun rejectOrder(orderId: String) {
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.rejectPharmacyOrder(ConfirmStockRequest(orderId))
                if (response.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        val idx = pendingOrders.indexOfFirst { it.id == orderId }
                        if (idx != -1) pendingOrders[idx] = pendingOrders[idx].copy(status = "Rejected")
                    }
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) { fetchOrders() }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val inventory = mutableStateListOf<MedicineItem>()

    suspend fun fetchInventory() {
        withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.getInventory()
                if (response.isSuccessful) {
                    val items = response.body() ?: emptyList()
                    withContext(Dispatchers.Main) {
                        inventory.clear()
                        inventory.addAll(items)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun updateStock(item: MedicineItem): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.addMedicine(item)
                if (response.isSuccessful) {
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) { fetchInventory() }
                    true
                } else false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    suspend fun generateBill(request: GenerateBillRequest): Pair<Boolean, String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = ApiClient.apiService.generateBill(request)
                if (response.isSuccessful) {
                    val billId = response.body()?.id
                    if (billId != null) {
                        // Send email asynchronously without blocking the UI
                        kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                            try {
                                ApiClient.apiService.sendBillEmail(mapOf("bill_id" to billId))
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                    // Optimistically remove from UI to avoid flickering
                    pendingOrders.removeAll { it.id == request.orderId }
                    
                    // Run fetches asynchronously so UI doesn't block!
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) {
                        fetchOrders()
                        fetchInventory()
                    }
                    Pair(true, "Bill Generated Successfully")
                } else {
                    val errBody = response.errorBody()?.string() ?: "Failed to generate bill."
                    Pair(false, errBody)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Pair(false, "Network error: ${e.message}")
            }
        }
    }
}

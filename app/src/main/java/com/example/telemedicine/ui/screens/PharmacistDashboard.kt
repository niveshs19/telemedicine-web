package com.example.telemedicine.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.PharmacyRepository
import kotlinx.coroutines.launch

@Composable
fun PharmacistDashboard(onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Orders", "Inventory", "Billing")

    Column(modifier = Modifier.fillMaxSize()) {
        // Header with Pharmacist Info in Horizontal Layout
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalPharmacy, contentDescription = null, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    // Name and ID now in Horizontal Row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("City Central Pharmacy", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("| ID: PH78921", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                    }
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> OrderList()
            1 -> InventoryManagement()
            2 -> BillingPortal()
        }
    }
}

@Composable
fun OrderList() {
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        PharmacyRepository.fetchOrders()
    }
    val orders = PharmacyRepository.pendingOrders

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No pending orders", color = Color.Gray)
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(orders) { order ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Order ID: ${order.id}", fontWeight = FontWeight.Bold)
                            Text("Patient: ${order.patientName}", fontSize = 14.sp)
                            Text("Meds: ${order.medicines}", fontSize = 14.sp, color = MaterialTheme.colorScheme.secondary)
                            
                            val statusColor = when (order.status) {
                                "Confirmed" -> Color(0xFF166534)
                                "Rejected" -> Color(0xFF991B1B)
                                else -> Color(0xFF854D0E)
                            }
                            Text("Status: ${order.status}", fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Bold)
                        }
                        
                        if (order.status == "Pending") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { 
                                        coroutineScope.launch {
                                            PharmacyRepository.rejectOrder(order.id) 
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Reject", color = Color.White)
                                }
                                Button(
                                    onClick = { 
                                        coroutineScope.launch {
                                            PharmacyRepository.confirmOrder(order.id) 
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28C76F)),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Confirm")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryManagement() {
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        PharmacyRepository.fetchInventory()
    }
    
    var showDialog by remember { mutableStateOf(false) }
    var medName by remember { mutableStateOf("") }
    var medQty by remember { mutableStateOf("") }
    var medPrice by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add / Restock Medicine") },
            text = {
                Column {
                    OutlinedTextField(value = medName, onValueChange = { medName = it }, label = { Text("Name") })
                    OutlinedTextField(value = medQty, onValueChange = { medQty = it }, label = { Text("Quantity") })
                    OutlinedTextField(value = medPrice, onValueChange = { medPrice = it }, label = { Text("Price ($)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qty = medQty.toIntOrNull() ?: 0
                    val price = medPrice.toDoubleOrNull() ?: 0.0
                    if (medName.isNotBlank() && qty > 0) {
                        coroutineScope.launch {
                            PharmacyRepository.updateStock(com.example.telemedicine.data.MedicineItem(name = medName, quantity = qty, price = price))
                            showDialog = false
                            medName = ""
                            medQty = ""
                            medPrice = ""
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = Color(0xFF29B6F6)) {
                Text("+", fontSize = 24.sp, color = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Inventory Stock", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            val inventory = PharmacyRepository.inventory
            if (inventory.isEmpty()) {
                Text("No items in stock", color = Color.Gray)
            } else {
                LazyColumn {
                    items(inventory) { item ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(item.name, fontWeight = FontWeight.Bold)
                                    Text("Qty: ${item.quantity}", color = if (item.quantity == 0) Color.Red else Color.Black)
                                }
                                Text("$${String.format("%.2f", item.price)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingPortal() {
    val coroutineScope = rememberCoroutineScope()
    var selectedOrder by remember { mutableStateOf<com.example.telemedicine.data.PharmacyOrder?>(null) }
    val confirmedOrders = PharmacyRepository.pendingOrders.filter { it.status == "Confirmed" }
    val inventory = PharmacyRepository.inventory
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        PharmacyRepository.fetchInventory()
    }

    if (selectedOrder == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Select Confirmed Order to Bill", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            if (confirmedOrders.isEmpty()) {
                Text("No confirmed orders awaiting billing.", color = Color.Gray)
            } else {
                LazyColumn {
                    items(confirmedOrders) { order ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            onClick = { selectedOrder = order }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Patient: ${order.patientName}", fontWeight = FontWeight.Bold)
                                Text("Requested: ${order.medicines}", fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Click to select ->", color = Color(0xFF29B6F6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    } else {
        val order = selectedOrder!!
        val dispenseCache = remember { mutableStateMapOf<String, Int>() }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Billing: ${order.patientName}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = { selectedOrder = null }) { Text("Back") }
            }
            Text("Requested: ${order.medicines}", fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Select items to dispense:", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(inventory) { item ->
                    val currentQty = dispenseCache[item.id] ?: 0
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text("Stock: ${item.quantity} | $${item.price}", fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (currentQty > 0) dispenseCache[item.id] = currentQty - 1 }) { Text("-", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                            Text(currentQty.toString(), modifier = Modifier.padding(horizontal = 8.dp), fontSize = 18.sp)
                            IconButton(onClick = { if (currentQty < item.quantity) dispenseCache[item.id] = currentQty + 1 }) { Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
            
            val total = inventory.sumOf { (dispenseCache[it.id] ?: 0) * it.price }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("Total: $${String.format("%.2f", total)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = {
                    val billItems = inventory.filter { (dispenseCache[it.id] ?: 0) > 0 }.map { 
                        com.example.telemedicine.data.BillItem(it.id, it.name, dispenseCache[it.id]!!, it.price)
                    }
                    if (billItems.isEmpty()) {
                        android.widget.Toast.makeText(context, "Add at least one item", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        coroutineScope.launch {
                            val req = com.example.telemedicine.data.GenerateBillRequest(order.id, billItems)
                            val res = PharmacyRepository.generateBill(req)
                            android.widget.Toast.makeText(context, res.second, android.widget.Toast.LENGTH_LONG).show()
                            if (res.first) selectedOrder = null
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28C76F))
            ) {
                Text("Finalize & Generate Bill", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

package com.example.telemedicine

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayout

class PharmacistDashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pharmacist_dashboard)

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val llOrders = findViewById<LinearLayout>(R.id.llOrders)
        val llInventory = findViewById<LinearLayout>(R.id.llInventory)
        val llBilling = findViewById<LinearLayout>(R.id.llBilling)

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        llOrders.visibility = View.VISIBLE
                        llInventory.visibility = View.GONE
                        llBilling.visibility = View.GONE
                    }
                    1 -> {
                        llOrders.visibility = View.GONE
                        llInventory.visibility = View.VISIBLE
                        llBilling.visibility = View.GONE
                    }
                    2 -> {
                        llOrders.visibility = View.GONE
                        llInventory.visibility = View.GONE
                        llBilling.visibility = View.VISIBLE
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
}

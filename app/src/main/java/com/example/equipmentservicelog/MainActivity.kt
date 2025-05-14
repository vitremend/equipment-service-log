package com.example.equipmentservicelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.equipmentservicelog.data.RequestRepository
import com.example.equipmentservicelog.ui.screens.RequestDetailScreen
import com.example.equipmentservicelog.ui.screens.RequestFormScreen
import com.example.equipmentservicelog.ui.screens.RequestListScreen
import com.example.equipmentservicelog.ui.theme.EquipmentServiceLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EquipmentServiceLogTheme {
                val requests by RequestRepository.requests.collectAsState()
                var currentScreen by remember { mutableStateOf("list") }
                var selectedRequestId by remember { mutableStateOf<Long?>(null) }

                when (currentScreen) {
                    "list" -> RequestListScreen(
                        requests = requests,
                        onRequestClick = { id ->
                            selectedRequestId = id
                            currentScreen = "detail"
                        },
                        onCreateClick = { currentScreen = "form" }
                    )
                    "detail" -> RequestDetailScreen(
                        request = selectedRequestId?.let { RequestRepository.getRequestById(it) },
                        onBackClick = { currentScreen = "list" }
                    )
                    "form" -> RequestFormScreen(
                        onBackClick = { currentScreen = "list" }
                    )
                }
            }
        }
    }
}

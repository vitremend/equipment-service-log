package com.example.equipmentservicelog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.equipmentservicelog.data.AppDatabase
import com.example.equipmentservicelog.data.RoomRequestRepository
import com.example.equipmentservicelog.data.SettingsDataStore
import com.example.equipmentservicelog.ui.screens.AppNavigation
import com.example.equipmentservicelog.ui.theme.EquipmentServiceLogTheme
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(applicationContext)
        val repository = RoomRequestRepository(db.requestDao())
        val settings = SettingsDataStore(applicationContext)

        setContent {
            EquipmentServiceLogTheme {
                val vm: RequestsViewModel = viewModel(
                    factory = RequestsViewModel.factory(repository, settings)
                )
                AppNavigation(viewModel = vm)
            }
        }
    }
}

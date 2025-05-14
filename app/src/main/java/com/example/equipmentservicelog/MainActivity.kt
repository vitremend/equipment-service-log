package com.example.equipmentservicelog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.equipmentservicelog.data.RequestRepository
import com.example.equipmentservicelog.ui.screens.*
import com.example.equipmentservicelog.ui.theme.EquipmentServiceLogTheme
class MainActivity : ComponentActivity() { override fun onCreate(b: Bundle?) { super.onCreate(b); setContent { EquipmentServiceLogTheme { val list by RequestRepository.requests.collectAsState(); var scr by remember { mutableStateOf("list") }; var sel by remember { mutableStateOf<Long?>(null) }; when(scr) { "list" -> RequestListScreen(list, { sel=it; scr="detail" }, { sel=null; scr="form" }); "detail" -> RequestDetailScreen(sel?.let { RequestRepository.getRequestById(it) }, { id -> sel=id; scr="form" }, { scr="list" }); "form" -> RequestFormScreen(sel?.let { RequestRepository.getRequestById(it) }, { scr="list" }) } } } } }

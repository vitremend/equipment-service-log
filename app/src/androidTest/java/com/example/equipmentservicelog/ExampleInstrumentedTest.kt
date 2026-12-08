package com.example.equipmentservicelog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.equipmentservicelog.data.FakeRequestRepository
import com.example.equipmentservicelog.ui.screens.AppNavigation
import com.example.equipmentservicelog.ui.theme.EquipmentServiceLogTheme
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel
import org.junit.Rule
import org.junit.Test

class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainFlow_listOpensAndNavigatesToForm() {
        val vm = RequestsViewModel(FakeRequestRepository())
        composeTestRule.setContent {
            EquipmentServiceLogTheme {
                AppNavigation(viewModel = vm)
            }
        }

        composeTestRule.onNodeWithText("TechLog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Журнал заявок").assertIsDisplayed()
        composeTestRule.onNodeWithText("Новая заявка").performClick()
        composeTestRule.onNodeWithText("Новая заявка").assertIsDisplayed()
    }
}

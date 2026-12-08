package com.example.equipmentservicelog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.equipmentservicelog.data.FakeRequestRepository
import com.example.equipmentservicelog.ui.screens.AppNavigation
import com.example.equipmentservicelog.ui.screens.RequestFormScreen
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

    @Test
    fun formRetainsInputAfterSavedStateRestoration() {
        val restoration = StateRestorationTester(composeTestRule)
        val vm = RequestsViewModel(FakeRequestRepository())
        restoration.setContent {
            EquipmentServiceLogTheme {
                RequestFormScreen(editId = null, viewModel = vm, onSaved = {}, onBack = {})
            }
        }
        composeTestRule.onNodeWithText("Название *").performTextInput("Проверка проектора")
        composeTestRule.onNodeWithText("Описание проблемы *").performTextInput("Нет изображения")
        composeTestRule.onNodeWithText("Кабинет *").performTextInput("304")
        restoration.emulateSavedInstanceStateRestore()
        composeTestRule.onNodeWithText("Проверка проектора").assertIsDisplayed()
        composeTestRule.onNodeWithText("Нет изображения").assertIsDisplayed()
        composeTestRule.onNodeWithText("304").assertIsDisplayed()
    }

    @Test
    fun missingDraftCannotBeSavedAsNewRequest() {
        val vm = RequestsViewModel(FakeRequestRepository())
        composeTestRule.setContent {
            EquipmentServiceLogTheme {
                RequestFormScreen(editId = 999, viewModel = vm, onSaved = {}, onBack = {})
            }
        }
        composeTestRule.onNodeWithText("Заявка не найдена").assertIsDisplayed()
        composeTestRule.onNodeWithText("Отправить").assertDoesNotExist()
    }

}

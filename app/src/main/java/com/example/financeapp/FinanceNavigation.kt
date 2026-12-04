@file:Suppress("FunctionNaming")

package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"

@Composable
internal fun FinanceNavigation(repository: TransactionRepository) {
    val navController = rememberNavController()
    val factory = viewModelFactory {
        initializer { HistoryViewModel(repository) }
        initializer { EditorViewModel(repository) }
    }
    NavHost(navController = navController, startDestination = HISTORY_ROUTE) {
        composable(HISTORY_ROUTE) {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            val historyState by historyViewModel.state.collectAsStateWithLifecycle()
            HistoryScreen(
                state = historyState,
                onIntent = historyViewModel::onIntent,
                onOpenEditor = {
                    navController.navigate(EDITOR_ROUTE) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(EDITOR_ROUTE) {
            val editorViewModel: EditorViewModel = viewModel(factory = factory)
            val editorState by editorViewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(editorState.status) {
                if (editorState.status == EditorStatus.SAVED) {
                    navController.popBackStack()
                }
            }
            EditorScreen(
                state = editorState,
                onIntent = editorViewModel::onIntent,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

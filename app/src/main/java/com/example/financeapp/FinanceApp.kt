package com.example.financeapp

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY_ROUTE = "history"
private const val EDITOR_ROUTE = "editor"

class FinanceApp : Application() {
    val repository: TransactionRepository by lazy {
        val database = TransactionDatabase.open(this)
        RoomTransactionRepository(database.transactionDao())
    }
}

fun Context.financeRepository(): TransactionRepository {
    val app = applicationContext
    return if (app is FinanceApp) {
        app.repository
    } else {
        RoomTransactionRepository(TransactionDatabase.open(app).transactionDao())
    }
}

@Composable
@Suppress("FunctionNaming")
fun FinanceAppContent(repository: TransactionRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HISTORY_ROUTE,
    ) {
        composable(HISTORY_ROUTE) {
            val historyViewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModel.factory(repository),
            )
            val state by historyViewModel.state.collectAsStateWithLifecycle()

            HistoryScreen(
                state = state,
                onIntent = historyViewModel::onIntent,
                onAddClick = {
                    navController.navigate(EDITOR_ROUTE) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(EDITOR_ROUTE) {
            val editorViewModel: EditorViewModel = viewModel(
                factory = EditorViewModel.factory(repository),
            )
            val state by editorViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(state.status) {
                if (state.status == EditorStatus.Saved) {
                    navController.popBackStack()
                }
            }

            EditorScreen(
                state = state,
                onIntent = editorViewModel::onIntent,
            )
        }
    }
}

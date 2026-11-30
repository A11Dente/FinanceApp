package com.example.financeapp.legacy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.example.financeapp.FinanceAppContent
import com.example.financeapp.financeRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = financeRepository()
        setContent {
            MaterialTheme {
                FinanceAppContent(repository = repository)
            }
        }
    }
}

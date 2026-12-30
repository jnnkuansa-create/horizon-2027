package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.VisionDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.VisionRepository
import com.example.ui.HorizonApp
import com.example.ui.VisionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = VisionDatabase.getInstance(applicationContext)
        val preferences = UserPreferencesRepository(applicationContext)
        val repository = VisionRepository(database.visionDao(), preferences)
        val viewModel = ViewModelProvider(
            this,
            VisionViewModel.Factory(repository)
        )[VisionViewModel::class.java]

        setContent {
            HorizonApp(viewModel = viewModel)
        }
    }
}

package com.example.damflix8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.damflix8.ui.navigation.AppDAMFlixMainScreen
import com.example.damflix8.ui.theme.DAMFlix8Theme
import com.example.damflix8.ui.viewmodel.ExplorarViewModel
import com.example.damflix8.ui.viewmodel.ExplorarViewModelFactory
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModel
import com.example.damflix8.ui.viewmodel.FirestorePeliculaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DAMFlixApplication
        val firestoreFactory = FirestorePeliculaViewModelFactory(app.firestoreRepository)
        val explorarFactory = ExplorarViewModelFactory(app.firestoreRepository)

        setContent {
            DAMFlix8Theme {
                val firestoreViewModel: FirestorePeliculaViewModel = viewModel(factory = firestoreFactory)
                val explorarViewModel: ExplorarViewModel = viewModel(factory = explorarFactory)
                AppDAMFlixMainScreen(
                    firestoreViewModel = firestoreViewModel,
                    explorarViewModel = explorarViewModel
                )
            }
        }
    }
}

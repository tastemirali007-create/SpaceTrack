package com.example.spacetrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.spacetrack.ui.NewsViewModel
import com.example.spacetrack.ui.SpaceNavigation
import com.example.spacetrack.ui.theme.SpaceTrackTheme
import com.example.spacetrack.worker.WorkScheduler

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Автоматты фондық жаңарту
        WorkScheduler.scheduleNewsSync(
            applicationContext
        )

        val newsViewModel = ViewModelProvider(this)
            .get(NewsViewModel::class.java)

        setContent {

            SpaceTrackTheme {

                SpaceNavigation(
                    viewModel = newsViewModel
                )
            }
        }
    }
}
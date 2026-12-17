
package com.lifequest.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.lifequest.android.presentation.screens.auth.AuthScreen
import com.lifequest.android.presentation.screens.goal.GoalScreen
import com.lifequest.android.ui.theme.LifeQuestAndroidTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LifeQuestAndroidTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GoalScreen()
                }
            }
        }
    }
}


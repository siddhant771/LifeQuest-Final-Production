
package com.lifequest.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.lifequest.android.data.local.TokenStorage
import com.lifequest.android.presentation.screens.auth.AuthScreen
import com.lifequest.android.presentation.screens.goal.GoalScreen
import com.lifequest.android.ui.theme.LifeQuestAndroidTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenStorage: TokenStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LifeQuestAndroidTheme {

                var isAuthenticated by remember {
                    mutableStateOf(tokenStorage.getToken() != null)
                }

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isAuthenticated) {

                        GoalScreen(
                            onLogout = {
                                tokenStorage.clearToken()
                                isAuthenticated = false
                            }
                        )

                    } else {

                        AuthScreen(
                            onAuthenticated = {
                                isAuthenticated = true
                            }
                        )
                    }
                }
            }
        }
    }
}

package com.tutedude.ecommerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.google.firebase.auth.FirebaseAuth
import com.tutedude.ecommerce.ui.navigation.EcommerceNavGraph
import com.tutedude.ecommerce.ui.navigation.Screen
import com.tutedude.ecommerce.ui.theme.EcommerceAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EcommerceAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
                        Screen.Home.route
                    } else {
                        Screen.Login.route
                    }
                    EcommerceNavGraph(startDestination = startDestination)
                }
            }
        }
    }
}

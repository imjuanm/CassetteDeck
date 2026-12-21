package com.cassettedeck.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cassettedeck.app.ui.library.CassetteLibraryScreen
import com.cassettedeck.app.ui.theme.CassetteDeckTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CassetteDeckTheme {
                CassetteLibraryScreen()
            }
        }
    }
}

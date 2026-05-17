package com.example.apptelefonoelvi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.apptelefonoelvi.ui.contacts.ContactsScreen
import com.example.apptelefonoelvi.ui.theme.AppTelefonoElviTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTelefonoElviTheme {
                ContactsScreen()
            }
        }
    }
}

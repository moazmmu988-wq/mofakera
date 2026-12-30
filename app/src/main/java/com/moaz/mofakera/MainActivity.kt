package com.moaz.mofakera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val store = remember { NotesStore(applicationContext) }
            MofakeraTheme {
                MofakeraApp(store)
            }
        }
    }
}

package com.coolguy.workbench

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.coolguy.workbench.ui.WorkbenchApp
import com.coolguy.workbench.ui.theme.WorkbenchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkbenchTheme {
                WorkbenchApp()
            }
        }
    }
}

package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // THEME SETUP
            MaterialTheme(
                colorScheme = androidx.compose.material3.darkColorScheme(
                    background = Color(0xFF141218), // Dark Android Background
                    surface = Color(0xFF2B2930),    // Card Color
                    primary = Color(0xFFD0BCFF),    // Purple Accent
                    onSurface = Color.White         // Text Color
                )
            ) {
                KinesisMainScreen()
            }
        }
    }
}

@Composable
fun KinesisMainScreen() {
    // 1. STATE: Remembers which tab is selected (0=Home, 1=Monitor, 2=Test, 3=Menu)
    var selectedItem by remember { mutableIntStateOf(0) }

    val items = listOf("Home", "Monitor", "Playground", "More")
    val icons = listOf(
        Icons.Filled.Home,      // Home Icon
        Icons.Filled.Monitor,   // Monitor/Screen Icon
        Icons.Filled.Science,   // Test/flask Icon
        Icons.Filled.Menu       // Hamburger Menu
    )

    // 2. SCAFFOLD: The Skeleton
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1E1F22) // Dark bar color
            ) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = { selectedItem = index },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            selectedIconColor = Color.Black,
                            unselectedIconColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        // 3. SCREEN SWITCHER
        // This box takes up the whole screen above the bottom bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (selectedItem) {
                0 -> HomeScreen()
                1 -> MonitorScreen()
                2 -> PlaygroundScreen()
                3 -> MoreScreen()
            }
        }
    }
}

// --- PLACEHOLDER SCREENS (We will fill these later) ---

@Composable
fun HomeScreen() {
    Text(text = "🏠 Home Screen\n(Profile Manager)", color = Color.White)
}

@Composable
fun MonitorScreen() {
    Text(text = "📊 Monitor Screen\n(Real-time Graphs)", color = Color.White)
}

@Composable
fun PlaygroundScreen() {
    Text(text = "🧪 Playground\n(Test Gestures Here)", color = Color.White)
}

@Composable
fun MoreScreen() {
    Text(text = "⚙️ Settings & More", color = Color.White)
}
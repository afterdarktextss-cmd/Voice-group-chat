package com.voicegroupchat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val viewModel = remember { MainViewModel(context.applicationContext) }

            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFFFD700),
                background = Color.Black,
                surface = Color(0xFF1A1A1A)
            )) {
                MainScreen(viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1A1A1A)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("🎡", fontSize = 20.sp) },
                    label = { Text("Wheel") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize().background(Color.Black)) {
            when (selectedTab) {
                0 -> HomeScreen(viewModel)
                1 -> WheelScreen(viewModel)
            }
        }
    }
}

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Voice Group Chat", color = Color(0xFFFFD700), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Text("Coins: ${viewModel.userData.coins}", color = Color.White, fontSize = 22.sp)
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { viewModel.dailyCheckIn() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Daily Check-In (+1 Crore Coins)", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(30.dp))
        Text("Welcome to Voice Group Chat!", color = Color.Gray)
    }
}

@Composable
fun WheelScreen(viewModel: MainViewModel) {
    var betAmount by remember { mutableStateOf(1000000L) }
    var resultText by remember { mutableStateOf("") }
    val multipliers = viewModel.multipliers

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Greedy Wheel 🎡", color = Color(0xFFFFD700), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Text("Coins: ${viewModel.userData.coins}", color = Color.White)
        Spacer(Modifier.height(20.dp))

        Column {
            for (row in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (col in 0..3) {
                        val idx = row * 4 + col
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(Color(0xFF2A2A2A), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${multipliers[idx]}x", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1_000_000L, 5_000_000L, 10_000_000L).forEach { amount ->
                Button(
                    onClick = { betAmount = amount },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (betAmount == amount) Color(0xFFFFD700) else Color(0xFF444444)
                    )
                ) {
                    Text("${amount / 1_000_000}M", color = Color.Black)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (betAmount <= viewModel.userData.coins) {
                    viewModel.spinWheel(betAmount) { idx, win ->
                        resultText = "You hit ${multipliers[idx]}x! Won ${win} coins!"
                    }
                } else {
                    resultText = "Not enough coins!"
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("SPIN NOW 🎡", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))
        if (resultText.isNotEmpty()) {
            Text(resultText, color = Color.Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

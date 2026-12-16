package com.voicegroupchat.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.gson.Gson

data class UserData(
    val coins: Long = 0L,
    val lastCheckInDate: String = ""
)

class MainViewModel(context: Context) : ViewModel() {
    private val prefs = context.getSharedPreferences("voice_group_chat", Context.MODE_PRIVATE)
    private val gson = Gson()

    var userData by mutableStateOf(loadUserData())
        private set

    private fun loadUserData(): UserData {
        val json = prefs.getString("user_data", null)
        return if (json != null) gson.fromJson(json, UserData::class.java) else UserData()
    }

    private fun saveUserData(data: UserData) {
        userData = data
        prefs.edit().putString("user_data", gson.toJson(data)).apply()
    }

    fun dailyCheckIn() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        if (userData.lastCheckInDate != today) {
            saveUserData(userData.copy(coins = userData.coins + 10_000_000L, lastCheckInDate = today))
        }
    }

    val multipliers = listOf(5, 5, 5, 5, 45, 25, 15, 10)

    fun spinWheel(betAmount: Long, onResult: (Int, Long) -> Unit) {
        if (betAmount > userData.coins) return

        val winIndex = (0..7).random()
        val multiplier = multipliers[winIndex]
        val winAmount = betAmount * multiplier

        val newCoins = userData.coins - betAmount + winAmount
        saveUserData(userData.copy(coins = newCoins))

        onResult(winIndex, winAmount)
    }
}

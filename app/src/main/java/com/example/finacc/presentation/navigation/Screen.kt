package com.example.finacc.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object AddTransaction : Screen("add_transaction")
    data object TransactionList : Screen("transaction_list")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
}
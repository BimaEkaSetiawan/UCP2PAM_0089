package com.example.ucp2.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Detail : Screen("detail/{katalogId}") {
        fun createRoute(katalogId: Int) = "detail/$katalogId"
    }
    data object Form : Screen("form?katalogId={katalogId}") {
        fun createRoute(katalogId: Int? = null): String {
            return if (katalogId != null) "form?katalogId=$katalogId" else "form"
        }
    }
}

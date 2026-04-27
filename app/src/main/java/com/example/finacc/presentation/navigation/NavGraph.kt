package com.example.finacc.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.finacc.FinAccApplication
import com.example.finacc.di.AppContainer
import com.example.finacc.presentation.screens.splash.SplashScreen
import com.example.finacc.presentation.screens.login.LoginScreen
import com.example.finacc.presentation.screens.login.LoginViewModel
import com.example.finacc.presentation.screens.register.RegisterScreen
import com.example.finacc.presentation.screens.register.RegisterViewModel
import com.example.finacc.presentation.screens.dashboard.DashboardScreen
import com.example.finacc.presentation.screens.dashboard.DashboardViewModel
import com.example.finacc.presentation.screens.addtransaction.AddTransactionScreen
import com.example.finacc.presentation.screens.addtransaction.AddTransactionViewModel
import com.example.finacc.presentation.screens.edittransaction.EditTransactionScreen
import com.example.finacc.presentation.screens.edittransaction.EditTransactionViewModel
import com.example.finacc.presentation.screens.transactionlist.TransactionListScreen
import com.example.finacc.presentation.screens.transactionlist.TransactionListViewModel
import com.example.finacc.presentation.screens.statistics.StatisticsScreen
import com.example.finacc.presentation.screens.statistics.StatisticsViewModel
import com.example.finacc.presentation.screens.settings.SettingsScreen
import com.example.finacc.presentation.screens.settings.SettingsViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val ADD_TRANSACTION = "add_transaction"
    const val TRANSACTION_LIST = "transaction_list"
    const val STATISTICS = "statistics"
    const val SETTINGS = "settings"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    container: AppContainer
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // 1. Сплеш-экран
        composable(Routes.SPLASH) {
            SplashScreen(
                container = container,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 2. Экран входа
        composable(Routes.LOGIN) {
            val viewModel = viewModel<LoginViewModel>(
                factory = LoginViewModel.Factory(container.authRepository)
            )
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // 3. Экран регистрации
        composable(Routes.REGISTER) {
            val viewModel = viewModel<RegisterViewModel>(
                factory = RegisterViewModel.Factory(container.authRepository)
            )
            RegisterScreen(
                viewModel = viewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onNavigateToDashboard = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        // 4. Главный экран
        composable(Routes.DASHBOARD) {
            val viewModel = viewModel<DashboardViewModel>(
                factory = DashboardViewModel.Factory(container.transactionRepository)
            )
            DashboardScreen(
                viewModel = viewModel,
                onAddClick = {
                    navController.navigate(Routes.ADD_TRANSACTION)
                },
                onSeeAllClick = {
                    navController.navigate(Routes.TRANSACTION_LIST)
                },
                onStatsClick = {
                    navController.navigate(Routes.STATISTICS)
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        // 5. Добавление транзакции
        composable(Routes.ADD_TRANSACTION) {
            val viewModel = viewModel<AddTransactionViewModel>(
                factory = AddTransactionViewModel.Factory(container.transactionRepository)
            )
            AddTransactionScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 6. Список транзакций
        composable(Routes.TRANSACTION_LIST) {
            val viewModel = viewModel<TransactionListViewModel>(
                factory = TransactionListViewModel.Factory(container.transactionRepository)
            )
            TransactionListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditTransaction = { transaction ->
                    container.editingTransaction = transaction
                    navController.navigate("edit_transaction")
                }
            )
        }

        composable("edit_transaction") {
            val transaction = container.editingTransaction
            if (transaction != null) {
                val viewModel = viewModel<EditTransactionViewModel>(
                    factory = EditTransactionViewModel.Factory(
                        container.transactionRepository,
                        transaction
                    )
                )
                EditTransactionScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        container.editingTransaction = null
                        navController.popBackStack()
                    }
                )
            } else {
                // Если нет транзакции — возвращаемся
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }

        // 7. Статистика
        composable(Routes.STATISTICS) {
            val viewModel = viewModel<StatisticsViewModel>(
                factory = StatisticsViewModel.Factory(container.transactionRepository)
            )
            StatisticsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 8. Настройки
        composable(Routes.SETTINGS) {
            val app = LocalContext.current.applicationContext as FinAccApplication
            val viewModel = viewModel<SettingsViewModel>(
                factory = SettingsViewModel.Factory(app, container.authRepository)
            )
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
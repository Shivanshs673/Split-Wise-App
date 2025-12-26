package com.example.splitwise.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.splitwise.ui.auth.AuthScreen
import com.example.splitwise.ui.auth.AuthViewModel
import com.example.splitwise.ui.balance.BalanceScreen
import com.example.splitwise.ui.balance.BalanceViewModel
import com.example.splitwise.ui.expenses.AddEditExpenseScreen
import com.example.splitwise.ui.expenses.AddEditExpenseViewModel
import com.example.splitwise.ui.expenses.ExpenseListScreen
import com.example.splitwise.ui.expenses.ExpenseListViewModel
import com.example.splitwise.ui.groups.GroupListScreen
import com.example.splitwise.ui.groups.GroupListViewModel
import com.example.splitwise.ui.settlement.SettlePaymentScreen
import com.example.splitwise.ui.settlement.SettlementViewModel

sealed class AppDestination(val route: String) {
    data object Auth : AppDestination("auth")
    data object Groups : AppDestination("groups")
    data object AddExpense : AppDestination("group/{groupId}/add")
    data object EditExpense : AppDestination("group/{groupId}/edit/{expenseId}")
    data object Expenses : AppDestination("group/{groupId}/expenses")
    data object Balance : AppDestination("group/{groupId}/balance")
    data object Settle : AppDestination("group/{groupId}/settle")

    companion object {
        fun expenses(groupId: String) = "group/$groupId/expenses"
        fun addExpense(groupId: String) = "group/$groupId/add"
        fun editExpense(groupId: String, expenseId: String) = "group/$groupId/edit/$expenseId"
        fun balance(groupId: String) = "group/$groupId/balance"
        fun settle(groupId: String) = "group/$groupId/settle"
    }
}

@Composable
fun SplitWiseAppRoot() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppDestination.Auth.route
    ) {
        composable(AppDestination.Auth.route) {
            val vm: AuthViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            LaunchedEffect(state.currentUser) {
                if (state.currentUser != null) {
                    navController.navigate(AppDestination.Groups.route) {
                        popUpTo(AppDestination.Auth.route) { inclusive = true }
                    }
                }
            }
            AuthScreen(
                state = state,
                onLogin = vm::signIn,
                onSignup = vm::signUp,
                onGoogle = { /* Trigger OneTap in UI layer */ }
            )
        }

        composable(AppDestination.Groups.route) {
            val vm: GroupListViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            GroupListScreen(
                state = state,
                onCreateGroup = vm::createGroup,
                onOpenGroup = { group ->
                    navController.navigate(AppDestination.expenses(group.id))
                },
                onLeaveGroup = vm::leaveGroup,
                onInviteMember = vm::inviteMember
            )
        }

        composable(
            route = AppDestination.Expenses.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            val vm: ExpenseListViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            LaunchedEffect(groupId) { vm.start(groupId) }
            ExpenseListScreen(
                state = state,
                onAddExpense = { navController.navigate(AppDestination.addExpense(groupId)) },
                onEditExpense = { expense ->
                    navController.navigate(AppDestination.editExpense(groupId, expense.id))
                },
                onDelete = vm::delete
            )
        }

        composable(
            route = AppDestination.AddExpense.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            val vm: AddEditExpenseViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            LaunchedEffect(groupId) { vm.bootstrap(groupId, null) }
            AddEditExpenseScreen(
                state = state,
                onAmountChange = vm::updateAmount,
                onDescriptionChange = vm::updateDescription,
                onSplitTypeChange = vm::updateSplitType,
                onPayerChange = vm::updatePayer,
                onDateChange = vm::updateDate,
                onSave = vm::save,
                onDismissed = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestination.EditExpense.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.StringType },
                navArgument("expenseId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            val expenseId = backStackEntry.arguments?.getString("expenseId").orEmpty()
            val vm: AddEditExpenseViewModel = hiltViewModel()
            val expenseListVm: ExpenseListViewModel = hiltViewModel()
            val expenseListState by expenseListVm.uiState.collectAsState()
            val state by vm.uiState.collectAsState()

            LaunchedEffect(groupId, expenseId) {
                expenseListVm.start(groupId)
            }

            LaunchedEffect(expenseListState.expenses, expenseId) {
                val expense = expenseListState.expenses.find { it.id == expenseId }
                vm.bootstrap(groupId, expense)
            }

            AddEditExpenseScreen(
                state = state,
                onAmountChange = vm::updateAmount,
                onDescriptionChange = vm::updateDescription,
                onSplitTypeChange = vm::updateSplitType,
                onPayerChange = vm::updatePayer,
                onDateChange = vm::updateDate,
                onSave = vm::save,
                onDismissed = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestination.Balance.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            val vm: BalanceViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            LaunchedEffect(groupId) { vm.start(groupId) }
            BalanceScreen(state = state)
        }

        composable(
            route = AppDestination.Settle.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            val vm: SettlementViewModel = hiltViewModel()
            val state by vm.uiState.collectAsState()
            LaunchedEffect(groupId) { vm.start(groupId) }
            SettlePaymentScreen(
                state = state,
                onSettle = { from, to, amount -> vm.markSettled(groupId, from, to, amount) }
            )
        }
    }
}

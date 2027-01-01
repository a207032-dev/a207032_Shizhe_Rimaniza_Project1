package com.example.medimate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medimate.ui.theme.MediMateTheme

// 五个屏幕的路由 (routes)
object Routes {
    const val HOME = "home"
    const val LIST = "list"
    const val ADD = "add"
    const val DETAIL = "detail/{index}"            // {index} 是参数占位符
    const val REPORT = "report"
    const val HISTORY = "history"
    fun detail(index: Int) = "detail/$index"       // 生成真正的路由，例如 detail/2
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediMateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MediMateApp()
                }
            }
        }
    }
}

@Composable
fun MediMateApp() {
    val navController = rememberNavController()          // 负责切换屏幕
    val viewModel: MedicationViewModel = viewModel()     // 五个屏幕共用同一个 ViewModel

    NavHost(navController = navController, startDestination = Routes.HOME) {

        // 屏幕 1：首页（菜单）
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onOpenList = { navController.navigate(Routes.LIST) },
                onOpenAdd = { navController.navigate(Routes.ADD) },
                onOpenReport = { navController.navigate(Routes.REPORT) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) }
            )
        }

        // 屏幕 2：药物列表
        composable(Routes.LIST) {
            MedicationListScreen(
                viewModel = viewModel,
                onMedicationClick = { index -> navController.navigate(Routes.detail(index)) },
                onAddClick = { navController.navigate(Routes.ADD) },
                onBack = { navController.popBackStack() }
            )
        }

        // 屏幕 3：添加药物（表单）
        composable(Routes.ADD) {
            AddMedicationScreen(
                onSave = { name, dose, time, condition ->
                    viewModel.addMedication(name, dose, time, condition)   // 数据存进 ViewModel
                    navController.popBackStack()                // 返回上一个屏幕，那里会自动显示新数据
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 屏幕 4：详情，路由里带一个 Int 参数 index
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("index") { type = NavType.IntType })
        ) { backStackEntry ->
            val index = backStackEntry.arguments?.getInt("index") ?: 0
            DetailScreen(
                medication = viewModel.medications.getOrNull(index),
                lastTaken = viewModel.medications.getOrNull(index)
                    ?.let { viewModel.lastTaken(it.name) },
                onToggleTaken = { viewModel.toggleTaken(index) },
                onDelete = {
                    viewModel.removeMedication(index)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 屏幕 5：服药完成率报告
        composable(Routes.REPORT) {
            ReportScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // 屏幕 6：服药历史（给医生看）
        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

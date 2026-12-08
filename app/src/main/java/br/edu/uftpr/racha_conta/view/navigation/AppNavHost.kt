package br.edu.uftpr.racha_conta.view.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.edu.uftpr.racha_conta.view.DespesasScreen
import br.edu.uftpr.racha_conta.view.HomeScreen
import br.edu.uftpr.racha_conta.view.PessoasScreen
import br.edu.uftpr.racha_conta.view.RateioScreen
import br.edu.uftpr.racha_conta.viewmodel.RachaContaViewModel

object Routes {
    const val HOME = "home"
    const val PESSOAS = "pessoas"
    const val DESPESAS = "despesas"
    const val RATEIO = "rateio"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val viewModel: RachaContaViewModel = viewModel()

    NavHost(
        navController = navController, startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToPessoas = { navController.navigate(Routes.PESSOAS) },
                onNavigateToDespesas = { navController.navigate(Routes.DESPESAS) },
                onNavigateToRateio = { navController.navigate(Routes.RATEIO) })
        }

        composable(Routes.PESSOAS) {
            PessoasScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() })
        }

        composable(Routes.DESPESAS) {
            DespesasScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() })
        }

        composable(Routes.RATEIO) {
            RateioScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() })
        }
    }
}
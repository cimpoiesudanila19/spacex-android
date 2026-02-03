package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.feature.details.DetailsScreen
import com.example.myapplication.feature.details.DetailsViewModel
import com.example.myapplication.feature.launches.LaunchesScreen
import com.example.myapplication.feature.launches.LaunchesViewModel

const val LAUNCHES_ROUTE = "launches"
const val DETAILS_ROUTE = "details/{launchId}"
const val LAUNCH_ID_ARG = "launchId"

fun NavHostController.navigateToDetails(launchId: String) {
    navigate("details/$launchId")
}

@Composable
fun SpaceXNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = LAUNCHES_ROUTE,
    ) {
        composable(LAUNCHES_ROUTE) {
            val viewModel: LaunchesViewModel = hiltViewModel()
            LaunchesScreen(
                viewModel = viewModel,
                onLaunchClick = { launch ->
                    navController.navigateToDetails(launch.id)
                },
            )
        }
        composable(
            route = DETAILS_ROUTE,
            arguments = listOf(navArgument(LAUNCH_ID_ARG) { type = NavType.StringType }),
        ) {
            val viewModel: DetailsViewModel = hiltViewModel()
            DetailsScreen(viewModel = viewModel)
        }
    }
}

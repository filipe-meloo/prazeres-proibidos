package com.example.cmu_tp_8210187

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cmu_tp_8210187.data.DatabaseProvider
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantDao
import com.example.cmu_tp_8210187.data.models.review.Review
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.ui.HomeScreen
import com.example.cmu_tp_8210187.ui.ReviewScreen
import com.example.cmu_tp_8210187.viewmodel.AuthState
import com.example.cmu_tp_8210187.viewmodel.AuthViewModel
import com.example.cmu_tp_8210187.ui.auth.SignInScreen
import com.example.cmu_tp_8210187.ui.auth.SignUpScreen
import com.example.cmu_tp_8210187.ui.restaurants.RestaurantDetailScreen
import com.example.cmu_tp_8210187.ui.restaurants.RestaurantsMapScreen
import com.example.cmu_tp_8210187.ui.theme.CMU_TP_8210187Theme
import com.example.cmu_tp_8210187.ui.user.ProfileScreen
import com.example.cmu_tp_8210187.utils.AppConfig.getApiKey
import com.example.cmu_tp_8210187.utils.GeofencingManager
import com.example.cmu_tp_8210187.utils.GetUserLocation
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModelFactory
import com.example.cmu_tp_8210187.viewmodel.ReviewViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.firebase.FirebaseApp
import com.google.type.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        enableEdgeToEdge()
        setContent {
            CMU_TP_8210187Theme {
                AppNavigation()
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()

    val authState by authViewModel.authState.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    val database = DatabaseProvider.getDatabase(LocalContext.current)
    val restaurantRepository = RestaurantRepository(database.restaurantDao())

    LaunchedEffect(Unit) {
        authViewModel.checkLoggedInUser()
    }

    NavHost(
        navController = navController,
        startDestination = if (authState == AuthState.Authenticated) "home" else "signIn"
    ) {

        composable("signIn") {
            SignInScreen(
                onSignIn = { email, password ->
                    authViewModel.signIn(email, password)
                },
                onSignUp = {
                    navController.navigate("signUp")
                },
                errorMessage = errorMessage
            )
        }

        composable("signUp") {
            SignUpScreen(
                onSignUp = { name, email, password ->
                    authViewModel.signUp(name, email, password)
                },
                onBack = {
                    navController.popBackStack()
                },
                errorMessage = errorMessage
            )
        }

        composable("home") {
            HomeScreen(
                navController = navController,
                restaurantRepository = restaurantRepository
            )
        }

        composable("profile") {
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel,
                onSignOut = {
                    authViewModel.signOut()
                    navController.currentBackStackEntry?.savedStateHandle?.set(
                        "signOut",
                        true
                    )
                }
            )
        }

        composable("maps") {
            RestaurantsMapScreen(
                navController = navController,
                restaurantRepository = restaurantRepository
            )
        }

        composable(
            route = "restaurantDetail/{restaurantId}",
            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getString("restaurantId")
            RestaurantDetailScreen(navController, restaurantId = restaurantId)
        }

        composable(
            route = "review?resId={restaurantId}",
            arguments = listOf(navArgument("restaurantId") { type = NavType.StringType }, navArgument("restaurantId") { nullable = true })
        ) { backStackEntry ->
            val restaurantId = backStackEntry.arguments?.getString("restaurantId")
            ReviewScreen(
                navController = navController,
                restaurantRepository = restaurantRepository,
                restaurantId = restaurantId?.toInt(),
            )
        }

    }
}
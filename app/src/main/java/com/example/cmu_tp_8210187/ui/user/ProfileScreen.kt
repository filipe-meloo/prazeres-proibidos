package com.example.cmu_tp_8210187.ui.user

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cmu_tp_8210187.ui.AppScaffold
import com.example.cmu_tp_8210187.viewmodel.AuthState
import com.example.cmu_tp_8210187.viewmodel.AuthViewModel

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        navController = NavController(LocalContext.current),
        authViewModel = AuthViewModel(),
        onSignOut = TODO()
    )
}

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    onSignOut: () -> Unit
) {
    val user = authViewModel.currentUser

    AppScaffold(navController = navController, title = "Profile") { innerPadding ->
        LaunchedEffect(Unit) {
            if (user == null) {
                navController.navigate("signIn") {
                    popUpTo("profile") { inclusive = true }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Name: ${user?.displayName}")
            Text(text = "Email: ${user?.email}")

            Button(onClick = onSignOut) {
                Text(text = "Sign Out")
            }

            LaunchedEffect(Unit) {
                authViewModel.authState.collect { state ->
                    if (state == AuthState.Unauthenticated) {
                        navController.navigate("signIn") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            }
        }
    }
}

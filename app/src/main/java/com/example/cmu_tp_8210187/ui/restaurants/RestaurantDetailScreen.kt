package com.example.cmu_tp_8210187.ui.restaurants

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.style.URLSpan
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cmu_tp_8210187.data.DatabaseProvider
import com.example.cmu_tp_8210187.data.enums.ReviewFilter
import com.example.cmu_tp_8210187.data.models.restaurant.Restaurant
import com.example.cmu_tp_8210187.data.models.review.Review
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.ui.AppScaffold
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModelFactory
import com.example.cmu_tp_8210187.viewmodel.ReviewViewModel
import java.text.SimpleDateFormat
import java.util.Date
import com.example.cmu_tp_8210187.R
import com.example.cmu_tp_8210187.viewmodel.ReviewViewModelFactory
import kotlinx.coroutines.flow.first

@Preview(showBackground = true)
@Composable
fun RestaurantDetailScreenPreview() {
    RestaurantDetailScreen(
        navController = NavController(LocalContext.current),
        restaurantId = TODO()
    )
}

@Composable
fun RestaurantDetailScreen(
    navController: NavController,
    restaurantId: String?
) {
    val database = DatabaseProvider.getDatabase(LocalContext.current)
    val restaurantRepository = RestaurantRepository(database.restaurantDao())

    val viewModel: RestaurantsViewModel = viewModel(
        factory = RestaurantsViewModelFactory(restaurantRepository)
    )

    val restaurant by viewModel.restaurant.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(restaurantId) {
        if (restaurantId != null) {
            viewModel.fetchRestaurantById(restaurantId)
        }
    }

    AppScaffold(navController = navController, title = stringResource(R.string.restaurant_details_title)) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                restaurant != null -> {
                    RestaurantContent(navController, restaurant = restaurant!!)
                }
                else -> {
                    Text(
                        text = "Restaurant not found.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun RestaurantContent(
    navController: NavController,
    restaurant: Restaurant) {

    val reviewViewModel: ReviewViewModel = viewModel(
        factory = ReviewViewModelFactory(restaurant.id)
    )

    val averageRating by reviewViewModel.averageRating.collectAsState()

    Column(
        modifier = Modifier
            .padding(16.dp)
    ) {
        RestaurantInfoSection(
            name = restaurant.name,
            rating = averageRating,
            address = restaurant.address
        )

        ShareButton(restaurant = restaurant)

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
        Button(
            onClick = {
                navController.navigate("review?resId=${restaurant.id}")
            },
            enabled = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.submit_review))
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        ReviewFiltersSection(reviewViewModel)

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        ReviewsListSection(reviewViewModel)
    }
}

@Composable
private fun ShareButton(restaurant: Restaurant) {
    val context = LocalContext.current

    val shareText = stringResource(R.string.share)
    val sharedViaText = stringResource(R.string.shared_via)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        IconButton(
            onClick = {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "🍴 ${restaurant.name}\n" +
                                "📍 ${restaurant.address}\n" +
                                "⭐ ${restaurant.rating}/5\n\n" +
                                sharedViaText
                    )
                    type = "text/plain"
                }

                val shareIntent = Intent.createChooser(
                    sendIntent,
                    "$shareText ${restaurant.name}"
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_DOCUMENT
                }

                context.startActivity(shareIntent)
            },
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = shareText,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun RestaurantInfoSection(
    name: String,
    rating: Float,
    address: String
) {
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "☕\uD83C\uDF74 ${stringResource(R.string.restaurant)} • $rating ${stringResource(R.string.rating)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "📍 $address",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            StarRating(rating = rating)
            Text(
                text = "$rating/5 • ${stringResource(R.string.leaderboard_position)} # ",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun ReviewFiltersSection(viewModel: ReviewViewModel) {
    val filters = ReviewFilter.entries.toTypedArray()
    val selectedFilter by viewModel.selectedFilter.collectAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { filter ->
            FilterChip(
                selected = filter == selectedFilter,
                onClick = { viewModel.setFilter(filter) },
                label = { Text(stringResource(filter.stringResourceId)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
fun StarRating(rating: Float) {
    Row {
        repeat(5) { index ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (index < rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ReviewsListSection(viewModel: ReviewViewModel) {
    val reviews by viewModel.filteredReviews.collectAsState()

    when {
        reviews.isEmpty() -> Text(stringResource(R.string.no_reviews_available))
        else -> LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
            items(
                items = reviews,
                key = { review -> review.timestamp }
            ) { review ->
                ReviewItem(review = review)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = review.userUid,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = SimpleDateFormat("dd/MM/yyyy HH:mm").format(Date(review.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            StarRating(rating = review.rating.toFloat())

            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
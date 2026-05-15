package com.pashuaahar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.navigation.Screen
import com.pashuaahar.R
import com.pashuaahar.ui.components.FeatureCard

@Composable
fun HomeScreen(onNavigate: (Screen) -> Unit) {
    val features = listOf(
        Triple(Screen.CowProfile, Icons.Default.Agriculture, stringResource(R.string.home_cow_profile_subtitle)),
        Triple(Screen.FeedRecipe, Icons.Default.Restaurant, stringResource(R.string.home_feed_recipe_subtitle)),
        Triple(Screen.CostTracker, Icons.Default.Payments, stringResource(R.string.home_cost_tracker_subtitle)),
        Triple(Screen.VeterinaryTips, Icons.Default.HealthAndSafety, stringResource(R.string.home_veterinary_tips_subtitle)),
        Triple(Screen.SavedReports, Icons.Default.Assessment, stringResource(R.string.home_saved_reports_subtitle))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(Modifier.padding(bottom = 8.dp)) {
                Text(stringResource(R.string.home_greeting), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.home_intro), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(features.size) { index ->
            val (screen, icon, subtitle) = features[index]
            FeatureCard(
                title = stringResource(screen.titleRes),
                subtitle = subtitle,
                icon = icon,
                onClick = { onNavigate(screen) }
            )
        }
    }
}

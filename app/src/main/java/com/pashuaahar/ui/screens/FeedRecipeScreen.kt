package com.pashuaahar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.data.model.CowProfile
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.data.model.FeedIngredientKey
import com.pashuaahar.data.model.FeedRecommendationKey
import com.pashuaahar.R
import com.pashuaahar.ui.components.MetricCard
import com.pashuaahar.viewmodel.FeedRecipeViewModel

@Composable
fun FeedRecipeScreen(
    viewModel: FeedRecipeViewModel,
    profile: CowProfile,
    onNeedProfile: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isProfileReady = profile.weightKg > 0 && profile.targetMilkYieldLitres > 0

    val message = state.messageRes?.let { stringResource(it) }
    LaunchedEffect(message, state.error) {
        val text = message ?: state.error
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    Column {
        SnackbarHost(hostState = snackbarHostState)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.ai_recommendation), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            if (isProfileReady) stringResource(
                                R.string.ai_recommendation_ready,
                                profile.breed.localizedName(),
                                profile.targetMilkYieldLitres
                            )
                            else stringResource(R.string.ai_recommendation_empty),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (isProfileReady) viewModel.generate(profile) else onNeedProfile()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Text(stringResource(R.string.generate))
                    }
                    OutlinedButton(
                        onClick = { viewModel.save(profile) },
                        enabled = state.recipe != null && !state.isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Text(stringResource(R.string.save))
                    }
                }
            }
            if (state.isLoading) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            state.recipe?.let { recipe ->
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricCard(stringResource(R.string.protein), "${recipe.proteinPercent}%", Modifier.weight(1f))
                        MetricCard(stringResource(R.string.energy), "${recipe.energyPercent}%", Modifier.weight(1f))
                    }
                }
                item { MetricCard(stringResource(R.string.daily_cost), stringResource(R.string.rupees_amount, recipe.dailyCost), Modifier.fillMaxWidth()) }
                items(recipe.ingredients.size) { index ->
                    val ingredient = recipe.ingredients[index]
                    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ingredient.key.localizedName(), fontWeight = FontWeight.SemiBold)
                                Text(
                                    stringResource(R.string.nutrition_line, ingredient.proteinPercent, ingredient.energyPercent),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(stringResource(R.string.kg_amount, ingredient.quantityKg), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                item {
                    Text(recipe.recommendationKey.localizedText(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun CowBreed.localizedName(): String = when (this) {
    CowBreed.Jersey -> stringResource(R.string.breed_jersey)
    CowBreed.Desi -> stringResource(R.string.breed_desi)
    CowBreed.HF -> stringResource(R.string.breed_hf)
}

@Composable
private fun FeedIngredientKey.localizedName(): String = when (this) {
    FeedIngredientKey.Maize -> stringResource(R.string.ingredient_maize)
    FeedIngredientKey.CottonseedCake -> stringResource(R.string.ingredient_cottonseed_cake)
    FeedIngredientKey.DryFodder -> stringResource(R.string.ingredient_dry_fodder)
    FeedIngredientKey.MineralMix -> stringResource(R.string.ingredient_mineral_mix)
}

@Composable
private fun FeedRecommendationKey.localizedText(): String = when (this) {
    FeedRecommendationKey.HighYield -> stringResource(R.string.recommendation_high_yield)
    FeedRecommendationKey.BalancedGrowth -> stringResource(R.string.recommendation_balanced_growth)
    FeedRecommendationKey.Maintenance -> stringResource(R.string.recommendation_maintenance)
}

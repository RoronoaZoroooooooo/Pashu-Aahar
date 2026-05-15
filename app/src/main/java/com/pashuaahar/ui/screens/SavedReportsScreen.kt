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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.viewmodel.SavedReportsViewModel
import com.pashuaahar.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedReportsScreen(viewModel: SavedReportsViewModel) {
    val reports by viewModel.reports.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (reports.isEmpty()) {
            item {
                Text(stringResource(R.string.no_saved_reports), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.no_saved_reports_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(reports.size, key = { reports[it].id }) { index ->
            val report = reports[index]
            Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.report_title, report.breed.localizedBreed(), report.targetMilkYieldLitres), fontWeight = FontWeight.SemiBold)
                            Text(report.createdAt.formatDate(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(
                            if (report.synced) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = if (report.synced) stringResource(R.string.synced) else stringResource(R.string.offline)
                        )
                        IconButton(onClick = { viewModel.deleteReport(report.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_report))
                        }
                    }
                    Text(report.ingredientsSummary.localizedIngredients())
                    Text(stringResource(R.string.saved_report_nutrition, report.proteinPercent, report.energyPercent, report.dailyCost))
                    Text(report.recommendation.localizedRecommendation(), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

private fun Long.formatDate(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(this))

@Composable
private fun String.localizedBreed(): String = when (this) {
    "Jersey" -> stringResource(R.string.breed_jersey)
    "Desi" -> stringResource(R.string.breed_desi)
    "HF" -> stringResource(R.string.breed_hf)
    else -> this
}

@Composable
private fun String.localizedIngredients(): String = this
    .replace("Maize", stringResource(R.string.ingredient_maize))
    .replace("Cottonseed Cake", stringResource(R.string.ingredient_cottonseed_cake))
    .replace("Dry Fodder", stringResource(R.string.ingredient_dry_fodder))
    .replace("Mineral Mix", stringResource(R.string.ingredient_mineral_mix))

@Composable
private fun String.localizedRecommendation(): String = when {
    contains("High-yield") -> stringResource(R.string.recommendation_high_yield)
    contains("Balanced growth") -> stringResource(R.string.recommendation_balanced_growth)
    contains("Maintenance") -> stringResource(R.string.recommendation_maintenance)
    else -> this
}

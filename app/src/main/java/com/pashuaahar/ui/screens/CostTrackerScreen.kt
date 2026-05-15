package com.pashuaahar.ui.screens

import android.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.pashuaahar.ui.components.MetricCard
import com.pashuaahar.R
import com.pashuaahar.viewmodel.CostTrackerViewModel

@Composable
fun CostTrackerScreen(viewModel: CostTrackerViewModel) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(stringResource(R.string.savings_overview), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.savings_overview_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard(stringResource(R.string.per_day), stringResource(R.string.rupees_amount, state.savingsPerDay), Modifier.weight(1f))
                MetricCard(stringResource(R.string.per_month), stringResource(R.string.rupees_amount, state.savingsPerMonth), Modifier.weight(1f))
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column {
                    Text(stringResource(R.string.homemade_vs_market), Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold)
                    BarChartView(
                        homemade = state.homemadeCost.toFloat(),
                        market = state.marketCost.toFloat(),
                        label = stringResource(R.string.daily_cost)
                    )
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                PieChartView(
                    homemade = state.homemadeCost.toFloat(),
                    savings = state.savingsPerDay.toFloat(),
                    feedCostLabel = stringResource(R.string.feed_cost),
                    savingsLabel = stringResource(R.string.savings),
                    dailySplitLabel = stringResource(R.string.daily_split)
                )
            }
        }
    }
}

@Composable
private fun BarChartView(homemade: Float, market: Float, label: String) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(260.dp),
        factory = { context ->
            BarChart(context).apply {
                description = Description().apply { text = "" }
                axisRight.isEnabled = false
                xAxis.setDrawGridLines(false)
                legend.isEnabled = true
            }
        },
        update = { chart ->
            val dataSet = BarDataSet(
                listOf(BarEntry(0f, homemade), BarEntry(1f, market)),
                label
            ).apply {
                colors = listOf(Color.rgb(15, 107, 58), Color.rgb(231, 151, 35))
                valueTextSize = 12f
            }
            chart.data = BarData(dataSet).apply { barWidth = 0.45f }
            chart.invalidate()
        }
    )
}

@Composable
private fun PieChartView(
    homemade: Float,
    savings: Float,
    feedCostLabel: String,
    savingsLabel: String,
    dailySplitLabel: String
) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(260.dp),
        factory = { context ->
            PieChart(context).apply {
                description = Description().apply { text = "" }
                setUsePercentValues(false)
                setEntryLabelColor(Color.DKGRAY)
                legend.isEnabled = true
            }
        },
        update = { chart ->
            val dataSet = PieDataSet(
                listOf(PieEntry(homemade.coerceAtLeast(1f), feedCostLabel), PieEntry(savings.coerceAtLeast(1f), savingsLabel)),
                dailySplitLabel
            ).apply {
                colors = listOf(Color.rgb(15, 107, 58), Color.rgb(156, 203, 59))
                valueTextSize = 12f
            }
            chart.data = PieData(dataSet)
            chart.invalidate()
        }
    )
}

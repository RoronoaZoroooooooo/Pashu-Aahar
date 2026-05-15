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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.data.model.VeterinaryTip
import com.pashuaahar.R

@Composable
fun VeterinaryTipsScreen() {
    val tips = listOf(
        VeterinaryTip(stringResource(R.string.tip_hygiene_title), stringResource(R.string.tip_hygiene_body), Icons.Default.CleaningServices),
        VeterinaryTip(stringResource(R.string.tip_storage_title), stringResource(R.string.tip_storage_body), Icons.Default.Inventory),
        VeterinaryTip(stringResource(R.string.tip_water_title), stringResource(R.string.tip_water_body), Icons.Default.LocalDrink),
        VeterinaryTip(stringResource(R.string.tip_vaccination_title), stringResource(R.string.tip_vaccination_body), Icons.Default.Vaccines)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tips.size) { index ->
            val tip = tips[index]
            Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(tip.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(tip.title, fontWeight = FontWeight.SemiBold)
                        Text(tip.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

package com.pashuaahar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pashuaahar.data.model.CowBreed
import com.pashuaahar.R
import com.pashuaahar.ui.components.NumberField
import com.pashuaahar.viewmodel.CowProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CowProfileScreen(viewModel: CowProfileViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var expanded by remember { mutableStateOf(false) }

    val savedMessage = state.savedMessageRes?.let { stringResource(it) }
    LaunchedEffect(savedMessage) {
        savedMessage?.let {
            snackbarHostState.showSnackbar(it)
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
                Text(stringResource(R.string.cow_details), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.cow_details_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = state.breed.localizedName(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.cow_breed)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        CowBreed.entries.forEach { breed ->
                            DropdownMenuItem(
                                text = { Text(breed.localizedName()) },
                                onClick = {
                                    viewModel.updateBreed(breed)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            item { NumberField(state.age, viewModel::updateAge, stringResource(R.string.age), error = state.errors["age"]?.let { stringResource(it) }, suffix = stringResource(R.string.years)) }
            item { NumberField(state.weight, viewModel::updateWeight, stringResource(R.string.cow_weight), error = state.errors["weight"]?.let { stringResource(it) }, suffix = stringResource(R.string.kg)) }
            item { NumberField(state.currentMilk, viewModel::updateCurrentMilk, stringResource(R.string.current_milk_yield), error = state.errors["currentMilk"]?.let { stringResource(it) }, suffix = stringResource(R.string.litre_per_day)) }
            item { NumberField(state.targetMilk, viewModel::updateTargetMilk, stringResource(R.string.milk_yield_target), error = state.errors["targetMilk"]?.let { stringResource(it) }, suffix = stringResource(R.string.litre_per_day)) }
            item {
                Button(onClick = { viewModel.validateAndSave() }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.save_profile))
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

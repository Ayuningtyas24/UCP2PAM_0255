package com.example.ucp2pam.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.ucp2pam.R
import com.example.ucp2pam.viewmodel.HewanViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormScreen(
    isEdit: Boolean,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val formState = viewModel.formState

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(if (isEdit) R.string.title_edit_hewan else R.string.title_tambah_hewan),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            OutlinedTextField(
                value = formState.nama,
                onValueChange = { viewModel.updateFormState(formState.copy(nama = it)) },
                label = { Text(stringResource(R.string.label_nama_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.jenis,
                onValueChange = { viewModel.updateFormState(formState.copy(jenis = it)) },
                label = { Text(stringResource(R.string.label_jenis_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.tanggalLahir,
                onValueChange = { viewModel.updateFormState(formState.copy(tanggalLahir = it)) },
                label = { Text(stringResource(R.string.label_tanggal_lahir)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.harga,
                onValueChange = { viewModel.updateFormState(formState.copy(harga = it)) },
                label = { Text(stringResource(R.string.label_harga)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                listOf("tersedia", "terjual").forEach { statusOption ->
                    FilterChip(
                        selected = formState.status == statusOption,
                        onClick = { viewModel.updateFormState(formState.copy(status = statusOption)) },
                        label = { Text(statusOption) }
                    )
                }
            }

            HorizontalDivider(thickness = dimensionResource(R.dimen.divider_thickness))

            Button(
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.saveHewan()) {
                            onNavigateBack()
                        }
                    }
                },
                enabled = formState.isEntryValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(if (isEdit) R.string.btn_perbarui else R.string.btn_simpan))
            }
        }
    }
}

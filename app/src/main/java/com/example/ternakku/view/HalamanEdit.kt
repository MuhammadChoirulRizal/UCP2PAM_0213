package com.example.ternakku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.view.components.ErrorStateCard
import com.example.ternakku.view.components.HewanFormBody
import com.example.ternakku.view.components.LoadingScreen
import com.example.ternakku.view.components.TernakTopAppBar
import com.example.ternakku.viewmodel.EditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEdit(
    viewModel: EditViewModel,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState

    LaunchedEffect(uiState.isUpdated) {
        if (uiState.isUpdated) {
            viewModel.consumeUpdated()
            navigateBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TernakTopAppBar(
                title = DestinasiEdit.titleRes,
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoadingInitial -> {
                    LoadingScreen(message = "Mengambil data ternak...")
                }

                !uiState.initialLoadError.isNullOrBlank() -> {
                    ErrorStateCard(
                        message = uiState.initialLoadError,
                        onRetry = viewModel::loadHewan
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            HewanFormBody(
                                formState = uiState.formState,
                                onFormChange = viewModel::updateForm,
                                onSubmit = viewModel::updateHewan,
                                submitLabel = "Simpan Perubahan",
                                isSubmitting = uiState.isSubmitting,
                                errorMessage = uiState.submitError,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

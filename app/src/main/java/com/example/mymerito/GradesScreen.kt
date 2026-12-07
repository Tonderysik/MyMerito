package com.example.mymerito

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.ui.ErrorView
import com.example.mymerito.ui.LoadingView
import com.example.mymerito.ui.UiState
import com.example.mymerito.ui.grades.DeleteGradeDialog
import com.example.mymerito.ui.grades.GradeFormDialog
import com.example.mymerito.ui.grades.GradesData
import com.example.mymerito.ui.grades.GradesViewModel
import com.example.mymerito.ui.grades.formatAverage

private const val NEW_GRADE = -1

@Composable
fun GradesScreen(
    onBack: () -> Unit,
    viewModel: GradesViewModel = viewModel(factory = GradesViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var editedId by rememberSaveable { mutableStateOf<Int?>(null) }
    var deletedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val grades = (state as? UiState.Success)?.data?.grades.orEmpty()

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (state is UiState.Success) {
                ExtendedFloatingActionButton(onClick = { editedId = NEW_GRADE }) { Text("Dodaj ocenę") }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Button(onClick = onBack) { Text("← Wróć") }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Karta Ocen Semestralnych", style = MaterialTheme.typography.titleLarge)

            when (val current = state) {
                UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(current.message, onRetry = viewModel::load)
                is UiState.Success -> GradesList(
                    data = current.data,
                    onEdit = { editedId = it.id },
                    onDelete = { deletedId = it.id }
                )
            }
        }
    }

    val edited = grades.find { it.id == editedId }
    if (editedId == NEW_GRADE || edited != null) {
        GradeFormDialog(
            initial = edited,
            onDismiss = { editedId = null },
            onConfirm = { request ->
                if (edited == null) viewModel.addGrade(request)
                else viewModel.updateGrade(edited.id, request)
                editedId = null
            }
        )
    }

    grades.find { it.id == deletedId }?.let { grade ->
        DeleteGradeDialog(
            subject = grade.subject,
            onDismiss = { deletedId = null },
            onConfirm = {
                viewModel.deleteGrade(grade.id)
                deletedId = null
            }
        )
    }
}

@Composable
private fun GradesList(data: GradesData, onEdit: (GradeDto) -> Unit, onDelete: (GradeDto) -> Unit) {
    val average = formatAverage(data.summary.average)
    Text(
        "Średnia ważona: $average | Suma ECTS: ${data.summary.totalEcts}",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(16.dp))

    if (data.grades.isEmpty()) {
        Text("Brak ocen. Dodaj pierwszą przyciskiem poniżej.")
        return
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        // Miejsce, żeby FAB nie zasłaniał ostatniej pozycji
        contentPadding = PaddingValues(bottom = 88.dp)
    ) {
        items(data.grades, key = { it.id }) { grade ->
            GradeRow(grade, onClick = { onEdit(grade) }, onDelete = { onDelete(grade) })
        }
    }
}

@Composable
private fun GradeRow(grade: GradeDto, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(grade.subject, style = MaterialTheme.typography.titleSmall)
                Text("${grade.ects} ECTS • semestr ${grade.semester}", style = MaterialTheme.typography.bodySmall)
            }
            Text(grade.grade.toString(), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onDelete) { Text("Usuń") }
        }
    }
}

package com.example.mymerito.ui.grades

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mymerito.data.remote.GradeDto
import com.example.mymerito.data.remote.GradeRequestDto

const val SUBJECT_FIELD_TAG = "subjectField"
const val ECTS_FIELD_TAG = "ectsField"
const val SEMESTER_FIELD_TAG = "semesterField"

/** Dialog dodawania (initial == null) lub edycji oceny. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GradeFormDialog(
    initial: GradeDto?,
    onDismiss: () -> Unit,
    onConfirm: (GradeRequestDto) -> Unit
) {
    var subject by rememberSaveable { mutableStateOf(initial?.subject ?: "") }
    var grade by rememberSaveable { mutableStateOf(initial?.grade) }
    var ects by rememberSaveable { mutableStateOf(initial?.ects?.toString() ?: "") }
    var semester by rememberSaveable { mutableStateOf(initial?.semester?.toString() ?: "1") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val form = GradeForm(subject, grade, ects, semester)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nowa ocena" else "Edycja oceny") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                FormField("Przedmiot", subject, { subject = it }, form.subjectError.takeIf { submitted }, SUBJECT_FIELD_TAG)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Ocena", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ALLOWED_GRADES.forEach { value ->
                        FilterChip(
                            selected = grade == value,
                            onClick = { grade = value },
                            label = { Text(value.toString()) }
                        )
                    }
                }
                form.gradeError.takeIf { submitted }?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                FormField("ECTS", ects, { ects = it }, form.ectsError.takeIf { submitted }, ECTS_FIELD_TAG, KeyboardType.Number)
                FormField("Semestr", semester, { semester = it }, form.semesterError.takeIf { submitted }, SEMESTER_FIELD_TAG, KeyboardType.Number)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                submitted = true
                form.toRequest()?.let(onConfirm)
            }) { Text("Zapisz") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    tag: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    )
}

@Composable
fun DeleteGradeDialog(subject: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Usunąć ocenę?") },
        text = { Text("Ocena z przedmiotu „$subject” zostanie trwale usunięta.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Potwierdź") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } }
    )
}

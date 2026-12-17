package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import hu.bme.aut.kovi.rocketassignment.libs.toLocalTimeOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, date: LocalDate, time: LocalTime, maxScore: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var deadlineDate by remember { mutableStateOf("") }
    var deadlineTime by remember { mutableStateOf("") }
    var maxPoints by remember { mutableStateOf("") }

    val isTitleValid = title.isNotBlank()
    val isDescriptionValid = description.isNotBlank()

    val parsedDate = deadlineDate.toLocalDateOrNull()
    val parsedTime = deadlineTime.toLocalTimeOrNull()

    val isDateValid = deadlineDate.isBlank() || parsedDate != null
    val isTimeValid = deadlineTime.isBlank() || parsedTime != null
    val maxPointsInt = maxPoints.toIntOrNull()
    val isMaxPointsValid = maxPoints.isNotBlank() && maxPointsInt != null && maxPointsInt > 0

    val isFormValid = isTitleValid && isDescriptionValid &&
            parsedDate != null && parsedTime != null && isMaxPointsValid

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Új feladat kiírása",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Feladat címe") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Részletes leírás") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 4
                )

                OutlinedTextField(
                    value = maxPoints,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            maxPoints = newValue
                        }
                    },
                    label = { Text("Maximális pontszám") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = maxPoints.isNotBlank() && !isMaxPointsValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = deadlineDate,
                        onValueChange = { deadlineDate = it },
                        label = { Text("Dátum (ÉÉÉÉ-HH-NN)") },
                        isError = !isDateValid,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("2026-05-30") }
                    )
                    OutlinedTextField(
                        value = deadlineTime,
                        onValueChange = { deadlineTime = it },
                        label = { Text("Idő (ÓÓ:pp)") },
                        isError = !isTimeValid,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("23:59") }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!isTitleValid || !isDescriptionValid) {
                    Text(
                        text = "A cím és a leírás megadása kötelező!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (!isDateValid || !isTimeValid) {
                    Text(
                        text = "Kérlek a megfelelő dátum és idő formátumot használd!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Mégse", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val date = parsedDate
                            val time = parsedTime
                            val score = maxPointsInt
                            if (date != null && time != null && score != null) {
                                onSave(title.trim(), description.trim(), date, time, score)
                            }
                        },
                        enabled = isFormValid
                    ) {
                        Text("Feladat kiírása")
                    }
                }
            }
        }
    }
}

private fun String.toLocalDateOrNull(): LocalDate? =
    try {
        LocalDate.parse(trim())
    } catch (_: IllegalArgumentException) {
        null
    }
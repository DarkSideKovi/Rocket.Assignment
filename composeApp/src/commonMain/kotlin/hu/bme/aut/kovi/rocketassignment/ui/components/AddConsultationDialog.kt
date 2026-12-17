package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import hu.bme.aut.kovi.rocketassignment.libs.toLocalTimeOrNull
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

@Composable
fun AddConsultationDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: (title: String, startTime: LocalTime, endTime: LocalTime, location: String) -> Unit
) {
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }

    val parsedStart = startTime.toLocalTimeOrNull()
    val parsedEnd = endTime.toLocalTimeOrNull()
    val isStartTimeValid = startTime.isBlank() || parsedStart != null
    val isEndTimeValid = endTime.isBlank() || parsedEnd != null
    val isTimeLogicValid = parsedStart == null || parsedEnd == null || parsedStart < parsedEnd

    val isTitleValid = title.isNotBlank()
    val isLocationValid = location.isNotBlank()

    val isFormValid = parsedStart != null && parsedEnd != null
            && isLocationValid && isTitleValid && isTimeLogicValid

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Új időpont felvétele",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Dátum: ${selectedDate.year}. ${selectedDate.monthNumber}. ${selectedDate.dayOfMonth}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Kezdés (pl. 10:00)") },
                        isError = !isStartTimeValid,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("Vége (pl. 11:30)") },
                        isError = !isEndTimeValid,
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Cím (pl. Szakdolgozat konzultáció)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Helyszín vagy Teams link") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (!isStartTimeValid || !isEndTimeValid) {
                    Text(
                        text = "Kérlek a 'HH:mm' formátumot használd (pl. 09:30)!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (!isTimeLogicValid) {
                    Text(
                        text = "A kezdésnek korábban kell lennie, mint a befejezésnek!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else if (!isTitleValid || !isLocationValid) {
                    Text(
                        text = "Címet és helyszínt kötelező megadni!",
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
                            val start = parsedStart
                            val end = parsedEnd
                            if (start != null && end != null) {
                                onSave(title.trim(), start, end, location.trim())
                            }
                        },
                        enabled = isFormValid
                    ) {
                        Text("Mentés")
                    }
                }
            }
        }
    }
}

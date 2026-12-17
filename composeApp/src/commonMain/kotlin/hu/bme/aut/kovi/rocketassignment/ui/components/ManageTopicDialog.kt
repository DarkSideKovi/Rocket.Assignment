package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic

@Composable
fun ManageTopicDialog(
    topic: Topic,
    onDismiss: () -> Unit,
    onSave: (newTitle: String, newDescription: String, finalGrade: Int?) -> Unit
) {

    var title by remember { mutableStateOf(topic.title) }
    var description by remember { mutableStateOf(topic.description) }
    var finalGrade by remember { mutableStateOf(topic.finalGrade) }

    val isTitleValid = title.isNotBlank()
    val isDescriptionValid = description.isNotBlank()

    val hasChanges = title.trim() != topic.title ||
        description.trim() != topic.description ||
        finalGrade != topic.finalGrade
    val isFormValid = isTitleValid && isDescriptionValid && hasChanges

    BoxWithConstraints {
        Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(max = maxHeight - 32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Téma kezelése",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jelenlegi státusz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TopicStatusBadge(status = topic.status)
                }

                val holderName = topic.pendingStudents
                    .find { it.student.id == topic.studentId }
                    ?.student
                    ?.name

                if (topic.studentId != null) {
                    Text(
                        text = "Hallgató: ${holderName ?: topic.studentId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Téma címe") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Részletes leírás") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    maxLines = 5
                )

                val grade = finalGrade
                OutlinedTextField(
                    value = grade?.toString().orEmpty(),
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        val parsed = digits.toIntOrNull()
                        if (digits.isEmpty() || parsed in 1..5) {
                            finalGrade = parsed
                        }
                    },
                    label = { Text("Végső jegy") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = grade != null && grade !in 1..5,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            GradeStepButton(
                                icon = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Jegy növelése",
                                enabled = grade == null || grade < 5,
                                onClick = {
                                    val current = finalGrade
                                    finalGrade = if (current == null || current < 1) 1 else (current + 1).coerceAtMost(5)
                                }
                            )
                            GradeStepButton(
                                icon = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Jegy csökkentése",
                                enabled = grade != null && grade > 1,
                                onClick = {
                                    val current = finalGrade ?: return@GradeStepButton
                                    finalGrade = if (current > 5) 5 else (current - 1).coerceAtLeast(1)
                                }
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (!isTitleValid || !isDescriptionValid) {
                    Text(
                        text = "Címet és leírást kötelező megadni!",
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
                        onClick = { onSave(title.trim(), description.trim(), finalGrade) },
                        enabled = isFormValid
                    ) {
                        Text("Módosítás")
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun GradeStepButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .size(20.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled, onClick = onClick)
    )
}
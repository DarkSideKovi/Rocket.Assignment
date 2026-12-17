package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.ApplicationStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import kotlinx.datetime.LocalDateTime

@Composable
fun TopicCard(
    topic: Topic,
    loggedInUser: User,
    userCanApply: Boolean,
    onApplyClick: () -> Unit,
    onUpdateClick: (title: String, description: String, finalGrade: Int?) -> Unit,
    onAddTaskClick: (title: String, desc: String, deadline: LocalDateTime, maxScore: Int) -> Unit,
    onAcceptApplication: (TopicApplication) -> Unit,
    onRejectApplication: (TopicApplication) -> Unit
) {

    var showManageDialog by remember { mutableStateOf(false) }
    var showNewTaskDialog by remember { mutableStateOf(false) }
    var showTopicDetailsDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopicStatusBadge(status = topic.status)
                    val category = topic.category
                    if (!category.isNullOrBlank()) {
                        TopicCategoryChip(
                            category = category,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                }

                topic.finalGrade?.let { grade ->
                    FinalGradeChip(
                        grade = grade,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textDecoration = if (topic.status == TopicStatus.CLOSED) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = topic.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.End
            ) {
                val isConsultant = loggedInUser is Consultant
                val userApplication = topic.pendingStudents.find { it.student.id == loggedInUser.id && it.status == ApplicationStatus.PENDING }
                if (!isConsultant && topic.status == TopicStatus.AVAILABLE && userCanApply) {
                    Button(
                        onClick = onApplyClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        enabled = userApplication == null
                    ) {
                        Text(
                            text = if(userApplication == null) "Jelentkezés" else "Jelentkezés leadva"
                        )
                    }
                } else if (isConsultant && topic.consultantId == loggedInUser.id) {
                    OutlinedButton(
                        modifier = Modifier.padding(3.dp),
                        onClick = { showTopicDetailsDialog = true }
                    ) {
                        Text(
                            text = "Részletek megtekintése",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if(topic.status == TopicStatus.TAKEN) {
                        OutlinedButton(
                            modifier = Modifier.padding(3.dp),
                            onClick = { showNewTaskDialog = true }
                        ) {
                            Text(
                                text = "Feladat kiírása",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        modifier = Modifier.padding(3.dp),
                        onClick = { showManageDialog = true }
                    ) {
                        Text(
                            text = "Kezelés",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showManageDialog) {
        ManageTopicDialog(
            topic = topic,
            onDismiss = { showManageDialog = false },
            onSave = { newTitle, newDesc, grade ->
                onUpdateClick(newTitle, newDesc, grade)
                showManageDialog = false
            }
        )
    }

    if(showNewTaskDialog) {
        AddTaskDialog(
            onDismiss = { showNewTaskDialog = false },
            onSave = { title, desc, date, time, maxScore ->
                onAddTaskClick(title, desc, LocalDateTime(date, time), maxScore)
                showNewTaskDialog = false
            }
        )
    }

    if(showTopicDetailsDialog) {
        TopicDetailsDialog(
            topic = topic,
            onDismiss = { showTopicDetailsDialog = false },
            onAcceptApplication = onAcceptApplication,
            onRejectApplication = onRejectApplication
        )
    }
}

@Composable
fun TopicStatusBadge(status: TopicStatus) {
    val backgroundColor = if (status == TopicStatus.AVAILABLE) {
        Color(0xFF2E7D32).copy(alpha = 0.2f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    }

    val textColor = if (status == TopicStatus.AVAILABLE) {
        Color(0xFFA5D6A7)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusText = if (status == TopicStatus.AVAILABLE) "ELÉRHETŐ" else "KIADVA"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = statusText,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TopicCategoryChip(category: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = category,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FinalGradeChip(grade: Int, modifier: Modifier = Modifier) {
    val textColor = when (grade) {
        1 -> Color(0xFFEF9A9A)
        2 -> Color(0xFFFFAB91)
        3 -> Color(0xFFFFE082)
        4 -> Color(0xFFC5E1A5)
        else -> Color(0xFFA5D6A7)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(textColor.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = grade.toString(),
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}
package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import kotlinx.datetime.LocalDateTime

fun LazyListScope.TopicListView(
    topics: List<Topic>,
    loggedInUser: User,
    isConsultant: Boolean,
    userCanApply: Boolean,
    groupByCategory: Boolean,
    groupBySubject: Boolean,
    onApplyClick: (Topic) -> Unit,
    onUpdateClick: (topic: Topic, title: String, description: String, finalGrade: Int?) -> Unit,
    onAddTaskClick: (topic: Topic, title: String, description: String, deadline: LocalDateTime, maxScore: Int) -> Unit,
    onAcceptApplication: (TopicApplication) -> Unit,
    onRejectApplication: (TopicApplication) -> Unit,
) {
    fun show(title: String, sectionTopics: List<Topic>) {
        section(
            title = title,
            topics = sectionTopics,
            loggedInUser = loggedInUser,
            userCanApply = userCanApply,
            onApplyClick = onApplyClick,
            onUpdateClick = onUpdateClick,
            onAddTaskClick = onAddTaskClick,
            onAcceptApplication = onAcceptApplication,
            onRejectApplication = onRejectApplication
        )
    }

    if (groupByCategory) {
        val grouped = topics.groupBy { topic ->
            topic.category?.takeIf { it.isNotBlank() } ?: "Nincs kategória"
        }
        grouped.keys
            .sortedWith(compareBy<String> { it == "Nincs kategória" }.thenBy { it })
            .forEach { category ->
                show(category, grouped.getValue(category).sortedBy { it.status })
            }
        return
    }

    if (groupBySubject) {
        val grouped = topics.groupBy { topic ->
            topic.subject.takeIf { it.isNotBlank() } ?: "Nincs tárgy"
        }
        grouped.keys
            .sortedWith(compareBy<String> { it == "Nincs tárgy" }.thenBy { it })
            .forEach { subject ->
                show(subject, grouped.getValue(subject).sortedBy { it.status })
            }
        return
    }

    if (!isConsultant) {
        show("Elérhető témák", topics.sortedBy { it.status })
        return
    }

    show(
        "Általad vezetett témák",
        topics.filter { it.consultantId == loggedInUser.id }.sortedBy { it.status }
    )
    show(
        "Egyéb témák",
        topics.filter { it.consultantId != loggedInUser.id }.sortedBy { it.status }
    )
}

private fun LazyListScope.section(
    title: String,
    topics: List<Topic>,
    loggedInUser: User,
    userCanApply: Boolean,
    onApplyClick: (Topic) -> Unit,
    onUpdateClick: (topic: Topic, title: String, description: String, finalGrade: Int?) -> Unit,
    onAddTaskClick: (topic: Topic, title: String, description: String, deadline: LocalDateTime, maxScore: Int) -> Unit,
    onAcceptApplication: (TopicApplication) -> Unit,
    onRejectApplication: (TopicApplication) -> Unit,
) {
    if (topics.isEmpty()) return

    item {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
    }
    items(topics, key = { it.id }) { topic ->
        ListedTopicCard(
            topic = topic,
            loggedInUser = loggedInUser,
            userCanApply = userCanApply,
            onApplyClick = onApplyClick,
            onUpdateClick = onUpdateClick,
            onAddTaskClick = onAddTaskClick,
            onAcceptApplication = onAcceptApplication,
            onRejectApplication = onRejectApplication
        )
    }
}

@Composable
private fun ListedTopicCard(
    topic: Topic,
    loggedInUser: User,
    userCanApply: Boolean,
    onApplyClick: (Topic) -> Unit,
    onUpdateClick: (topic: Topic, title: String, description: String, finalGrade: Int?) -> Unit,
    onAddTaskClick: (topic: Topic, title: String, description: String, deadline: LocalDateTime, maxScore: Int) -> Unit,
    onAcceptApplication: (TopicApplication) -> Unit,
    onRejectApplication: (TopicApplication) -> Unit,
) {
    TopicCard(
        topic = topic,
        loggedInUser = loggedInUser,
        userCanApply = userCanApply,
        onApplyClick = { onApplyClick(topic) },
        onUpdateClick = { newTitle, newDesc, grade ->
            onUpdateClick(topic, newTitle, newDesc, grade)
        },
        onAddTaskClick = { title, desc, deadline, maxScore ->
            onAddTaskClick(topic, title, desc, deadline, maxScore)
        },
        onAcceptApplication = onAcceptApplication,
        onRejectApplication = onRejectApplication
    )
}

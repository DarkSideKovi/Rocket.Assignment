package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.CommentViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CommentsSection(
    targetId: String,
    targetType: TargetType,
    modifier: Modifier = Modifier,
    commentViewModel: CommentViewModel = koinViewModel(key = "$targetType-$targetId"),
    userViewModel: UserViewModel = koinViewModel()
) {
    val commentUiState by commentViewModel.uiState.collectAsState()
    val userUiState by userViewModel.uiState.collectAsState()
    var inputText by remember(targetId) { mutableStateOf("") }
    var waitingForSend by remember(targetId) { mutableStateOf(false) }
    var sawSending by remember(targetId) { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val commentError = commentUiState.error
    val showErrorInThread = commentUiState.comments.isEmpty() && commentError != null && inputText.isBlank()

    LaunchedEffect(targetId) {
        commentViewModel.loadComments(targetId, targetType)
    }
    LaunchedEffect(commentUiState.comments.size) {
        if (commentUiState.comments.isNotEmpty()) {
            listState.animateScrollToItem(commentUiState.comments.size - 1)
        }
    }
    LaunchedEffect(commentUiState.isSending, waitingForSend) {
        if (!waitingForSend) return@LaunchedEffect
        if (commentUiState.isSending) {
            sawSending = true
        } else if (sawSending) {
            if (commentUiState.error == null) {
                inputText = ""
            }
            waitingForSend = false
            sawSending = false
        }
    }
    LaunchedEffect(Unit) {
        if(userUiState.user == null) {
            userViewModel.loadCurrentUserProfile()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(12.dp)
    ) {
        Text(
            text = "Beszélgetés",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if(commentUiState.isLoading || userUiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    strokeWidth = 2.dp
                )
            } else if (commentUiState.comments.isEmpty()) {
                Text(
                    text = if (showErrorInThread) commentError.orEmpty() else "Még nincs komment. Írd meg az elsőt!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (showErrorInThread) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                                .padding(bottom = 16.dp)
                                .align(Alignment.Center)
                )
            } else if(userUiState.user != null) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp, end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom)
                ) {
                    items(commentUiState.comments, key = { it.id }) { comment ->
                        CommentBubble(
                            comment = comment,
                            isMine = comment.authorId == userUiState.user!!.id
                        )
                    }
                }
            }
        }

        if(userUiState.user != null) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Írj egy kommentet...") },
                        modifier = Modifier
                            .weight(1f),
                        shape = RoundedCornerShape(15.dp),
                        enabled = !commentUiState.isSending,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledIconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                val newComment = Comment(
                                    targetId = targetId,
                                    targetType = targetType,
                                    authorId = userUiState.user!!.id,
                                    content = inputText.trim()
                                )
                                commentViewModel.addComment(newComment)
                                waitingForSend = true
                            }
                        },
                        enabled = inputText.isNotBlank() && !commentUiState.isSending,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        if (commentUiState.isSending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Default.Send, contentDescription = "Küldés")
                        }
                    }
                }
                if (commentError != null && !showErrorInThread) {
                    Text(
                        text = commentError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.presentation.state.ChatUiState
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.ChatViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.ChatPartnerCard
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InboxScreen(
    chatViewModel: ChatViewModel = koinViewModel(),
    userViewModel: UserViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject()
) {
    val chatState by chatViewModel.uiState.collectAsState()
    val userState by userViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if(userState.user == null) userViewModel.loadCurrentUserProfile()
    }

    val loggedInUserId by sessionManager.loggedInUserId.collectAsState()

    LaunchedEffect(loggedInUserId) {
        val userId = loggedInUserId
        if (userId != null) {
            chatViewModel.loadPartnerList(userId)
            chatViewModel.connect(userId)
        }
    }

    LaunchedEffect(chatState.selectedPartner?.partner?.id) {
        if( userState.user != null && chatState.selectedPartner != null ) {
            chatViewModel.loadMessagesBetween(
                userState.user!!.id,
                chatState.selectedPartner!!.partner.id
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val partnerListError = chatState.error
        if(userState.isLoading || chatState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else if(partnerListError != null && chatState.inboxPartners.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Hiba",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 32.dp)
                )
                Text(
                    text = partnerListError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Button(
                    onClick = { chatViewModel.loadPartnerListForLoggedInUser() },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("Újrapróbálkozás")
                }
            }
        } else if(chatState.inboxPartners.isNotEmpty() && userState.user != null) {

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isCompactScreen = maxWidth < 600.dp

                Column(modifier = Modifier.fillMaxSize()) {
                    if (!isCompactScreen || chatState.selectedPartner == null) {
                        Text(
                            text = "Üzenetek",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    if (partnerListError != null) {
                        Text(
                            text = partnerListError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    if (isCompactScreen) {
                        if (chatState.selectedPartner == null) {
                            InboxPartnerList(
                                partners = chatState.inboxPartners,
                                onPartnerSelected = { chatViewModel.selectPartner(it) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            InboxChatArea(
                                chatState = chatState,
                                user = userState.user!!,
                                chatViewModel = chatViewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            InboxPartnerList(
                                partners = chatState.inboxPartners,
                                onPartnerSelected = { chatViewModel.selectPartner(it) },
                                modifier = Modifier.weight(1f)
                            )
                            
                            if (chatState.selectedPartner != null) {
                                InboxChatArea(
                                    chatState = chatState,
                                    user = userState.user!!,
                                    chatViewModel = chatViewModel,
                                    modifier = Modifier.weight(3f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Nincsenek még beszélgetéseid.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InboxPartnerList(
    partners: List<ChatPartner>,
    onPartnerSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(partners, key = { it.partner.id }) { partner ->
            ChatPartnerCard(
                partner = partner,
                onClick = { onPartnerSelected(partner.partner.id) }
            )
        }
    }
}

@Composable
private fun InboxChatArea(
    chatState: ChatUiState,
    user: User,
    chatViewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if(chatState.isMessagesLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if(chatState.error != null && chatState.messages.isEmpty()) {
            Text(text = "Failed to load chat: ${chatState.error}")
        } else {
            val partner = chatState.selectedPartner!!
            ChatScreen(
                user = user,
                partner = partner,
                messages = chatState.messages,
                onMessageSend = { chatMsg ->
                    chatViewModel.sendMessage(user.id, partner.partner.id, chatMsg)
                },
                onChatClose = { chatViewModel.selectPartner(null) }
            )
        }
    }
}
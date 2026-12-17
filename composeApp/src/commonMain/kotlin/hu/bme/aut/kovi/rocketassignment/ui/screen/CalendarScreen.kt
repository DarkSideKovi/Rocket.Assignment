package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.libs.getMidnightISOString
import hu.bme.aut.kovi.rocketassignment.libs.toUiString
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.CalendarViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.AddConsultationDialog
import hu.bme.aut.kovi.rocketassignment.ui.components.ConsultationSlotCard
import hu.bme.aut.kovi.rocketassignment.ui.components.DaySelectorCard
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun CalendarScreen(
    userViewModel: UserViewModel = koinViewModel(),
    calendarViewModel: CalendarViewModel = koinViewModel()
) {
    val userState by userViewModel.uiState.collectAsState()
    val calendarState by calendarViewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    LaunchedEffect(calendarState.upComingDays) {
        if (selectedDate == null && calendarState.upComingDays.isNotEmpty()) {
            selectedDate = calendarState.upComingDays.first()
        }
    }

    LaunchedEffect(userState.user?.id) {
        if (userState.user == null) {
            userViewModel.loadCurrentUserProfile()
        } else {
            calendarViewModel.loadNextDays()
            calendarViewModel.loadNextConsultations()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if ((calendarState.isLoading || userState.isLoading) && calendarState.upComingDays.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        else if (calendarState.error != null && calendarState.upComingDays.isEmpty()) {
            Text(
                text = "Hiba történt: ${calendarState.error}"
            )
        } else if(!calendarState.upComingDays.isEmpty() && userState.user != null) {
            val activeDate = selectedDate ?: calendarState.upComingDays.first()
            val selectedInstantStart = Instant.parse(activeDate.getMidnightISOString())
            val selectedInstantEnd = Instant.parse(activeDate.plus(1, DateTimeUnit.DAY).getMidnightISOString())
            val slotsForSelectedDate = calendarState.upComingConsultations.filter {
                it.startTime >= selectedInstantStart && it.endTime <= selectedInstantEnd
            }

            Scaffold(
                containerColor = Color.Transparent,
                floatingActionButton = {
                    if(userState.user is Consultant) {
                        ExtendedFloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Default.Add, contentDescription = "Új") },
                            text = { Text("Új időpont") }
                        )
                    }
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    Text(
                        text = "Konzultációs Időpontok",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                    )

                    Text(
                        text = activeDate.toUiString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    if (calendarState.error != null) {
                        Text(
                            text = calendarState.error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(calendarState.upComingDays, key = { it.toEpochDays() }) { day ->
                            DaySelectorCard(
                                day = day,
                                isSelected = day == activeDate,
                                onClick = { selectedDate = day }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (slotsForSelectedDate.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Erre a napra nincsenek időpontok.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                        ) {
                            items(slotsForSelectedDate, key = { it.id }) { slot ->
                                ConsultationSlotCard(
                                    slot = slot,
                                    isConsultant = userState.user is Consultant,
                                    onReserveClick = { calendarViewModel.reserveConsultationSlot(slot, userState.user!!.id) }
                                )
                            }
                        }
                    }
                }

                if(showAddDialog) {
                    AddConsultationDialog(
                        selectedDate = activeDate,
                        onDismiss = { showAddDialog = false },
                        onSave = { title, startTime, endTime, location ->
                            calendarViewModel.addConsultation(
                                title, startTime, endTime, location, activeDate, userState.user!!
                            )
                            showAddDialog = false
                        }
                    )
                }
            }
        }
        else {
            Text(text = "Üres lista")
        }
    }
}
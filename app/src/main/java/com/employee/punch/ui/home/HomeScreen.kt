package com.employee.punch.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.employee.punch.data.local.UserPrefs
import com.employee.punch.navigation.Routes
import com.employee.punch.ui.components.DonutChartReal
import com.employee.punch.ui.components.FreezeOverlay
import com.employee.punch.ui.components.PrimaryButton
import com.employee.punch.ui.components.TopBar
import com.employee.punch.ui.theme.Primary
import com.employee.punch.util.PunchTimerManager

@Composable
fun HomeScreen(
    navController: NavController,
    vm: HomeViewModel = viewModel()
) {
    val prefs = UserPrefs(LocalContext.current)

    val remaining by PunchTimerManager.remainingTime.collectAsState()
    val isWarning by PunchTimerManager.isWarning.collectAsState()
    val isPunchRequired by PunchTimerManager.isPunchRequired.collectAsState()
    val weekly by vm.weeklyCounts.collectAsState()

    BackHandler {
        (navController.context as? android.app.Activity)?.finish()
    }

    var punchButtonRect by remember { mutableStateOf<Rect?>(null) }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(14.dp))

            // Modern App Bar
            TopBar(
                title = "Dashboard",
                onLogout = {
                    prefs.logout()
                    PunchTimerManager.stopTimer()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            /** NEXT PUNCH CARD */
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                val minutes = (remaining / 1000) / 60
                val seconds = (remaining / 1000) % 60
                val timeColor = if (isWarning) Color(0xFFFF9800) else Primary

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Next Punch In",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        "%02d:%02d".format(minutes, seconds),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = timeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            /** PUNCH NOW button */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords ->
                        punchButtonRect = coords.boundsInParent()
                    }
            ) {
                PrimaryButton(
                    text = "Punch Now",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        navController.navigate(Routes.PUNCH)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            /** WEEKLY ACTIVITY CARD */
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Weekly Activity", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(20.dp))

                    DonutChartReal(values = weekly)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            /** VIEW ROUTE button */
            PrimaryButton(
                text = "View Route",
                icon = Icons.Default.LocationOn,
                modifier = Modifier.fillMaxWidth(),
                onClick = { navController.navigate(Routes.SELECT_PUNCHES) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        /** FREEZE LAYER */
        AnimatedVisibility(
            visible = isPunchRequired,
            enter = fadeIn()
        ) {
//            FreezeOverlay(punchButtonRect)
            FreezeOverlay(
                onPunch = {
                    // navigate to the punch screen (or trigger your punch action)
                    navController.navigate(Routes.PUNCH)
                }
            )
        }
    }
}

package com.neverland.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingPanelCompose(viewModel: OverlayViewModel = viewModel()) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Geral", "Funções", "Configurações")

    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF2C2C2C))) {
        TabRow(selectedTabIndex = selectedTabIndex, containerColor = Color(0xFF1E1E1E)) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, color = Color.White) }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> GeneralTabContent(viewModel)
            1 -> FunctionsTabContent(viewModel)
            2 -> SettingsTabContent(viewModel)
        }
    }
}

@Composable
fun GeneralTabContent(viewModel: OverlayViewModel) {
    val infiniteCabalaCount by viewModel.infiniteCabalaCount.collectAsState(initial = 0)
    val sapphiresCount by viewModel.sapphiresCount.collectAsState(initial = 0)

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Cabala Infinita: $infiniteCabalaCount", color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.incrementInfiniteCabala() }) {
            Text("Adicionar Cabala")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.resetInfiniteCabala() }) {
            Text("Resetar Cabala")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Safiras: $sapphiresCount", color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.incrementSapphires() }) {
            Text("Adicionar Safira")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.resetSapphires() }) {
            Text("Resetar Safiras")
        }
    }
}

@Composable
fun FunctionsTabContent(viewModel: OverlayViewModel) {
    val timerValue by viewModel.timerValue.collectAsState(initial = 0L)
    val eventCount by viewModel.eventCount.collectAsState(initial = 0)

    val minutes = TimeUnit.MILLISECONDS.toMinutes(timerValue)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(timerValue) - TimeUnit.MINUTES.toSeconds(minutes)

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Timer: %02d:%02d".format(minutes, seconds), color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Row {
            Button(onClick = { viewModel.startTimer(60000L) }) { // 1 minute timer
                Text("Iniciar Timer (1min)")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.stopTimer() }) {
                Text("Parar Timer")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = { viewModel.resetTimer() }) {
                Text("Resetar Timer")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Eventos Simulados", color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { viewModel.simulateEvent() }) {
            Text("Simular Evento")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Eventos Simulados: $eventCount", color = Color.White)
    }
}

@Composable
fun SettingsTabContent(viewModel: OverlayViewModel) {
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState(initial = false)
    val discreetModeEnabled by viewModel.discreetModeEnabled.collectAsState(initial = false)

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Configurações", color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Notificações", color = Color.White)
            Switch(checked = notificationsEnabled, onCheckedChange = { viewModel.setNotificationsEnabled(it) })
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Modo Discreto", color = Color.White)
            Switch(checked = discreetModeEnabled, onCheckedChange = { viewModel.setDiscreetModeEnabled(it) })
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(value = 0.5f, onValueChange = { /* TODO: Implement opacity adjustment */ })
        Text("Ajustar Opacidade do Overlay", color = Color.White)
    }
}

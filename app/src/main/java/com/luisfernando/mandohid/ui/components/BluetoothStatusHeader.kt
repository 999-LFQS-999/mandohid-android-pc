package com.luisfernando.mandohid.ui.components

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisfernando.mandohid.bluetooth.BluetoothHidManager
import com.luisfernando.mandohid.ui.MainViewModel
import com.luisfernando.mandohid.ui.theme.DarkCard
import com.luisfernando.mandohid.ui.theme.NeonCyan
import com.luisfernando.mandohid.ui.theme.NeonGreen

@SuppressLint("MissingPermission")
@Composable
fun BluetoothStatusHeader(viewModel: MainViewModel) {
    val context = LocalContext.current
    val state by viewModel.connectionState.collectAsState()
    var showDevicePicker by remember { mutableStateOf(false) }

    val (statusText, statusColor) = when (val s = state) {
        is BluetoothHidManager.ConnectionState.Connected -> {
            val deviceName = try { s.device.name ?: s.device.address } catch (e: Exception) { s.device.address }
            Pair("BT Conectado: $deviceName", NeonGreen)
        }
        is BluetoothHidManager.ConnectionState.Registered -> {
            Pair("Bluetooth HID Listo (Mouse/Teclado)", NeonCyan)
        }
        is BluetoothHidManager.ConnectionState.Initializing -> {
            Pair("Inicializando Bluetooth...", Color(0xFFFFD600))
        }
        is BluetoothHidManager.ConnectionState.Disabled -> {
            Pair("Bluetooth Desactivado", Color(0xFFFF5252))
        }
        is BluetoothHidManager.ConnectionState.Error -> {
            Pair(s.message, Color(0xFFFF5252))
        }
    }

    val animatedColor by animateColorAsState(targetValue = statusColor, label = "statusColor")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkCard)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(animatedColor)
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = Color.White
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Bluetooth visible activado", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    modifier = Modifier.size(width = 100.dp, height = 30.dp)
                ) {
                    Text("Visibilidad", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                if (state is BluetoothHidManager.ConnectionState.Registered) {
                    Button(
                        onClick = { showDevicePicker = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.size(width = 100.dp, height = 30.dp)
                    ) {
                        Text("Conectar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }

    // Paired PC Device Selection Dialog & Instructions
    if (showDevicePicker) {
        val pairedDevices = viewModel.getBondedDevices()

        AlertDialog(
            onDismissRequest = { showDevicePicker = false },
            title = { Text("Conexión Bluetooth Mouse/Teclado", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E2838))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "📌 CONSEJO IMPORTANTE:\nComo este celular actúa como periférico (Mouse/Teclado), la forma más rápida y sin errores de conectarlo es DESDE LA PC:\n1. Presiona 'Visibilidad' en la app.\n2. En tu PC ve a Configuración de Windows -> Bluetooth -> Agregar dispositivo -> Selecciona tu celular.",
                            fontSize = 11.sp,
                            color = NeonCyan,
                            lineHeight = 15.sp
                        )
                    }

                    if (pairedDevices.isNotEmpty()) {
                        Text("O selecciona tu PC vinculada:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.size(width = 280.dp, height = 150.dp)
                        ) {
                            items(pairedDevices) { device ->
                                val deviceName = try { device.name ?: device.address } catch (e: Exception) { device.address }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF242A36))
                                    .clickable {
                                        viewModel.connectToDevice(device)
                                        showDevicePicker = false
                                    }
                                    .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(deviceName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                        Text(device.address, color = Color.Gray, fontSize = 10.sp)
                                    }
                                    Text("Conectar", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDevicePicker = false }) {
                    Text("Cerrar", color = NeonCyan)
                }
            },
            containerColor = DarkCard
        )
    }
}

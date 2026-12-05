package com.luisfernando.mandohid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisfernando.mandohid.bluetooth.HidConstants
import com.luisfernando.mandohid.ui.MainViewModel
import com.luisfernando.mandohid.ui.theme.DarkBackground
import com.luisfernando.mandohid.ui.theme.DarkCard
import com.luisfernando.mandohid.ui.theme.DarkSurface
import com.luisfernando.mandohid.ui.theme.NeonCyan

@Composable
fun KeyboardScreen(viewModel: MainViewModel) {
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "TECLADO & MACROS DE SISTEMA",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 15.sp
        )

        // Text Sender Input Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe texto para enviar a PC...", color = Color.Gray, fontSize = 13.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = {
                    if (textInput.isNotEmpty()) {
                        viewModel.sendTextSequence(textInput)
                        textInput = ""
                    }
                },
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.Black)
            }
        }

        // System Macros Row
        Text(
            text = "⚡ SISTEMA & NAVEGACIÓN",
            color = NeonCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                MacroButton("🪟 Windows") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_GUI, HidConstants.KEY_NONE)
                }
            }
            item {
                MacroButton("🔒 Bloquear PC") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_GUI, HidConstants.KEY_L)
                }
            }
            item {
                MacroButton("⚙️ Task Manager") {
                    viewModel.sendMacro(
                        (HidConstants.MOD_LEFT_CTRL.toInt() or HidConstants.MOD_LEFT_SHIFT.toInt()).toByte(),
                        HidConstants.KEY_ESC
                    )
                }
            }
            item {
                MacroButton("📸 Captura") {
                    viewModel.sendMacro(
                        (HidConstants.MOD_LEFT_GUI.toInt() or HidConstants.MOD_LEFT_SHIFT.toInt()).toByte(),
                        HidConstants.KEY_S
                    )
                }
            }
            item {
                MacroButton("❌ Cerrar Ventana") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_ALT, HidConstants.KEY_F4)
                }
            }
        }

        // Editing Macros Row
        Text(
            text = "📝 EDICIÓN & DOCUMENTOS",
            color = NeonCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                MacroButton("Copiar (Ctrl+C)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_C)
                }
            }
            item {
                MacroButton("Pegar (Ctrl+V)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_V)
                }
            }
            item {
                MacroButton("Deshacer (Ctrl+Z)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_Z)
                }
            }
            item {
                MacroButton("Rehacer (Ctrl+Y)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_Y)
                }
            }
            item {
                MacroButton("Guardar (Ctrl+S)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_S)
                }
            }
            item {
                MacroButton("Seleccionar Todo (Ctrl+A)") {
                    viewModel.sendMacro(HidConstants.MOD_LEFT_CTRL, HidConstants.KEY_A)
                }
            }
        }

        // Action Keys Row (Enter, Esc, Backspace, Space, Tab)
        Text(
            text = "⌨️ TECLAS DE ACCIÓN",
            color = NeonCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroButton("ESC", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_ESC)
            }
            MacroButton("TAB", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_TAB)
            }
            MacroButton("BORRAR", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_BACKSPACE)
            }
            MacroButton("ENTER", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_ENTER)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroButton("ESPACIO", modifier = Modifier.weight(2f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_SPACE)
            }
            MacroButton("▲", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_UP)
            }
            MacroButton("▼", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_DOWN)
            }
            MacroButton("◄", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_LEFT)
            }
            MacroButton("►", modifier = Modifier.weight(1f)) {
                viewModel.sendKeyPress(0, HidConstants.KEY_RIGHT)
            }
        }
    }
}

@Composable
fun MacroButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DarkCard)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

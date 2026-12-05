package com.luisfernando.mandohid.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisfernando.mandohid.bluetooth.HidConstants
import com.luisfernando.mandohid.ui.MainViewModel
import com.luisfernando.mandohid.ui.theme.DarkBackground
import com.luisfernando.mandohid.ui.theme.DarkCard
import com.luisfernando.mandohid.ui.theme.NeonCyan
import com.luisfernando.mandohid.ui.theme.NeonGreen
import com.luisfernando.mandohid.wifi.ConnectionMode
import kotlin.math.roundToInt
import kotlin.math.sqrt

// Xbox Official Theme Colors
val XboxBtnA = Color(0xFF4CAF50)
val XboxBtnB = Color(0xFFF44336)
val XboxBtnX = Color(0xFF2196F3)
val XboxBtnY = Color(0xFFFFC107)

data class ControlInfo(val id: String, val name: String, val defaultX: Float, val defaultY: Float)

val ALL_GAMEPAD_CONTROLS = listOf(
    ControlInfo("left_stick", "Stick Analógico Izquierdo", 30f, 180f),
    ControlInfo("right_stick", "Stick Analógico Derecho", 360f, 390f),
    ControlInfo("btn_a", "Botón A (Verde)", 420f, 220f),
    ControlInfo("btn_b", "Botón B (Rojo)", 470f, 170f),
    ControlInfo("btn_x", "Botón X (Azul)", 370f, 170f),
    ControlInfo("btn_y", "Botón Y (Amarillo)", 420f, 120f),
    ControlInfo("dpad_up", "D-Pad Arriba", 80f, 340f),
    ControlInfo("dpad_down", "D-Pad Abajo", 80f, 440f),
    ControlInfo("dpad_left", "D-Pad Izquierda", 30f, 390f),
    ControlInfo("dpad_right", "D-Pad Derecha", 130f, 390f),
    ControlInfo("btn_lb", "Bumper LB", 140f, 30f),
    ControlInfo("btn_lt", "Gatillo LT", 210f, 30f),
    ControlInfo("btn_rt", "Gatillo RT", 290f, 30f),
    ControlInfo("btn_rb", "Bumper RB", 360f, 30f),
    ControlInfo("btn_view", "Botón View (Back)", 200f, 300f),
    ControlInfo("btn_xbox", "Botón Xbox (Guide)", 260f, 300f),
    ControlInfo("btn_menu", "Botón Menu (Start)", 320f, 300f)
)

@Composable
fun GamepadScreen(viewModel: MainViewModel) {
    val isEditMode by viewModel.isEditMode.collectAsState()
    val isFullScreen by viewModel.isGamepadFullScreen.collectAsState()
    val pcIpAddress by viewModel.pcIpAddress.collectAsState()
    val connectionMode by viewModel.connectionMode.collectAsState()

    var selectedControlId by remember { mutableStateOf<String?>(null) }
    var showAddControlsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Top Toolbar & Connection Mode Bar
        if (!isFullScreen || isEditMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditMode) "MODO EDICIÓN (Toca controles)" else "MANDO XBOX PERSONALIZADO",
                        color = if (isEditMode) Color(0xFFFFD600) else NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isEditMode) {
                            Button(
                                onClick = { showAddControlsDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Agregar", modifier = Modifier.size(14.dp))
                                Text("Agregar", fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp))
                            }

                            OutlinedButton(
                                onClick = { viewModel.resetGamepadLayout() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252)),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = "Reset", modifier = Modifier.size(14.dp))
                                Text("Reset", fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp))
                            }
                        } else {
                            Button(
                                onClick = { viewModel.toggleGamepadFullScreen() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242A36)),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFullScreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = "Pantalla Completa",
                                    modifier = Modifier.size(14.dp),
                                    tint = Color.White
                                )
                                Text(if (isFullScreen) "Salir" else "Full", fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp))
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.toggleEditMode()
                                if (!isEditMode) selectedControlId = null
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEditMode) NeonGreen else NeonCyan
                            ),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Icon(
                                if (isEditMode) Icons.Default.Save else Icons.Default.Edit,
                                contentDescription = "Editar",
                                modifier = Modifier.size(14.dp),
                                tint = Color.Black
                            )
                            Text(if (isEditMode) "Guardar" else "Editar", fontSize = 10.sp, color = Color.Black, modifier = Modifier.padding(start = 2.dp))
                        }
                    }
                }

                // Connection Mode Selector (Cable USB 0ms vs WiFi)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.setConnectionMode(ConnectionMode.USB_CABLE) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (connectionMode == ConnectionMode.USB_CABLE) NeonGreen else Color.Transparent,
                                contentColor = if (connectionMode == ConnectionMode.USB_CABLE) Color.Black else Color.White
                            ),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("⚡ Cable USB (0ms)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.setConnectionMode(ConnectionMode.WIFI) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (connectionMode == ConnectionMode.WIFI) NeonCyan else Color.Transparent,
                                contentColor = if (connectionMode == ConnectionMode.WIFI) Color.Black else Color.White
                            ),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Text("📡 WiFi", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (connectionMode == ConnectionMode.WIFI) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("IP PC:", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = pcIpAddress,
                                onValueChange = { viewModel.updatePcIpAddress(it) },
                                modifier = Modifier.size(width = 115.dp, height = 36.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = DarkBackground,
                                    unfocusedContainerColor = DarkBackground,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                singleLine = true
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.sendTestPing() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Probar", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }

        // Main Gamepad Canvas with 17 Standalone Individual Draggable Controls
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // Floating Exit FullScreen Button
            if (isFullScreen && !isEditMode) {
                Button(
                    onClick = { viewModel.toggleGamepadFullScreen() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xAA161B22))
                ) {
                    Icon(Icons.Default.FullscreenExit, contentDescription = "Salir", modifier = Modifier.size(16.dp))
                    Text("Salir Fullscreen", fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
                }
            }

            // 1. Left Stick
            DraggableControlWrapper(
                controlId = "left_stick", defaultX = 30f, defaultY = 180f,
                isEditMode = isEditMode, isSelected = selectedControlId == "left_stick",
                onSelect = { selectedControlId = "left_stick" }, viewModel = viewModel
            ) {
                AnalogJoystick("Stick Izq") { x, y -> viewModel.updateLeftStick(x, y) }
            }

            // 2. Right Stick
            DraggableControlWrapper(
                controlId = "right_stick", defaultX = 360f, defaultY = 390f,
                isEditMode = isEditMode, isSelected = selectedControlId == "right_stick",
                onSelect = { selectedControlId = "right_stick" }, viewModel = viewModel
            ) {
                AnalogJoystick("Stick Der") { x, y -> viewModel.updateRightStick(x, y) }
            }

            // 3..6 Action Buttons A, B, X, Y
            DraggableControlWrapper("btn_a", 420f, 220f, isEditMode, selectedControlId == "btn_a", { selectedControlId = "btn_a" }, viewModel) {
                SingleGamepadButton("A", XboxBtnA) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_CROSS, pressed) }
            }
            DraggableControlWrapper("btn_b", 470f, 170f, isEditMode, selectedControlId == "btn_b", { selectedControlId = "btn_b" }, viewModel) {
                SingleGamepadButton("B", XboxBtnB) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_CIRCLE, pressed) }
            }
            DraggableControlWrapper("btn_x", 370f, 170f, isEditMode, selectedControlId == "btn_x", { selectedControlId = "btn_x" }, viewModel) {
                SingleGamepadButton("X", XboxBtnX) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_SQUARE, pressed) }
            }
            DraggableControlWrapper("btn_y", 420f, 120f, isEditMode, selectedControlId == "btn_y", { selectedControlId = "btn_y" }, viewModel) {
                SingleGamepadButton("Y", XboxBtnY) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_TRIANGLE, pressed) }
            }

            // 7..10 D-Pad Independent Arrows
            DraggableControlWrapper("dpad_up", 80f, 340f, isEditMode, selectedControlId == "dpad_up", { selectedControlId = "dpad_up" }, viewModel) {
                SingleGamepadButton("▲") { pressed -> viewModel.updateDPad(if (pressed) HidConstants.HAT_UP else HidConstants.HAT_CENTER) }
            }
            DraggableControlWrapper("dpad_down", 80f, 440f, isEditMode, selectedControlId == "dpad_down", { selectedControlId = "dpad_down" }, viewModel) {
                SingleGamepadButton("▼") { pressed -> viewModel.updateDPad(if (pressed) HidConstants.HAT_DOWN else HidConstants.HAT_CENTER) }
            }
            DraggableControlWrapper("dpad_left", 30f, 390f, isEditMode, selectedControlId == "dpad_left", { selectedControlId = "dpad_left" }, viewModel) {
                SingleGamepadButton("◄") { pressed -> viewModel.updateDPad(if (pressed) HidConstants.HAT_LEFT else HidConstants.HAT_CENTER) }
            }
            DraggableControlWrapper("dpad_right", 130f, 390f, isEditMode, selectedControlId == "dpad_right", { selectedControlId = "dpad_right" }, viewModel) {
                SingleGamepadButton("►") { pressed -> viewModel.updateDPad(if (pressed) HidConstants.HAT_RIGHT else HidConstants.HAT_CENTER) }
            }

            // 11..14 Bumpers & Triggers LB, LT, RT, RB
            DraggableControlWrapper("btn_lb", 140f, 30f, isEditMode, selectedControlId == "btn_lb", { selectedControlId = "btn_lb" }, viewModel) {
                SingleGamepadButton("LB", width = 60.dp, height = 36.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_L1, pressed) }
            }
            DraggableControlWrapper("btn_lt", 210f, 30f, isEditMode, selectedControlId == "btn_lt", { selectedControlId = "btn_lt" }, viewModel) {
                SingleGamepadButton("LT", width = 60.dp, height = 36.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_L2, pressed) }
            }
            DraggableControlWrapper("btn_rt", 280f, 30f, isEditMode, selectedControlId == "btn_rt", { selectedControlId = "btn_rt" }, viewModel) {
                SingleGamepadButton("RT", width = 60.dp, height = 36.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_R2, pressed) }
            }
            DraggableControlWrapper("btn_rb", 350f, 30f, isEditMode, selectedControlId == "btn_rb", { selectedControlId = "btn_rb" }, viewModel) {
                SingleGamepadButton("RB", width = 60.dp, height = 36.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_R1, pressed) }
            }

            // 15..17 System Buttons View, Xbox, Menu
            DraggableControlWrapper("btn_view", 200f, 300f, isEditMode, selectedControlId == "btn_view", { selectedControlId = "btn_view" }, viewModel) {
                SingleGamepadButton("VIEW", width = 55.dp, height = 34.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_SHARE, pressed) }
            }
            DraggableControlWrapper("btn_xbox", 265f, 300f, isEditMode, selectedControlId == "btn_xbox", { selectedControlId = "btn_xbox" }, viewModel) {
                SingleGamepadButton("XBOX", NeonGreen, width = 60.dp, height = 34.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_HOME, pressed) }
            }
            DraggableControlWrapper("btn_menu", 335f, 300f, isEditMode, selectedControlId == "btn_menu", { selectedControlId = "btn_menu" }, viewModel) {
                SingleGamepadButton("MENU", width = 55.dp, height = 34.dp) { pressed -> viewModel.setGamepadButtonState(HidConstants.PS_OPTIONS, pressed) }
            }
        }

        // Bottom Selected Control Customization Bar (Scale & Delete)
        if (isEditMode && selectedControlId != null) {
            val controlId = selectedControlId!!
            val controlInfo = ALL_GAMEPAD_CONTROLS.find { it.id == controlId }
            val layoutState by viewModel.getControlState(controlId).collectAsState()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ajustando: ${controlInfo?.name ?: controlId}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )

                    Button(
                        onClick = {
                            viewModel.saveControlVisibility(controlId, false)
                            selectedControlId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", modifier = Modifier.size(14.dp))
                        Text("Eliminar", fontSize = 10.sp, modifier = Modifier.padding(start = 2.dp))
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Tamaño (${String.format("%.1f", layoutState.scale)}x):", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = layoutState.scale,
                        onValueChange = { viewModel.saveControlScale(controlId, it) },
                        valueRange = 0.5f..2.2f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                }
            }
        }
    }

    // Add Controls Restoration Dialog
    if (showAddControlsDialog) {
        AlertDialog(
            onDismissRequest = { showAddControlsDialog = false },
            title = { Text("Agregar / Mostrar Controles", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ALL_GAMEPAD_CONTROLS) { control ->
                        val layoutState by viewModel.getControlState(control.id, control.defaultX, control.defaultY).collectAsState()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF242A36))
                                .clickable {
                                    viewModel.saveControlVisibility(control.id, !layoutState.isVisible)
                                }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(control.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Checkbox(
                                checked = layoutState.isVisible,
                                onCheckedChange = { isChecked ->
                                    viewModel.saveControlVisibility(control.id, isChecked)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = NeonCyan)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddControlsDialog = false }) {
                    Text("Aceptar", color = NeonCyan)
                }
            },
            containerColor = DarkCard
        )
    }
}

@Composable
fun DraggableControlWrapper(
    controlId: String,
    defaultX: Float,
    defaultY: Float,
    isEditMode: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    viewModel: MainViewModel,
    content: @Composable () -> Unit
) {
    val layoutState by viewModel.getControlState(controlId, defaultX, defaultY).collectAsState()

    var currentOffsetX by remember(layoutState.offsetX) { mutableStateOf(layoutState.offsetX) }
    var currentOffsetY by remember(layoutState.offsetY) { mutableStateOf(layoutState.offsetY) }

    if (layoutState.isVisible) {
        Box(
            modifier = Modifier
                .offset { IntOffset(currentOffsetX.roundToInt(), currentOffsetY.roundToInt()) }
                .scale(layoutState.scale)
                .then(
                    if (isEditMode) {
                        Modifier
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) NeonCyan else Color(0xFFFFD600),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .pointerInput(controlId) {
                                detectDragGestures(
                                    onDragStart = { onSelect() },
                                    onDragEnd = {
                                        viewModel.saveControlOffset(controlId, currentOffsetX, currentOffsetY)
                                    }
                                ) { change: PointerInputChange, dragAmount: Offset ->
                                    change.consume()
                                    currentOffsetX += dragAmount.x
                                    currentOffsetY += dragAmount.y
                                }
                            }
                    } else {
                        Modifier
                    }
                )
        ) {
            content()
        }
    }
}

@Composable
fun AnalogJoystick(
    label: String,
    onStickMove: (xNormalized: Float, yNormalized: Float) -> Unit
) {
    var stickPosition by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .size(140.dp)
            .clip(CircleShape)
            .background(DarkCard)
            .border(2.dp, Color(0xFF2E3846), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    var delta = down.position - center
                    var dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                    val maxDist = size.width / 2f
                    var clampedDelta = if (dist > maxDist) delta * (maxDist / dist) else delta
                    stickPosition = clampedDelta
                    onStickMove(clampedDelta.x / maxDist, clampedDelta.y / maxDist)

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            delta = change.position - center
                            dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                            clampedDelta = if (dist > maxDist) delta * (maxDist / dist) else delta
                            stickPosition = clampedDelta
                            onStickMove(clampedDelta.x / maxDist, clampedDelta.y / maxDist)
                        }
                    } while (change.pressed)

                    stickPosition = Offset.Zero
                    onStickMove(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = Color(0xFF161B22), radius = size.width / 2f)
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(stickPosition.x.roundToInt(), stickPosition.y.roundToInt()) }
                .size(54.dp)
                .clip(CircleShape)
                .background(NeonCyan)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SingleGamepadButton(
    text: String,
    color: Color = DarkCard,
    width: androidx.compose.ui.unit.Dp = 48.dp,
    height: androidx.compose.ui.unit.Dp = 48.dp,
    onStateChange: (isPressed: Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(CircleShape)
            .background(if (isPressed) color.copy(alpha = 0.5f) else color)
            .border(2.dp, if (isPressed) Color.White else Color(0xFF2E3846), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    onStateChange(true)

                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    } while (change.pressed)

                    isPressed = false
                    onStateChange(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

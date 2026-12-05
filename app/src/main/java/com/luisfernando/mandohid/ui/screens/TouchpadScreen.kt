package com.luisfernando.mandohid.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luisfernando.mandohid.bluetooth.HidConstants
import com.luisfernando.mandohid.ui.MainViewModel
import com.luisfernando.mandohid.ui.theme.DarkBackground
import com.luisfernando.mandohid.ui.theme.DarkCard
import com.luisfernando.mandohid.ui.theme.DarkSurface
import com.luisfernando.mandohid.ui.theme.NeonCyan
import com.luisfernando.mandohid.ui.theme.NeonGreen

@Composable
fun TouchpadScreen(viewModel: MainViewModel) {
    val isAirMouseEnabled by viewModel.isAirMouseEnabled.collectAsState()
    val isInvertX by viewModel.isAirMouseInvertX.collectAsState()
    val isInvertY by viewModel.isAirMouseInvertY.collectAsState()
    val sensitivity by viewModel.airMouseSensitivity.collectAsState()

    val trackpadBgColor by animateColorAsState(
        targetValue = if (isAirMouseEnabled) Color(0xFF142434) else DarkSurface,
        label = "trackpadBg"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Toolbar with Air Mouse Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mouse,
                    contentDescription = "Touchpad",
                    tint = NeonCyan
                )
                Text(
                    text = "TRACKPAD & AIR MOUSE",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
            }

            Button(
                onClick = { viewModel.toggleAirMouse() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAirMouseEnabled) NeonGreen else DarkCard
                )
            ) {
                Icon(
                    imageVector = Icons.Default.ScreenRotation,
                    contentDescription = "Air Mouse",
                    tint = if (isAirMouseEnabled) Color.Black else Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isAirMouseEnabled) "Air Mouse ON" else "Air Mouse OFF",
                    color = if (isAirMouseEnabled) Color.Black else Color.White,
                    modifier = Modifier.padding(start = 4.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Air Mouse Config Panel
        if (isAirMouseEnabled) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sensibilidad Air Mouse: ${sensitivity.toInt()}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.toggleAirMouseInvertX() },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isInvertX) NeonCyan else Color.Transparent,
                                contentColor = if (isInvertX) Color.Black else Color.White
                            ),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(if (isInvertX) "Inv X: SI" else "Inv X: NO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.toggleAirMouseInvertY() },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isInvertY) NeonCyan else Color.Transparent,
                                contentColor = if (isInvertY) Color.Black else Color.White
                            ),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(if (isInvertY) "Inv Y: SI" else "Inv Y: NO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Slider(
                    value = sensitivity,
                    onValueChange = { viewModel.setAirMouseSensitivity(it) },
                    valueRange = 8f..32f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = Color(0xFF2E3846)
                    )
                )
            }
        }

        // Main Trackpad Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(trackpadBgColor)
                .border(2.dp, if (isAirMouseEnabled) NeonGreen else Color(0xFF2E3846), RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            viewModel.performClick(HidConstants.MOUSE_LEFT)
                        },
                        onDoubleTap = {
                            viewModel.performClick(HidConstants.MOUSE_RIGHT)
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, _, _ ->
                        if (pan != Offset.Zero) {
                            viewModel.sendMouseDelta(pan.x * 1.5f, pan.y * 1.5f)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isAirMouseEnabled) "MOVER EL CELULAR EN EL AIRE PARA MOVER EL CURSOR" else "DESLIZA AQUÍ PARA MOVER EL CURSOR",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "1 Toque = Clic Izquierdo | 2 Toques = Clic Derecho",
                    color = Color(0xFF526070),
                    fontSize = 11.sp
                )
            }
        }

        // Mouse Buttons Row (Left, Middle, Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MouseButton(
                text = "CLIC IZQ",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.performClick(HidConstants.MOUSE_LEFT) }
            )

            MouseButton(
                text = "CLIC CENTRO",
                modifier = Modifier.weight(0.8f),
                onClick = { viewModel.performClick(HidConstants.MOUSE_MIDDLE) }
            )

            MouseButton(
                text = "CLIC DER",
                modifier = Modifier.weight(1f),
                onClick = { viewModel.performClick(HidConstants.MOUSE_RIGHT) }
            )
        }
    }
}

@Composable
fun MouseButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DarkCard)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 12.sp
        )
    }
}

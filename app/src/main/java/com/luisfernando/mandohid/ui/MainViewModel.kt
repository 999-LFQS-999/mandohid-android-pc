package com.luisfernando.mandohid.ui

import android.app.Application
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.luisfernando.mandohid.bluetooth.BluetoothHidManager
import com.luisfernando.mandohid.bluetooth.HidConstants
import com.luisfernando.mandohid.data.ControlLayoutState
import com.luisfernando.mandohid.data.GamepadPreferencesRepository
import com.luisfernando.mandohid.wifi.GamepadWifiManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

class MainViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    val bluetoothHidManager = BluetoothHidManager(application)
    val gamepadWifiManager = GamepadWifiManager(application)
    private val preferencesRepository = GamepadPreferencesRepository(application)
    private val sensorManager = application.getSystemService(Application.SENSOR_SERVICE) as SensorManager
    private val gyroscopeSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    val connectionState = bluetoothHidManager.connectionState
    val pcIpAddress = gamepadWifiManager.pcIpAddress
    val connectionMode = gamepadWifiManager.connectionMode

    fun setConnectionMode(mode: com.luisfernando.mandohid.wifi.ConnectionMode) {
        gamepadWifiManager.setConnectionMode(mode)
    }

    fun updatePcIpAddress(ip: String) {
        gamepadWifiManager.setPcIpAddress(ip)
    }

    fun sendTestPing() {
        gamepadWifiManager.sendTestPing()
    }

    fun getLocalPhoneIp(): String {
        return gamepadWifiManager.getLocalPhoneIp()
    }

    // SDP Subclass Profile Mode (Gamepad Standalone vs Combo 3-in-1)
    private val _hidSubclass = MutableStateFlow(HidConstants.SDP_SUBCLASS_GAMEPAD)
    val hidSubclass: StateFlow<Byte> = _hidSubclass.asStateFlow()

    // Gamepad Edit Mode & Fullscreen
    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _isGamepadFullScreen = MutableStateFlow(false)
    val isGamepadFullScreen: StateFlow<Boolean> = _isGamepadFullScreen.asStateFlow()

    // Air Mouse State, Sensitivity & Inversion
    private val _isAirMouseEnabled = MutableStateFlow(false)
    val isAirMouseEnabled: StateFlow<Boolean> = _isAirMouseEnabled.asStateFlow()

    private val _isAirMouseInvertX = MutableStateFlow(false)
    val isAirMouseInvertX: StateFlow<Boolean> = _isAirMouseInvertX.asStateFlow()

    private val _isAirMouseInvertY = MutableStateFlow(false)
    val isAirMouseInvertY: StateFlow<Boolean> = _isAirMouseInvertY.asStateFlow()

    private val _airMouseSensitivity = MutableStateFlow(14f)
    val airMouseSensitivity: StateFlow<Float> = _airMouseSensitivity.asStateFlow()

    // Current Gamepad Inputs
    private var leftStickX: Byte = 128.toByte()
    private var leftStickY: Byte = 128.toByte()
    private var rightStickX: Byte = 128.toByte()
    private var rightStickY: Byte = 128.toByte()
    private var hatSwitch: Byte = HidConstants.HAT_CENTER
    private var activeButtons: Int = 0

    // Current Mouse Buttons
    private var activeMouseButtons: Byte = 0

    init {
        bluetoothHidManager.initialize()
    }

    fun getBondedDevices(): List<android.bluetooth.BluetoothDevice> {
        return bluetoothHidManager.getBondedDevices()
    }

    fun connectToDevice(device: android.bluetooth.BluetoothDevice) {
        bluetoothHidManager.connectDevice(device)
    }

    fun toggleEditMode() {
        _isEditMode.value = !_isEditMode.value
    }

    fun toggleGamepadFullScreen() {
        _isGamepadFullScreen.value = !_isGamepadFullScreen.value
    }

    fun toggleAirMouse() {
        val newState = !_isAirMouseEnabled.value
        _isAirMouseEnabled.value = newState
        if (newState) {
            gyroscopeSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
        } else {
            sensorManager.unregisterListener(this)
        }
    }

    fun setAirMouseSensitivity(sens: Float) {
        _airMouseSensitivity.value = sens
    }

    fun toggleAirMouseInvertX() {
        _isAirMouseInvertX.value = !_isAirMouseInvertX.value
    }

    fun toggleAirMouseInvertY() {
        _isAirMouseInvertY.value = !_isAirMouseInvertY.value
    }

    // =========================================================================
    // GAMEPAD INPUT CONTROLS
    // =========================================================================

    fun updateLeftStick(xNormalized: Float, yNormalized: Float) {
        // xNormalized and yNormalized in range [-1.0, 1.0]
        leftStickX = ((xNormalized * 127f) + 128f).coerceIn(0f, 255f).toInt().toByte()
        leftStickY = ((yNormalized * 127f) + 128f).coerceIn(0f, 255f).toInt().toByte()
        dispatchGamepadReport()
    }

    fun updateRightStick(xNormalized: Float, yNormalized: Float) {
        rightStickX = ((xNormalized * 127f) + 128f).coerceIn(0f, 255f).toInt().toByte()
        rightStickY = ((yNormalized * 127f) + 128f).coerceIn(0f, 255f).toInt().toByte()
        dispatchGamepadReport()
    }

    fun updateDPad(hatValue: Byte) {
        hatSwitch = hatValue
        dispatchGamepadReport()
    }

    fun setGamepadButtonState(buttonMask: Int, isPressed: Boolean) {
        activeButtons = if (isPressed) {
            activeButtons or buttonMask
        } else {
            activeButtons and buttonMask.inv()
        }
        dispatchGamepadReport()
    }

    private fun dispatchGamepadReport() {
        val l2Analog: Byte = if ((activeButtons and HidConstants.PS_L2) != 0) 255.toByte() else 0
        val r2Analog: Byte = if ((activeButtons and HidConstants.PS_R2) != 0) 255.toByte() else 0

        // Send over WiFi UDP Socket
        gamepadWifiManager.sendGamepadUdpPacket(
            leftStickX = leftStickX,
            leftStickY = leftStickY,
            rightStickX = rightStickX,
            rightStickY = rightStickY,
            hat = hatSwitch,
            buttons = activeButtons,
            l2Analog = l2Analog,
            r2Analog = r2Analog
        )
    }

    // Layout Customization Persistence (cached per controlId to avoid coroutine/StateFlow leaks)
    private val controlStateCache = ConcurrentHashMap<String, StateFlow<ControlLayoutState>>()

    fun getControlState(controlId: String, defaultX: Float = 0f, defaultY: Float = 0f): StateFlow<ControlLayoutState> {
        return controlStateCache.computeIfAbsent(controlId) {
            preferencesRepository
                .getControlState(controlId, defaultX, defaultY)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000),
                    initialValue = ControlLayoutState(controlId, defaultX, defaultY)
                )
        }
    }

    fun saveControlOffset(controlId: String, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            preferencesRepository.updateControlOffset(controlId, offsetX, offsetY)
        }
    }

    fun saveControlScale(controlId: String, scale: Float) {
        viewModelScope.launch {
            preferencesRepository.updateControlScale(controlId, scale)
        }
    }

    fun saveControlVisibility(controlId: String, isVisible: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateControlVisibility(controlId, isVisible)
        }
    }

    fun resetGamepadLayout() {
        viewModelScope.launch {
            preferencesRepository.resetAllLayouts()
        }
    }

    // =========================================================================
    // TOUCHPAD & MOUSE CONTROLS (Network + Bluetooth)
    // =========================================================================

    fun sendMouseDelta(dx: Float, dy: Float) {
        val byteDx = dx.coerceIn(-127f, 127f).roundToInt().toByte()
        val byteDy = dy.coerceIn(-127f, 127f).roundToInt().toByte()
        gamepadWifiManager.sendMouseNetworkPacket(activeMouseButtons, byteDx, byteDy, 0)
        bluetoothHidManager.sendMouseReport(activeMouseButtons, byteDx, byteDy, 0)
    }

    fun sendMouseScroll(wheel: Float) {
        val byteWheel = wheel.coerceIn(-127f, 127f).roundToInt().toByte()
        gamepadWifiManager.sendMouseNetworkPacket(activeMouseButtons, 0, 0, byteWheel)
        bluetoothHidManager.sendMouseReport(activeMouseButtons, 0, 0, byteWheel)
    }

    fun setMouseButtonState(buttonMask: Byte, isPressed: Boolean) {
        activeMouseButtons = if (isPressed) {
            (activeMouseButtons.toInt() or buttonMask.toInt()).toByte()
        } else {
            (activeMouseButtons.toInt() and buttonMask.toInt().inv()).toByte()
        }
        gamepadWifiManager.sendMouseNetworkPacket(activeMouseButtons, 0, 0, 0)
        bluetoothHidManager.sendMouseReport(activeMouseButtons, 0, 0, 0)
    }

    fun performClick(buttonMask: Byte) {
        viewModelScope.launch {
            setMouseButtonState(buttonMask, true)
            kotlinx.coroutines.delay(30)
            setMouseButtonState(buttonMask, false)
        }
    }

    // =========================================================================
    // KEYBOARD & MACRO CONTROLS (Network + Bluetooth)
    // =========================================================================

    fun sendKeyPress(modifier: Byte, keycode: Byte) {
        viewModelScope.launch {
            gamepadWifiManager.sendKeyboardNetworkPacket(modifier, keycode)
            bluetoothHidManager.sendKeyboardReport(modifier, byteArrayOf(keycode))
            kotlinx.coroutines.delay(40)
            gamepadWifiManager.sendKeyboardNetworkPacket(0, 0)
            bluetoothHidManager.sendKeyboardReport(0, byteArrayOf())
        }
    }

    fun sendMacro(modifier: Byte, keycode: Byte) {
        sendKeyPress(modifier, keycode)
    }

    fun sendTextSequence(text: String) {
        viewModelScope.launch {
            gamepadWifiManager.sendTextNetworkPacket(text)
            for (char in text) {
                val (modifier, keycode) = charToHidCode(char)
                if (keycode != HidConstants.KEY_NONE) {
                    bluetoothHidManager.sendKeyboardReport(modifier, byteArrayOf(keycode))
                    kotlinx.coroutines.delay(20)
                    bluetoothHidManager.sendKeyboardReport(0, byteArrayOf())
                    kotlinx.coroutines.delay(20)
                }
            }
        }
    }

    private fun charToHidCode(char: Char): Pair<Byte, Byte> {
        return when (char) {
            in 'a'..'z' -> Pair(0, (HidConstants.KEY_A + (char - 'a')).toByte())
            in 'A'..'Z' -> Pair(HidConstants.MOD_LEFT_SHIFT, (HidConstants.KEY_A + (char - 'A')).toByte())
            in '1'..'9' -> Pair(0, (HidConstants.KEY_1 + (char - '1')).toByte())
            '0' -> Pair(0, HidConstants.KEY_0)
            ' ' -> Pair(0, HidConstants.KEY_SPACE)
            '\n' -> Pair(0, HidConstants.KEY_ENTER)
            '-' -> Pair(0, HidConstants.KEY_MINUS)
            '=' -> Pair(0, HidConstants.KEY_EQUAL)
            else -> Pair(0, HidConstants.KEY_NONE)
        }
    }

    // =========================================================================
    // AIR MOUSE SENSOR LISTENER
    // =========================================================================

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !_isAirMouseEnabled.value) return
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            // Gyroscope rotation rates in rad/s
            val gyroY = event.values[1] // Horizontal motion
            val gyroX = event.values[0] // Vertical motion

            val multX = if (_isAirMouseInvertX.value) 1f else -1f
            val multY = if (_isAirMouseInvertY.value) -1f else 1f

            val sens = _airMouseSensitivity.value
            val dx = (gyroY * sens * multX).coerceIn(-127f, 127f)
            val dy = (gyroX * sens * multY).coerceIn(-127f, 127f)

            if (Math.abs(dx) > 0.3f || Math.abs(dy) > 0.3f) {
                sendMouseDelta(dx, dy)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onCleared() {
        super.onCleared()
        sensorManager.unregisterListener(this)
        gamepadWifiManager.close()
        bluetoothHidManager.release()
    }
}

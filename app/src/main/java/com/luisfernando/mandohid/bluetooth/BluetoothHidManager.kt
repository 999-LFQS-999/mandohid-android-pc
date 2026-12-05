package com.luisfernando.mandohid.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors

class BluetoothHidManager(private val context: Context) {

    companion object {
        private const val TAG = "BluetoothHidManager"
    }

    sealed class ConnectionState {
        object Disabled : ConnectionState()
        object Initializing : ConnectionState()
        object Registered : ConnectionState()
        data class Connected(val device: BluetoothDevice) : ConnectionState()
        data class Error(val message: String) : ConnectionState()
    }

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var hidDeviceProfile: BluetoothHidDevice? = null
    private var connectedHostDevice: BluetoothDevice? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Initializing)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val executor = Executors.newSingleThreadExecutor()

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                Log.d(TAG, "HID Device Service Connected")
                hidDeviceProfile = proxy as BluetoothHidDevice
                registerHidApp()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                Log.d(TAG, "HID Device Service Disconnected")
                hidDeviceProfile = null
                connectedHostDevice = null
                _connectionState.value = ConnectionState.Disabled
            }
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        @SuppressLint("MissingPermission")
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            Log.d(TAG, "onAppStatusChanged: registered = $registered")
            if (registered) {
                val connectedList = hidDeviceProfile?.connectedDevices ?: emptyList()
                if (connectedList.isNotEmpty()) {
                    connectedHostDevice = connectedList.first()
                    _connectionState.value = ConnectionState.Connected(connectedHostDevice!!)
                } else if (pluggedDevice != null) {
                    connectedHostDevice = pluggedDevice
                    _connectionState.value = ConnectionState.Connected(pluggedDevice)
                } else {
                    _connectionState.value = ConnectionState.Registered
                }
            } else {
                _connectionState.value = ConnectionState.Disabled
            }
        }

        @SuppressLint("MissingPermission")
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            Log.d(TAG, "onConnectionStateChanged state = $state for device = ${device.address}")
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedHostDevice = device
                    _connectionState.value = ConnectionState.Connected(device)
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    if (connectedHostDevice == device) {
                        connectedHostDevice = null
                    }
                    _connectionState.value = ConnectionState.Registered
                }
                BluetoothProfile.STATE_CONNECTING -> {
                    Log.d(TAG, "Connecting to device...")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun initialize() {
        if (bluetoothAdapter == null) {
            _connectionState.value = ConnectionState.Error("Bluetooth no soportado en este dispositivo.")
            return
        }

        if (!bluetoothAdapter.isEnabled) {
            _connectionState.value = ConnectionState.Disabled
            return
        }

        try {
            bluetoothAdapter.getProfileProxy(
                context.applicationContext,
                serviceListener,
                BluetoothProfile.HID_DEVICE
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing HID profile proxy", e)
            _connectionState.value = ConnectionState.Error("Error de permisos o perfil HID no disponible.")
        }
    }

    @SuppressLint("MissingPermission")
    fun registerHidApp() {
        val hidDevice = hidDeviceProfile ?: return

        val sdpSettings = BluetoothHidDeviceAppSdpSettings(
            HidConstants.SDP_NAME_COMBO,
            HidConstants.SDP_DESCRIPTION,
            HidConstants.SDP_PROVIDER,
            HidConstants.SDP_SUBCLASS_COMBO,
            HidConstants.COMPOSITE_DESCRIPTOR
        )

        try {
            hidDevice.registerApp(sdpSettings, null, null, executor, hidCallback)
        } catch (e: Exception) {
            Log.e(TAG, "Error registering HID App", e)
            _connectionState.value = ConnectionState.Error("Fallo al registrar descriptor HID.")
        }
    }

    @SuppressLint("MissingPermission")
    fun getBondedDevices(): List<BluetoothDevice> {
        return try {
            bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun connectDevice(device: BluetoothDevice) {
        val profile = hidDeviceProfile ?: return
        try {
            val connectedList = profile.connectedDevices
            if (connectedList.contains(device)) {
                connectedHostDevice = device
                _connectionState.value = ConnectionState.Connected(device)
                return
            }
            Log.d(TAG, "Attempting connection to bonded host device: ${device.address}")
            profile.connect(device)
        } catch (e: Exception) {
            Log.e(TAG, "Error connecting to device", e)
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnectDevice(device: BluetoothDevice) {
        try {
            hidDeviceProfile?.disconnect(device)
        } catch (e: Exception) {
            Log.e(TAG, "Error disconnecting device", e)
        }
    }

    @SuppressLint("MissingPermission")
    fun getConnectedDevices(): List<BluetoothDevice> {
        return try {
            hidDeviceProfile?.connectedDevices ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // =========================================================================
    // REPORT TRANSMISSION METHODS (Bluetooth Mouse & Keyboard)
    // =========================================================================

    /**
     * Report ID 1: Keyboard Report (8 Bytes)
     */
    @SuppressLint("MissingPermission")
    fun sendKeyboardReport(modifiers: Byte, keyCodes: ByteArray) {
        val profile = hidDeviceProfile ?: return
        val device = connectedHostDevice ?: profile.connectedDevices.firstOrNull() ?: return
        connectedHostDevice = device

        val report = ByteArray(8)
        report[0] = modifiers
        report[1] = 0x00
        val count = minOf(keyCodes.size, 6)
        for (i in 0 until count) {
            report[2 + i] = keyCodes[i]
        }

        try {
            profile.sendReport(device, HidConstants.REPORT_ID_KEYBOARD, report)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending keyboard report", e)
        }
    }

    /**
     * Report ID 2: Mouse Report (4 Bytes)
     */
    @SuppressLint("MissingPermission")
    fun sendMouseReport(buttons: Byte, dx: Byte, dy: Byte, wheel: Byte) {
        val profile = hidDeviceProfile ?: return
        val device = connectedHostDevice ?: profile.connectedDevices.firstOrNull() ?: return
        connectedHostDevice = device

        val report = byteArrayOf(buttons, dx, dy, wheel)

        try {
            profile.sendReport(device, HidConstants.REPORT_ID_MOUSE, report)
        } catch (e: Exception) {
            Log.e(TAG, "Error sending mouse report", e)
        }
    }

    fun release() {
        try {
            if (bluetoothAdapter != null && hidDeviceProfile != null) {
                bluetoothAdapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDeviceProfile)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error closing HID profile proxy", e)
        }
    }
}

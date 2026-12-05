package com.luisfernando.mandohid.wifi

import android.content.Context
import android.net.wifi.WifiManager
import android.text.format.Formatter
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.Socket

enum class ConnectionMode {
    USB_CABLE,
    WIFI
}

class GamepadWifiManager(private val context: Context) {

    companion object {
        private const val TAG = "GamepadWifiManager"
        const val DEFAULT_PORT = 8888
    }

    private var udpSocket: DatagramSocket? = null
    private var tcpSocket: Socket? = null
    private var tcpOutputStream: OutputStream? = null
    private var isTcpConnecting = false

    private val scope = CoroutineScope(Dispatchers.IO)

    private val _connectionMode = MutableStateFlow(ConnectionMode.USB_CABLE)
    val connectionMode: StateFlow<ConnectionMode> = _connectionMode.asStateFlow()

    private val _pcIpAddress = MutableStateFlow("192.168.1.100")
    val pcIpAddress: StateFlow<String> = _pcIpAddress.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private var packetCounter: Byte = 0

    init {
        try {
            udpSocket = DatagramSocket()
            udpSocket?.broadcast = true
        } catch (e: Exception) {
            Log.e(TAG, "Error creating UDP DatagramSocket", e)
        }
    }

    fun setConnectionMode(mode: ConnectionMode) {
        _connectionMode.value = mode
        if (mode == ConnectionMode.USB_CABLE) {
            connectTcpSocketAsync()
        } else {
            closeTcpSocket()
        }
    }

    fun setPcIpAddress(ip: String) {
        _pcIpAddress.value = ip.trim()
    }

    fun getLocalPhoneIp(): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            Formatter.formatIpAddress(wifiManager.connectionInfo.ipAddress)
        } catch (e: Exception) {
            "127.0.0.1"
        }
    }

    private fun getSubnetBroadcastIp(): String {
        val phoneIp = getLocalPhoneIp()
        if (phoneIp.contains(".") && phoneIp != "127.0.0.1" && phoneIp != "0.0.0.0") {
            val parts = phoneIp.split(".")
            if (parts.size == 4) {
                return "${parts[0]}.${parts[1]}.${parts[2]}.255"
            }
        }
        return "255.255.255.255"
    }

    private fun connectTcpSocketAsync() {
        if (isTcpConnecting || tcpSocket?.isConnected == true) return
        isTcpConnecting = true

        scope.launch {
            val targets = listOf("127.0.0.1", "192.168.42.1", "192.168.42.84", "192.168.43.1")
            for (target in targets) {
                try {
                    val s = Socket(target, DEFAULT_PORT)
                    s.tcpNoDelay = true // Enable TCP_NODELAY for 0ms physical latency
                    tcpSocket = s
                    tcpOutputStream = s.getOutputStream()
                    Log.d(TAG, "TCP Connected successfully to USB Cable target: $target")
                    break
                } catch (e: Exception) {
                    // Try next
                }
            }
            isTcpConnecting = false
        }
    }

    private fun sendTcpPayload(payload: ByteArray): Boolean {
        return try {
            val out = tcpOutputStream ?: return false
            out.write(payload)
            out.flush()
            true
        } catch (e: Exception) {
            closeTcpSocket()
            false
        }
    }

    private fun closeTcpSocket() {
        try {
            tcpOutputStream?.close()
            tcpSocket?.close()
        } catch (e: Exception) {
            // Ignore
        } finally {
            tcpOutputStream = null
            tcpSocket = null
        }
    }

    private fun sendNetworkPayload(payload: ByteArray) {
        scope.launch {
            try {
                if (_connectionMode.value == ConnectionMode.USB_CABLE) {
                    val tcpSent = sendTcpPayload(payload)
                    if (!tcpSent) {
                        connectTcpSocketAsync()
                    }

                    val activeUdp = udpSocket
                    if (activeUdp != null) {
                        val usbTargets = listOf(
                            "127.0.0.1",
                            "192.168.42.255",
                            "192.168.42.1",
                            "192.168.43.255",
                            "255.255.255.255"
                        )
                        for (target in usbTargets) {
                            try {
                                val addr = InetAddress.getByName(target)
                                val packet = DatagramPacket(payload, payload.size, addr, DEFAULT_PORT)
                                activeUdp.send(packet)
                            } catch (e: Exception) {
                                // Ignore
                            }
                        }
                    }
                } else {
                    val activeUdp = udpSocket
                    val targetIpStr = _pcIpAddress.value
                    if (activeUdp != null && targetIpStr.isNotEmpty()) {
                        try {
                            val targetAddress = InetAddress.getByName(targetIpStr)
                            val packet = DatagramPacket(payload, payload.size, targetAddress, DEFAULT_PORT)
                            activeUdp.send(packet)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed sending to target IP $targetIpStr", e)
                        }

                        try {
                            val broadcastIpStr = getSubnetBroadcastIp()
                            val broadcastAddress = InetAddress.getByName(broadcastIpStr)
                            val broadcastPacket = DatagramPacket(payload, payload.size, broadcastAddress, DEFAULT_PORT)
                            activeUdp.send(broadcastPacket)
                        } catch (e: Exception) {
                            // Ignore
                        }
                    }
                }
                _isSending.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Error sending payload", e)
                _isSending.value = false
            }
        }
    }

    fun sendGamepadUdpPacket(
        leftStickX: Byte,
        leftStickY: Byte,
        rightStickX: Byte,
        rightStickY: Byte,
        hat: Byte,
        buttons: Int,
        l2Analog: Byte,
        r2Analog: Byte
    ) {
        packetCounter = ((packetCounter + 1) % 255).toByte()
        val payload = byteArrayOf(
            0x4D.toByte(), // 'M'
            0x48.toByte(), // 'H'
            packetCounter,
            leftStickX,
            leftStickY,
            rightStickX,
            rightStickY,
            hat,
            (buttons and 0xFF).toByte(),
            ((buttons ushr 8) and 0xFF).toByte(),
            l2Analog,
            r2Analog
        )
        sendNetworkPayload(payload)
    }

    fun sendMouseNetworkPacket(buttons: Byte, dx: Byte, dy: Byte, wheel: Byte) {
        packetCounter = ((packetCounter + 1) % 255).toByte()
        val payload = byteArrayOf(
            0x4D.toByte(), // 'M'
            0x4D.toByte(), // 'M' - Mouse
            packetCounter,
            buttons,
            dx,
            dy,
            wheel,
            0x00.toByte()
        )
        sendNetworkPayload(payload)
    }

    fun sendKeyboardNetworkPacket(modifier: Byte, keycode: Byte) {
        packetCounter = ((packetCounter + 1) % 255).toByte()
        val payload = byteArrayOf(
            0x4D.toByte(), // 'M'
            0x4B.toByte(), // 'K' - Keyboard
            packetCounter,
            modifier,
            keycode,
            0x00.toByte(),
            0x00.toByte(),
            0x00.toByte()
        )
        sendNetworkPayload(payload)
    }

    fun sendTextNetworkPacket(text: String) {
        packetCounter = ((packetCounter + 1) % 255).toByte()
        val textBytes = text.toByteArray(Charsets.UTF_8)
        val clampedLen = minOf(textBytes.size, 250)
        val payload = ByteArray(4 + clampedLen)
        payload[0] = 0x4D.toByte() // 'M'
        payload[1] = 0x54.toByte() // 'T' - Text
        payload[2] = packetCounter
        payload[3] = clampedLen.toByte()
        System.arraycopy(textBytes, 0, payload, 4, clampedLen)
        sendNetworkPayload(payload)
    }

    fun sendTestPing() {
        val mode = _connectionMode.value
        val msg = if (mode == ConnectionMode.USB_CABLE) "Probando Mando por Cable USB (TCP+UDP 0ms)..." else "Probando Mando por WiFi IP ${_pcIpAddress.value}..."
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        sendGamepadUdpPacket(
            leftStickX = 128.toByte(),
            leftStickY = 128.toByte(),
            rightStickX = 128.toByte(),
            rightStickY = 128.toByte(),
            hat = 8.toByte(),
            buttons = 0,
            l2Analog = 0,
            r2Analog = 0
        )
    }

    fun close() {
        try {
            closeTcpSocket()
            udpSocket?.close()
            udpSocket = null
        } catch (e: Exception) {
            Log.e(TAG, "Error closing sockets", e)
        }
    }
}

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0F172A,50:6366F1,100:06B6D4&height=200&section=header&text=MandoHID%20Android-PC&fontSize=44&fontColor=F8FAFC&desc=Controlador%20Universal%20Xbox%20360%2C%20Air%20Mouse%20%28Gyro%29%20%2B%20Teclado%20Remoto&descSize=16&descColor=E0E7FF" width="100%" />

# 🎮 MandoHID — Android Virtual Gamepad, Air Mouse & PC Bridge

[![Kotlin](https://img.shields.io/badge/Android-Kotlin%20%2B%20Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white&style=for-the-badge)](https://kotlinlang.org/) [![Material 3](https://img.shields.io/badge/UI-Material%203%20Dark%20Neon-00E5FF?logo=materialdesign&logoColor=black&style=for-the-badge)](https://m3.material.io/) [![Bluetooth HID](https://img.shields.io/badge/Protocolo-Bluetooth%20HID%20%7C%20UDP%20%7C%20TCP-0082FC?logo=bluetooth&logoColor=white&style=for-the-badge)](#protocolo-binario) [![Python](https://img.shields.io/badge/PC%20Bridge-Python%203%20%2B%20ViGEmBus-3776AB?logo=python&logoColor=white&style=for-the-badge)](pc_bridge/mando_pc_bridge.py)

</div>

---

### 🌟 Resumen Ejecutivo & Problema que Resuelve

**MandoHID** convierte un smartphone Android (`minSdk = 28`) en un periférico universal de baja latencia para PC Windows: **mando virtual de Xbox 360**, **Touchpad multitáctil**, **Air Mouse controlado por giroscopio** y **teclado remoto**, operando simultáneamente sobre **Bluetooth HID nativo (`BluetoothHidDevice`)**, **Wi-Fi UDP (`:8888`)** y **Cable USB TCP (`TCP_NODELAY`)**.

En PC, el receptor `pc_bridge/mando_pc_bridge.py` multiplexa mediante `select.select` los flujos entrantes con *framing* incremental seguro (`extract_tcp_frames`), emulando un control físico de **Xbox 360 (`VX360Gamepad`)** vía **ViGEmBus** e inyectando eventos nativos de mouse y teclado mediante `ctypes.windll.user32`.

---

## 🏛️ Arquitectura de Triple Transporte (Android ➔ Windows)

```mermaid
flowchart TD
    subgraph Android["APP ANDROID (JETPACK COMPOSE + MATERIAL 3)"]
        A["Gamepad HUD Customizable (DataStore Preferences)"]
        B["TouchpadScreen + Gyroscope Air Mouse (SensorManager)"]
        C["KeyboardScreen (Teclas HID + Texto UTF-8)"]
        D["MainViewModel (StateFlow Cache ConcurrentHashMap)"]
        E["BluetoothHidManager (SDP / BluetoothHidDevice)"]
        F["GamepadWifiManager (Wi-Fi UDP :8888 / USB TCP_NODELAY)"]
    end

    subgraph PC["RECEPTOR WINDOWS (pc_bridge/mando_pc_bridge.py)"]
        G["Multiplexor select.select + extract_tcp_frames"]
        H["vgamepad (VX360Gamepad -> Driver ViGEmBus)"]
        I["ctypes.windll.user32 (Cursor + Rueda + Teclado)"]
    end

    A --> D
    B --> D
    C --> D
    D --> E
    D --> F
    E -->|Bluetooth HID Reports| PC
    F -->|Frames Binarios MH / MM / MK / MT| G
    G --> H
    G --> I

    classDef andr fill:#1E293B,stroke:#38BDF8,stroke-width:2px,color:#F1F5F9;
    classDef pc fill:#064E3B,stroke:#10B981,stroke-width:2px,color:#F1F5F9;

    class A,B,C,D,E,F andr;
    class G,H,I pc;
```

---

## 🔀 Flujo de Baja Latencia y Desempaquetado TCP/UDP

```mermaid
sequenceDiagram
    autonumber
    actor Jugador as Usuario (Gamepad / Gyro / Touchpad)
    participant VM as MainViewModel (StateFlow Cache)
    participant Net as GamepadWifiManager (TCP_NODELAY / UDP)
    participant Py as mando_pc_bridge.py (extract_tcp_frames)
    participant Win as ViGEmBus Xbox 360 / user32

    Jugador->>VM: Mueve joystick, gira celular o hace doble toque (Derecho)
    VM->>Net: Empaqueta trama binaria MH (12B) / MM (8B) / MK (8B) / MT (4+N B)
    Net->>Py: Envía por Socket TCP USB o Datagrama UDP :8888
    Py->>Py: Resincroniza cabecera 0x4D y extrae frames completos
    Py->>Win: Actualiza VX360Gamepad.update() o mouse_event/keybd_event
```

---

## 📡 Protocolo Binario Propio (`0x4D` `'M'`)

| Cabecera | Tipo de Control | Tamaño Exacto | Estructura del Payload |
| :--- | :--- | :---: | :--- |
| **`MH`** (`0x4D 0x48`) | **Gamepad Xbox 360** | `12 bytes` | `[seq, LX, LY, RX, RY, hat, btnLo, btnHi, L2, R2]` |
| **`MM`** (`0x4D 0x4D`) | **Mouse / Air Mouse** | `8 bytes` | `[seq, buttons, dx, dy, wheel, 0x00]` |
| **`MK`** (`0x4D 0x4B`) | **Keyboard HID** | `8 bytes` | `[seq, modifier, hid_keycode, 0x00, 0x00, 0x00]` |
| **`MT`** (`0x4D 0x54`) | **Texto UTF-8 en Ráfaga** | `4 + N bytes` | `[seq, len(<=250), utf8_bytes...]` |

### Correcciones de Ingeniería Incluidas
* **Cero leak de corrutinas (`MainViewModel.kt`):** `getControlState()` cachea cada `StateFlow` por `controlId` en `ConcurrentHashMap` usando `SharingStarted.WhileSubscribed(5000)`.
* **Doble toque coherente (`TouchpadScreen.kt`):** `onDoubleTap` dispara `HidConstants.MOUSE_RIGHT` alineado con la guía visual.
* **Framing TCP seguro (`mando_pc_bridge.py`):** Buffer incremental por cliente (`tcp_buffers`) con resincronización y límite exacto en `sendTextNetworkPacket()`.

---

## 🚀 Puesta en Marcha (PC Windows + Android)

### 1. En el PC receptor (Windows)
1. Instala el driver gratuito **[ViGEmBus](https://github.com/nefarius/ViGEmBus/releases/latest)** para habilitar la emulación Xbox 360.
2. Instala Python dependencies y ejecuta el puente:
   ```bash
   pip install -r pc_bridge/requirements.txt
   python pc_bridge/mando_pc_bridge.py
   ```

### 2. En Android Studio
1. Abre la raíz en **Android Studio** y compila en dispositivo físico Android 9+ (`minSdk = 28`).
2. Selecciona **Cable USB** (`adb reverse tcp:8888 tcp:8888`) o **Wi-Fi** ingresando la IP impresa por el bridge Python.

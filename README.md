# MandoHID — Android Virtual Gamepad, Air Mouse & PC Bridge

Controlador universal para PC desarrollado en **Kotlin (Jetpack Compose)** con un receptor puente de baja latencia en **Python + ViGEmBus**. Convierte un teléfono Android en un mando virtual de **Xbox 360**, **Touchpad**, **Air Mouse con giroscopio** y **teclado remoto** mediante **Bluetooth HID**, **Wi-Fi UDP** o **USB TCP (`TCP_NODELAY`)**.

## Arquitectura del Sistema

```text
+-----------------------------------+       Bluetooth HID (SDP / HidDevice)       +--------------------------+
|         App Android (MandoHID)    | ------------------------------------------> |   PC Windows Receptor    |
|  - Gamepad HUD personalizable     |                                             |                          |
|  - Touchpad + Air Mouse (Gyro)    |       Wi-Fi UDP :8888 / USB TCP :8888       |  pc_bridge/              |
|  - Teclado remoto & atajos        | ==========================================> |   mando_pc_bridge.py     |
+-----------------------------------+    Frames binarios MH / MM / MK / MT        |  -> vgamepad (ViGEmBus)  |
                                                                                  |  -> user32 mouse/kbd     |
                                                                                  +--------------------------+
```

## Características Principales

### App Android (`com.luisfernando.mandohid`)
- **Gamepad Completa Personalizable:** Joysticks duales analógicos, D-Pad de 8 direcciones, botones frontales (`A/B/X/Y` o estilo PS), gatillos (`L1/R1/L2/R2`), `Select/Start/Home` y soporte de pantalla completa.
- **Editor de HUD Persistente:** Modo edición para arrastrar, escalar u ocultar cada control; la distribución se guarda en **Jetpack DataStore Preferences** (`GamepadPreferencesRepository`).
- **Touchpad & Air Mouse:** Cursor táctil (`1 toque = clic izquierdo`, `2 toques = clic derecho`), botones izquierdo/central/derecho y **Air Mouse** por giroscopio (`Sensor.TYPE_GYROSCOPE`) con ajuste de sensibilidad e inversión de ejes `X/Y`.
- **Teclado Remoto y Comandos Rápidos:** Envío de texto UTF-8 en ráfaga, teclas de navegación y combinaciones de teclado hacia Windows.
- **Triple Transporte:**
  - **Bluetooth HID nativo** (`BluetoothHidDevice` + perfil SDP).
  - **Wi-Fi UDP** (`8888`) con unicast a IP objetivo y broadcast de subred.
  - **Cable USB TCP** (`8888`) con `tcpNoDelay = true` para minimizar latencia.

### PC Bridge (`pc_bridge/mando_pc_bridge.py`)
- Multiplexa con `select.select` conexiones **USB TCP** (con buffer por cliente y *framing* incremental seguro) y datagramas **Wi-Fi UDP** en el puerto `8888`.
- Emula un control **Xbox 360 (`VX360Gamepad`)** mediante `vgamepad` + driver **ViGEmBus**.
- Inyecta eventos nativos de mouse y teclado en Windows vía `ctypes.windll.user32`.

## Protocolo Binario

Todos los frames inician con el byte mágico `0x4D` (`'M'`):

| Cabecera | Tipo | Longitud | Payload |
| :--- | :--- | :--- | :--- |
| `MH` (`0x4D 0x48`) | Gamepad | `12 bytes` | `[seq, LX, LY, RX, RY, hat, btnLo, btnHi, L2, R2]` |
| `MM` (`0x4D 0x4D`) | Mouse / Air Mouse | `8 bytes` | `[seq, buttons, dx, dy, wheel, 0x00]` |
| `MK` (`0x4D 0x4B`) | Keyboard | `8 bytes` | `[seq, modifier, hid_keycode, 0, 0, 0]` |
| `MT` (`0x4D 0x54`) | Texto UTF-8 | `4 + N bytes` | `[seq, len(<=250), utf8_bytes...]` |

## Estructura del Repositorio

```text
mandohid-android-pc/
├── app/src/main/java/com/luisfernando/mandohid/
│   ├── bluetooth/          # BluetoothHidManager y descriptores HidConstants
│   ├── data/               # Persistencia de layout con DataStore Preferences
│   ├── ui/                 # MainViewModel, navegación Compose, Gamepad/Touchpad/Keyboard
│   └── wifi/               # GamepadWifiManager (UDP + USB TCP)
├── pc_bridge/
│   ├── mando_pc_bridge.py  # Receptor TCP/UDP + framing + ViGEmBus + user32
│   └── requirements.txt    # Dependencia vgamepad
└── gradle/                 # Wrapper y catálogo de dependencias (libs.versions.toml)
```

## Puesta en Marcha

### 1. En el PC (Windows)
1. Instala el driver gratuito **[ViGEmBus](https://github.com/nefarius/ViGEmBus/releases/latest)** para habilitar el mando virtual Xbox 360.
2. Instala las dependencias de Python y ejecuta el puente:
   ```bash
   pip install -r pc_bridge/requirements.txt
   python pc_bridge/mando_pc_bridge.py
   ```
   El script mostrará tu IP local y abrirá los puertos `8888` TCP y UDP.

### 2. En Android
1. Abre la raíz del proyecto en **Android Studio** (requiere JDK 11+ / Gradle Android Plugin configurado).
2. Compila e instala en un dispositivo físico Android 9+ (`minSdk = 28`).
3. Selecciona modo **Cable USB** (con anclaje USB / `adb reverse tcp:8888 tcp:8888`) o **Wi-Fi** ingresando la IP mostrada por `mando_pc_bridge.py`.

## Tecnologías Utilizadas
- **Android / Kotlin:** Jetpack Compose, Material 3, StateFlow, Coroutines, DataStore Preferences, SensorManager, BluetoothHidDevice.
- **PC Bridge / Windows:** Python 3, `socket` + `select`, `vgamepad` (ViGEmBus), Windows `user32` via `ctypes`.

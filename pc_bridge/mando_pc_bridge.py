# ==============================================================================
# MandoHID PC Bridge Receiver (WiFi UDP + USB TCP -> Xbox360 + Mouse + Keyboard)
# ==============================================================================
# Requisitos en PC Windows:
#   1. Instala Python de https://www.python.org/
#   2. Instala la librería vgamepad en CMD:
#          pip install vgamepad
#   3. IMPORTANTE: Para que Windows cree el mando virtual de Xbox 360,
#      debes tener instalado el driver gratuito ViGEmBus:
#          https://github.com/nefarius/ViGEmBus/releases/latest
#   4. Ejecuta este script desde la raíz del repositorio:
#          python pc_bridge/mando_pc_bridge.py
# ==============================================================================

import socket
import select
import sys
import time
import ctypes

try:
    import vgamepad as vg
except ImportError:
    print("\n[ERROR CRÍTICO] No se encontró la librería 'vgamepad'.")
    print("Por favor abre CMD o PowerShell como Administrador y ejecuta:")
    print("    pip install vgamepad\n")
    input("Presiona Enter para salir...")
    sys.exit(1)

LISTEN_PORT = 8888

# Constantes de Eventos de Mouse de Windows User32
MOUSEEVENTF_MOVE      = 0x0001
MOUSEEVENTF_LEFTDOWN  = 0x0002
MOUSEEVENTF_LEFTUP    = 0x0004
MOUSEEVENTF_RIGHTDOWN = 0x0008
MOUSEEVENTF_RIGHTUP   = 0x0010
MOUSEEVENTF_MIDDLEDOWN= 0x0020
MOUSEEVENTF_MIDDLEUP  = 0x0040
MOUSEEVENTF_WHEEL     = 0x0800

# Bitmasks de Botones de Mando
BTN_SQUARE   = 1 << 0  # X
BTN_CROSS    = 1 << 1  # A
BTN_CIRCLE   = 1 << 2  # B
BTN_TRIANGLE = 1 << 3  # Y
BTN_L1       = 1 << 4  # LB
BTN_R1       = 1 << 5  # RB
BTN_L2       = 1 << 6  # LT Digital
BTN_R2       = 1 << 7  # RT Digital
BTN_SHARE    = 1 << 8  # View / Back
BTN_OPTIONS  = 1 << 9  # Menu / Start
BTN_L3       = 1 << 10 # L3
BTN_R3       = 1 << 11 # R3
BTN_HOME     = 1 << 12 # Xbox Guide / Home

# Estado anterior de botones de mouse para detección de clics
last_mouse_buttons = 0

def process_mouse_packet(data):
    global last_mouse_buttons
    if len(data) >= 7:
        buttons = data[3]
        dx = data[4]
        if dx > 127: dx -= 256
        dy = data[5]
        if dy > 127: dy -= 256
        wheel = data[6]
        if wheel > 127: wheel -= 256

        # Mover Cursor
        if dx != 0 or dy != 0:
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_MOVE, int(dx * 2.5), int(dy * 2.5), 0, 0)

        # Rueda Scroll
        if wheel != 0:
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_WHEEL, 0, 0, int(wheel * 120), 0)

        # Clic Izquierdo (Bit 0)
        if (buttons & 1) and not (last_mouse_buttons & 1):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_LEFTDOWN, 0, 0, 0, 0)
        elif not (buttons & 1) and (last_mouse_buttons & 1):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_LEFTUP, 0, 0, 0, 0)

        # Clic Derecho (Bit 1)
        if (buttons & 2) and not (last_mouse_buttons & 2):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_RIGHTDOWN, 0, 0, 0, 0)
        elif not (buttons & 2) and (last_mouse_buttons & 2):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_RIGHTUP, 0, 0, 0, 0)

        # Clic Central (Bit 2)
        if (buttons & 4) and not (last_mouse_buttons & 4):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_MIDDLEDOWN, 0, 0, 0, 0)
        elif not (buttons & 4) and (last_mouse_buttons & 4):
            ctypes.windll.user32.mouse_event(MOUSEEVENTF_MIDDLEUP, 0, 0, 0, 0)

        last_mouse_buttons = buttons

def process_keyboard_packet(data):
    if len(data) >= 5:
        modifier = data[3]
        keycode  = data[4]

        VK_LWIN    = 0x5B
        VK_CONTROL = 0x11
        VK_SHIFT   = 0x10
        VK_MENU    = 0x12 # Alt

        if modifier & 0x08: # Win Key
            ctypes.windll.user32.keybd_event(VK_LWIN, 0, 0, 0)
            time.sleep(0.02)
            ctypes.windll.user32.keybd_event(VK_LWIN, 0, 2, 0)
        elif modifier & 0x01: # Ctrl
            ctypes.windll.user32.keybd_event(VK_CONTROL, 0, 0, 0)
            if keycode != 0:
                vk = hid_to_vk(keycode)
                if vk:
                    ctypes.windll.user32.keybd_event(vk, 0, 0, 0)
                    time.sleep(0.02)
                    ctypes.windll.user32.keybd_event(vk, 0, 2, 0)
            ctypes.windll.user32.keybd_event(VK_CONTROL, 0, 2, 0)
        elif keycode != 0:
            vk = hid_to_vk(keycode)
            if vk:
                ctypes.windll.user32.keybd_event(vk, 0, 0, 0)
                time.sleep(0.02)
                ctypes.windll.user32.keybd_event(vk, 0, 2, 0)

def process_text_packet(data):
    if len(data) >= 4:
        length = data[3]
        text = data[4:4+length].decode('utf-8', errors='ignore')
        for char in text:
            vk = ord(char.upper())
            if (char >= 'a' and char <= 'z') or (char >= 'A' and char <= 'Z') or (char >= '0' and char <= '9'):
                ctypes.windll.user32.keybd_event(vk, 0, 0, 0)
                time.sleep(0.01)
                ctypes.windll.user32.keybd_event(vk, 0, 2, 0)
            elif char == ' ':
                ctypes.windll.user32.keybd_event(0x20, 0, 0, 0)
                time.sleep(0.01)
                ctypes.windll.user32.keybd_event(0x20, 0, 2, 0)

def hid_to_vk(keycode):
    if keycode >= 0x04 and keycode <= 0x1D: # A-Z
        return ord('A') + (keycode - 0x04)
    if keycode >= 0x1E and keycode <= 0x27: # 1-0
        return ord('1') + (keycode - 0x1E) if keycode < 0x27 else ord('0')
    if keycode == 0x28: return 0x0D # Enter
    if keycode == 0x29: return 0x1B # Esc
    if keycode == 0x2A: return 0x08 # Backspace
    if keycode == 0x2B: return 0x09 # Tab
    if keycode == 0x2C: return 0x20 # Space
    if keycode == 0x4F: return 0x27 # Right
    if keycode == 0x50: return 0x25 # Left
    if keycode == 0x51: return 0x28 # Down
    if keycode == 0x52: return 0x26 # Up
    if keycode == 0x3D: return 0x73 # F4
    return None

def process_gamepad_packet(gamepad, data):
    if len(data) >= 12:
        left_x    = data[3]
        left_y    = data[4]
        right_x   = data[5]
        right_y   = data[6]
        hat       = data[7]
        buttons   = data[8] | (data[9] << 8)
        l2_analog = data[10]
        r2_analog = data[11]

        norm_left_x  = int(((left_x - 128) / 128.0) * 32767)
        norm_left_y  = int((-(left_y - 128) / 128.0) * 32767)
        norm_right_x = int(((right_x - 128) / 128.0) * 32767)
        norm_right_y = int((-(right_y - 128) / 128.0) * 32767)

        gamepad.left_joystick(x_value=norm_left_x, y_value=norm_left_y)
        gamepad.right_joystick(x_value=norm_right_x, y_value=norm_right_y)

        gamepad.left_trigger(value=l2_analog)
        gamepad.right_trigger(value=r2_analog)

        if hat in (0, 1, 7): gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_UP)
        else:                gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_UP)

        if hat in (3, 4, 5): gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_DOWN)
        else:                gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_DOWN)

        if hat in (5, 6, 7): gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_LEFT)
        else:                gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_LEFT)

        if hat in (1, 2, 3): gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_RIGHT)
        else:                gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_DPAD_RIGHT)

        if buttons & BTN_CROSS:    gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_A)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_A)

        if buttons & BTN_CIRCLE:   gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_B)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_B)

        if buttons & BTN_SQUARE:   gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_X)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_X)

        if buttons & BTN_TRIANGLE: gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_Y)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_Y)

        if buttons & BTN_L1:       gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_SHOULDER)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_SHOULDER)

        if buttons & BTN_R1:       gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_SHOULDER)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_SHOULDER)

        if buttons & BTN_SHARE:    gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_BACK)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_BACK)

        if buttons & BTN_OPTIONS:  gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_START)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_START)

        if buttons & BTN_L3:       gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_THUMB)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_LEFT_THUMB)

        if buttons & BTN_R3:       gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_THUMB)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_RIGHT_THUMB)

        if buttons & BTN_HOME:     gamepad.press_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_GUIDE)
        else:                      gamepad.release_button(button=vg.XUSB_BUTTON.XUSB_GAMEPAD_GUIDE)

        gamepad.update()

def extract_tcp_frames(buf: bytearray):
    """Extrae frames binarios completos desde un buffer TCP incremental.

    Protocolo:
      - 'MH' (0x4D 0x48): 12 bytes (Gamepad)
      - 'MM' (0x4D 0x4D):  8 bytes (Mouse / Air Mouse)
      - 'MK' (0x4D 0x4B):  8 bytes (Keyboard)
      - 'MT' (0x4D 0x54):  4 + buf[3] bytes (UTF-8 text burst)
    """
    frames = []
    while len(buf) >= 2:
        if buf[0] != 0x4D:
            next_sync = buf.find(b"\x4d", 1)
            if next_sync == -1:
                buf.clear()
                break
            del buf[:next_sync]
            continue

        pkg_type = buf[1]
        if pkg_type == 0x48:  # 'H' -> Gamepad
            frame_len = 12
        elif pkg_type in (0x4D, 0x4B):  # 'M' -> Mouse, 'K' -> Keyboard
            frame_len = 8
        elif pkg_type == 0x54:  # 'T' -> Text Sequence
            if len(buf) < 4:
                break
            frame_len = 4 + buf[3]
        else:
            del buf[0]
            continue

        if len(buf) < frame_len:
            break

        frames.append(bytes(buf[:frame_len]))
        del buf[:frame_len]
    return frames


def handle_incoming_data(gamepad, data):
    if len(data) >= 3 and data[0] == 0x4D:
        pkg_type = data[1]
        if pkg_type == 0x48: # 'H' -> Gamepad
            process_gamepad_packet(gamepad, data)
        elif pkg_type == 0x4D: # 'M' -> Mouse
            process_mouse_packet(data)
        elif pkg_type == 0x4B: # 'K' -> Keyboard
            process_keyboard_packet(data)
        elif pkg_type == 0x54: # 'T' -> Text Sequence
            process_text_packet(data)

def main():
    print("=" * 75)
    print(" 🎮 RECEPTOR UNIVERSAL MANDO + MOUSE + TECLADO (CABLE USB / WIFI)")
    print("=" * 75)

    try:
        gamepad = vg.VX360Gamepad()
        print(" [OK] Driver Mando Virtual Xbox 360 Inicializado.")
        print(" [OK] Controlador Universal Mouse & Teclado Windows Activo.")
    except Exception as e:
        print("\n [ERROR AL CREAR EL MANDO VIRTUAL] ->", e)
        print(" Para que Windows cree el mando de Xbox 360, instala el Driver ViGEmBus:")
        print(" 🔗 Descarga oficial: https://github.com/nefarius/ViGEmBus/releases/latest\n")
        input("Presiona Enter para salir...")
        sys.exit(1)

    udp_sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        udp_sock.bind(("0.0.0.0", LISTEN_PORT))
    except Exception as e:
        print(f"\n [ERROR] No se pudo abrir puerto UDP {LISTEN_PORT}: {e}")
        input("Presiona Enter para salir...")
        sys.exit(1)

    tcp_server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    tcp_server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    try:
        tcp_server.bind(("0.0.0.0", LISTEN_PORT))
        tcp_server.listen(5)
    except Exception as e:
        print(f"\n [ERROR] No se pudo abrir puerto TCP {LISTEN_PORT}: {e}")

    hostname = socket.gethostname()
    local_ip = "127.0.0.1"
    try:
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        local_ip = s.getsockname()[0]
        s.close()
    except Exception:
        pass

    print(f" -> IP de esta PC en red local: \033[92m{local_ip}\033[0m")
    print(f" -> Puerto de escucha (TCP/UDP): {LISTEN_PORT}")
    print("=" * 75)
    print(" [SISTEMA] Escuchando Mando, Mouse, Air Mouse y Teclado por Cable USB / WiFi...\n")

    inputs = [udp_sock, tcp_server]
    tcp_clients = []
    tcp_buffers = {}
    packet_count = 0
    last_log_time = 0

    while True:
        try:
            readable, _, _ = select.select(inputs + tcp_clients, [], [], 0.5)

            for s in readable:
                if s is tcp_server:
                    client_conn, client_addr = tcp_server.accept()
                    tcp_clients.append(client_conn)
                    tcp_buffers[client_conn] = bytearray()
                    print(f"\n [⚡ CABLE USB CONECTADO] de {client_addr[0]}")
                elif s in tcp_clients:
                    try:
                        data = s.recv(1024)
                        if data:
                            buf = tcp_buffers.setdefault(s, bytearray())
                            buf.extend(data)
                            for frame in extract_tcp_frames(buf):
                                packet_count += 1
                                handle_incoming_data(gamepad, frame)
                            now = time.time()
                            if now - last_log_time > 0.15:
                                last_log_time = now
                                print(f"\r [⚡ CABLE USB] Paquetes: {packet_count} ", end="", flush=True)
                        else:
                            tcp_clients.remove(s)
                            tcp_buffers.pop(s, None)
                            s.close()
                    except Exception:
                        if s in tcp_clients:
                            tcp_clients.remove(s)
                        tcp_buffers.pop(s, None)
                        s.close()
                elif s is udp_sock:
                    data, addr = udp_sock.recvfrom(512)
                    packet_count += 1
                    handle_incoming_data(gamepad, data)
                    now = time.time()
                    if now - last_log_time > 0.15:
                        last_log_time = now
                        print(f"\r [📡 WIFI UDP de {addr[0]}] Paquetes: {packet_count} ", end="", flush=True)

        except KeyboardInterrupt:
            print("\n\n [INFO] Cerrando receptor MandoHID PC Bridge...")
            break
        except Exception as e:
            pass

if __name__ == "__main__":
    main()

// FRAGMENT
// Connection state for the web room as JSON: wifi, ssid, ip, on, bt and "devs" with the paired Bluetooth devices.
// etype: 1 other, 2 phone, 3 computer, 4 audio, 5 headphones, 6 headset or hands-free, 8 mouse, 9 gamepad or joystick, 10 other input, 11 keyboard.
// Suggested name: connectionsJson
public final JSONObject k7() throws org.json.JSONException {
    boolean connected = q8();
    JSONObject result = new JSONObject().put("wifi", connected).put("ssid", connected ? r8() : "").put("ip", l4());
    Activity activity = X0;
    boolean wifiOn;
    if (connected) {
        wifiOn = true;
    } else {
        try {
            wifiOn = ((WifiManager) activity.getApplicationContext().getSystemService("wifi")).isWifiEnabled();
        } catch (Throwable ignored) {
            wifiOn = false;
        }
    }
    result = result.put("on", wifiOn);
    boolean bluetoothOn;
    try {
        bluetoothOn = ((BluetoothManager) activity.getSystemService("bluetooth")).getAdapter().isEnabled();
    } catch (Throwable ignored) {
        bluetoothOn = false;
    }
    result = result.put("bt", bluetoothOn);
    JSONArray devices = new JSONArray();
    try {
        if (v0.a(activity)) {
            Iterator iterator = ((BluetoothManager) activity.getSystemService("bluetooth")).getAdapter().getBondedDevices().iterator();
            int id = 0;
            while (iterator.hasNext()) {
                BluetoothDevice device = (BluetoothDevice) iterator.next();
                BluetoothClass deviceClass = device.getBluetoothClass();
                int minor = deviceClass == null ? 0 : deviceClass.getDeviceClass();
                int major = deviceClass == null ? 0 : deviceClass.getMajorDeviceClass();
                int type;
                if (major == 1024) {
                    type = minor == 1048 ? 5 : minor == 1044 || minor == 1064 ? 6 : 4;
                } else if (major == 1280) {
                    if ((minor & 64) != 0) {
                        type = 11;
                    } else if ((minor & 128) != 0) {
                        type = 8;
                    } else {
                        type = (minor & 60) == 4 ? 9 : 10;
                    }
                } else {
                    type = major == 512 ? 2 : major == 256 ? 3 : 1;
                }
                boolean deviceConnected;
                try {
                    deviceConnected = Boolean.TRUE.equals(device.getClass().getMethod("isConnected", null).invoke(device, null));
                } catch (Throwable ignored) {
                    deviceConnected = false;
                }
                int battery;
                try {
                    battery = ((Integer) device.getClass().getMethod("getBatteryLevel", null).invoke(device, null)).intValue();
                } catch (Throwable ignored) {
                    battery = -1;
                }
                id++;
                JSONObject entry = new JSONObject().put("id", id).put("etype", type).put("mac", device.getAddress()).put("name", device.getName() == null ? "Bluetooth device" : device.getName()).put("is_connected", deviceConnected);
                if (deviceConnected && battery >= 0) {
                    entry.put("battery_percent", battery);
                }
                devices.put(entry);
            }
        }
    } catch (Throwable ignored) {
    }
    return result.put("devs", devices);
}

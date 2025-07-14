package com.edurole.ibuy;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

/**
 * A class to manage the classic Bluetooth connection and data reading from a Protimeter device.
 *
 * This class handles finding a paired Protimeter device, connecting to it using the
 * standard Serial Port Profile (SPP), and reading data from it.
 */
public class ProtimeterSave {

    private static final String TAG = "bluePro";
    private static final String PROTIMETER_DEVICE_NAME = "protimeter";

    // Standard UUID for the Serial Port Profile (SPP)
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final int REQUEST_BLUETOOTH_CONNECT = 1001;

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private BluetoothSocket bluetoothSocket;
    private InputStream inputStream;
    private OutputStream outputStream;
    private MoistureListener moistureListener;
    private boolean isRunning = false;
    private Utility utility;

    public ProtimeterSave(Context context){
        this.context = context;
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (this.bluetoothAdapter == null) {
            Log.e(TAG, "Bluetooth is not supported on this device.");
        }
        utility = new Utility(context);
    }

//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//        if (requestCode == REQUEST_BLUETOOTH_CONNECT) {
//            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                // Permission granted, proceed with Bluetooth operations
//                proceedWithBluetooth();
//            } else {
//                // Permission denied, handle accordingly (e.g., show a message)
//                Toast.makeText(this, "Bluetooth permission is required", Toast.LENGTH_SHORT).show();
//            }
//        }
//    }

    public interface MoistureListener {
        void onMoistureLevelChanged(float moistureLevel);
        void onDeviceConnected();
        void onDeviceDisconnected();
        void onPermissionDenied();
        void onError(String message);
    }

    public void setMoistureListener(MoistureListener listener) {
        this.moistureListener = listener;
    }

    public void connect() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            if (moistureListener != null) moistureListener.onError("Bluetooth is not enabled. Enable it and try again.");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                moistureListener.onPermissionDenied();
                return;
            }
        }

        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        BluetoothDevice protimeterDevice = null;
        for (BluetoothDevice device : pairedDevices) {
            if (PROTIMETER_DEVICE_NAME.equalsIgnoreCase(device.getName())) {
                protimeterDevice = device;
                break;
            }
        }

        if (protimeterDevice == null) {
            if (moistureListener != null) moistureListener.onError("Protimeter device not found in paired devices.");
            return;
        }

        try {
            bluetoothSocket = protimeterDevice.createRfcommSocketToServiceRecord(SPP_UUID);
            bluetoothSocket.connect();
            inputStream = bluetoothSocket.getInputStream();
            outputStream = bluetoothSocket.getOutputStream();
            isRunning = true;
            new Thread(this::listenForData).start();
            handler.post(() -> {
                if (moistureListener != null) moistureListener.onDeviceConnected();
            });
        } catch (IOException e) {
            Log.e(TAG, "Failed to connect to Protimeter device", e);
            if (moistureListener != null) moistureListener.onError("Failed to connect: " + e.getMessage());
            disconnect();
        }
    }

    public void disconnect() {
        isRunning = false;
        try {
            if (inputStream != null) inputStream.close();
            if (outputStream != null) outputStream.close();
            if (bluetoothSocket != null) bluetoothSocket.close();
            handler.post(() -> {
                if (moistureListener != null) moistureListener.onDeviceDisconnected();
            });
        } catch (IOException e) {
            Log.e(TAG, "Error disconnecting", e);
        }
    }

    private void listenForData() {
        byte[] buffer = new byte[1024];
        int bytes;

        while (isRunning) {
            try {
                bytes = inputStream.read(buffer);
                byte[] data = new byte[bytes];
                System.arraycopy(buffer, 0, data, 0, bytes);
                float moistureLevel = parseMoistureData(data);
                handler.post(() -> {
                    if (moistureListener != null) {
                        moistureListener.onMoistureLevelChanged(moistureLevel);
                    }
                });
            } catch (IOException e) {
                if (isRunning) {
                    Log.e(TAG, "Error reading from input stream", e);
                    handler.post(() -> {
                        if (moistureListener != null) moistureListener.onError("Connection lost.");
                    });
                    disconnect();
                }
                break;
            }
        }
    }

    /**
     * Parses the byte array from the Bluetooth stream into a float.
     *
     * --- IMPORTANT ---
     * This is a placeholder implementation. You will need to understand how the
     * Protimeter device encodes the moisture level data and implement the correct parsing logic here.
     *
     * @param data The raw byte data from the stream.
     * @return The parsed moisture level as a float.
     */
    private float parseMoistureData(byte[] data) {
        // Placeholder: Assumes the data is a simple integer in the first two bytes (little-endian).
        if (data != null && data.length >= 2) {
            int rawValue = ((data[1] & 0xFF) << 8) | (data[0] & 0xFF);
            // Example conversion: might need scaling or other calculations.
            return rawValue / 100.0f;
        }
        return 0.0f;
    }
}

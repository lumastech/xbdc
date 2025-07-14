package com.edurole.ibuy;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

/**
 * A class to manage the classic Bluetooth connection and data reading from a Protimeter device.
 *
 * This class handles finding a Protimeter device (paired or unpaired), connecting to it using the
 * standard Serial Port Profile (SPP), and reading data from it.
 */
public class Protimeter {

    private static final String TAG = "bluePro";
    private static final String PROTIMETER_DEVICE_NAME = "protimeter";
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 1001;
    private static final int REQUEST_LOCATION_PERMISSION = 1002;

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private BluetoothSocket bluetoothSocket;
    private InputStream inputStream;
    private OutputStream outputStream;
    private MoistureListener moistureListener;
    private boolean isRunning = false;
    private Utility utility;
    private BluetoothDevice protimeterDevice;

    public Protimeter(Context context) {
        this.context = context;
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (this.bluetoothAdapter == null) {
            Log.e(TAG, "Bluetooth is not supported on this device.");
        }
        utility = new Utility(context);
    }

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

        // Check permissions
        if (!checkPermissions()) {
            requestPermissions();
            return;
        }

        // Try paired devices first
        protimeterDevice = findPairedDevice();
        if (protimeterDevice != null) {
            connectToDevice(protimeterDevice);
        } else {
            // Start discovery for unpaired devices
            Toast.makeText(context, "Starting discovery...", Toast.LENGTH_SHORT).show();
            startDiscovery();
        }
    }

    private boolean checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
        return true; // Pre-Android 6.0, permissions are granted at install time
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                    (Activity) context,
                    new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT},
                    REQUEST_BLUETOOTH_PERMISSIONS
            );
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(
                    (Activity) context,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION
            );
        }
    }

    private BluetoothDevice findPairedDevice() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                if (PROTIMETER_DEVICE_NAME.equalsIgnoreCase(device.getName())) {
                    return device;
                }
            }
        }
        return null;
    }

    private void startDiscovery() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        context.registerReceiver(discoveryReceiver, filter);
    Log.e(TAG, "Starting discovery...");
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
            if (bluetoothAdapter.isDiscovering()) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
        Log.e(TAG, "CHECK Starting discovery...");
        bluetoothAdapter.startDiscovery();
    }

    private final BroadcastReceiver discoveryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                    String deviceName = device.getName();
                    if (deviceName != null && PROTIMETER_DEVICE_NAME.equalsIgnoreCase(deviceName)) {
                        protimeterDevice = device;
                        bluetoothAdapter.cancelDiscovery();
                        connectToDevice(protimeterDevice);
                    }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                if (protimeterDevice == null) {
                    handler.post(() -> {
                        if (moistureListener != null) moistureListener.onError("Protimeter device not found.");
                    });
                }
                try {
                    context.unregisterReceiver(this);
                } catch (IllegalArgumentException e) {
                    Log.e(TAG, "Receiver not registered", e);
                }
            }
        }
    };

    private void connectToDevice(BluetoothDevice device) {
        try {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                bluetoothSocket.connect();
                inputStream = bluetoothSocket.getInputStream();
                outputStream = bluetoothSocket.getOutputStream();
                isRunning = true;
                new Thread(this::listenForData).start();
                handler.post(() -> {
                    if (moistureListener != null) moistureListener.onDeviceConnected();
                });
            }
        } catch (IOException e) {
            Log.e(TAG, "Failed to connect to Protimeter device", e);
            handler.post(() -> {
                if (moistureListener != null) moistureListener.onError("Failed to connect: " + e.getMessage());
            });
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

    private float parseMoistureData(byte[] data) {
        if (data != null && data.length >= 2) {
            int rawValue = ((data[1] & 0xFF) << 8) | (data[0] & 0xFF);
            return rawValue / 100.0f;
        }
        return 0.0f;
    }

    // Call this in your Activity's onDestroy to clean up
    public void cleanup() {
        disconnect();
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (bluetoothAdapter != null && bluetoothAdapter.isDiscovering()) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.cancelDiscovery();
            }
        }
        try {
            context.unregisterReceiver(discoveryReceiver);
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Receiver not registered", e);
        }
    }

    // Call this from Activity's onRequestPermissionsResult
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS || requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                connect();
            } else {
                handler.post(() -> {
                    if (moistureListener != null) moistureListener.onPermissionDenied();
                });
            }
        }
    }
}
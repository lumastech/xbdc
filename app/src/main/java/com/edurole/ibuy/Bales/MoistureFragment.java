package com.edurole.ibuy.Bales;

import static androidx.core.content.ContextCompat.getSystemService;

import android.Manifest;
import android.app.Activity;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.DataSync;
import com.edurole.ibuy.LoginActivity;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.Bale;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.Protimeter;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MoistureFragment extends Fragment {
    private Context context;
    private Utility utility;
    private Protimeter protimeter;
    DataSync dataSync;
    private NavListener listener;
    private String scanType;
    private PreviewView previewView;
    private TextView tvResult;
    private String scanResult;
    CheckBox actionCheckBox;
    private ExecutorService cameraExecutor;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private EditText baleMoisture;
    private EditText baleID;
    private Button saveBtn;
    CheckBox baleStatus;
    ArrayAdapter<String> listAdapter;
    private Bale bale;
    Spinner baleComment;
    View commentCont;
    ArrayList<String> baleCommentList = new ArrayList<>(
            Arrays.asList("Moldy", "Mixed TFA", "Dry", "Wet", "Underweight", "Overweight", "NTRM", "Price dispute"));

    private long lastScanTime = 0;
    private static final long SCAN_INTERVAL_MS = 1000;
    private static final int REQUEST_BLUETOOTH_CONNECT = 1001;
    private static final int REQUEST_LOCATION_PERMISSION = 1002;
    String lastScan;

    public MoistureFragment() {
        // Required empty public constructor
    }

    public static ClassificationFragment newInstance() {
        return new ClassificationFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_moisture, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        protimeter = new Protimeter(context);
        dataSync = new DataSync(context);
        bale = new Bale();
        baleMoisture = view.findViewById(R.id.etBaleMoisture);
        baleID = view.findViewById(R.id.etBale);
        baleStatus = view.findViewById(R.id.etBaleStatus);
        baleComment = view.findViewById(R.id.etComment);
        commentCont = view.findViewById(R.id.comment_cont);
        previewView = view.findViewById(R.id.previewView);
        tvResult = view.findViewById(R.id.tvResult);
        saveBtn = view.findViewById(R.id.save_btn);
        commentCont.setVisibility(View.GONE);

        listAdapter = new ArrayAdapter<String>(requireContext(), R.layout.dropdown_item, baleCommentList);
        listAdapter.setDropDownViewResource(android.R.layout.simple_dropdown_item_1line);
        baleComment.setAdapter(listAdapter);

        baleComment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                bale.setComment(baleCommentList.get(pos));
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        baleStatus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (baleStatus.isChecked()) {
                    commentCont.setVisibility(View.VISIBLE);
                } else {
                    commentCont.setVisibility(View.GONE);
                }
            }
        });

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (!baleID.getText().toString().trim().isEmpty()) {
                        bale.setId(Long.parseLong(baleID.getText().toString().trim()));
                        baleID.setError(null);
                    } else {
                        baleID.setError("Bale ID is required");
                        return;
                    }

                    if (!baleMoisture.getText().toString().trim().isEmpty()) {
                        bale.setMoisture(Float.parseFloat(baleMoisture.getText().toString().trim()));
                    } else {
                        baleMoisture.setError("Please enter moisture value");
                        return;
                    }
                    post(bale);
                } catch (Exception e) {
                    utility.generalDialog("Error :" + e.getMessage());
                }
            }
        });

        // Check camera permissions
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[] { Manifest.permission.CAMERA },
                    CAMERA_PERMISSION_REQUEST_CODE);
        }

        // Initialize camera executor
        cameraExecutor = Executors.newSingleThreadExecutor();
//        startCamera();

        protimeter.setMoistureListener(new Protimeter.MoistureListener() {
            @Override
            public void onMoistureLevelChanged(float moistureLevel) {
                baleMoisture.setText(String.valueOf(moistureLevel));
            }

            @Override
            public void onDeviceConnected() {
                Toast.makeText(context, "Protimeter device connected.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeviceDisconnected() {
                utility.generalDialog("Protimeter device disconnected.");
            }

            @Override
            public void onPermissionDenied() {
                initializeBluetooth(context);
            }

            @Override
            public void onError(String message) {
                utility.generalDialog(message);
            }


        });

        protimeter.connect();
    }



    private void initializeBluetooth(Context context) {
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null) {
            utility.generalDialog("Device does not support Bluetooth");
            return;
        }

        // Android 6.0 (API 23)
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    (Activity) context,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION
            );
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        (Activity) context,
                        new String[]{Manifest.permission.BLUETOOTH_CONNECT},
                        REQUEST_BLUETOOTH_CONNECT
                );
                return;
            }
        }
        proceedWithBluetooth();
    }

    private void proceedWithBluetooth() {
        // Your Bluetooth initialization code here
        utility.generalDialog("Bluetooth ready");
        Toast.makeText(context, "Bluetooth ready", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_CONNECT) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                proceedWithBluetooth();
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, Manifest.permission.BLUETOOTH_CONNECT)) {
                    // Direct user to settings
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + context.getPackageName()));
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "Bluetooth permission is required", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void post(Bale data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()) {
            Call<ApiResponse> registerResponseCall = Api.apiCall().baleMoisture(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()) {
                        assert response.body() != null;
                        if (response.body().isSuccess()) {
                            utility.vibrate(100);

                            if (response.body().getMessage() != null) {
                                Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Bale moisture updated!", Toast.LENGTH_SHORT).show();
                            }

                            popBack(R.id.nav_moisture_check, true);
                        } else {
                            if (response.body().getMessage() != null) {
                                utility.generalDialog(response.body().getMessage());
                            } else {
                                utility.generalDialog("We received Unexpected response! Please try again");
                            }
                        }
                        dialog.dismiss();
                    } else {
                        dialog.dismiss();
                        if (response.code() == 401){
                            utility.logout();
                        }else {
                            utility.generalDialog("We received Unexpected response! Please try again");
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : " + t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")) {
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        } else {
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    private void popBack(int id, boolean refresh) {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(id, true);
        if (refresh) {
            if (listener != null) {
                listener.onButtonClicked(id);
            }
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof NavListener) {
            listener = (NavListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider
                .getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
                    try {
                        ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                        // Set up the preview use case
                        Preview preview = new Preview.Builder().build();
                        preview.setSurfaceProvider(previewView.getSurfaceProvider());

                        // Set up the image analysis use case
                        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                        imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                            long currentTime = System.currentTimeMillis();

                            // Skip if we're still within the cooldown period
                            if (currentTime - lastScanTime < SCAN_INTERVAL_MS) {
                                imageProxy.close();
                                return;
                            }
                            // Convert ImageProxy to InputImage
                            InputImage image = InputImage.fromMediaImage(Objects.requireNonNull(imageProxy.getImage()),
                                    imageProxy.getImageInfo().getRotationDegrees());

                            // Initialize the barcode scanner
                            BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                                    .build();
                            BarcodeScanner scanner = BarcodeScanning.getClient(options);

                            // Process the image
                            scanner.process(image)
                                    .addOnSuccessListener(barcodes -> {
                                        for (Barcode barcode : barcodes) {
                                            String rawValue = barcode.getRawValue();
                                            if (rawValue != null) {
                                                // Update the UI with the scanned barcode
                                                requireActivity().runOnUiThread(() -> {
                                                    if (!Objects.equals(lastScan, rawValue)) {
                                                        tvResult.setText("Scanned: " + rawValue);
                                                        baleID.setText(rawValue);
                                                        lastScan = rawValue;
                                                        utility.vibrate(70);
                                                    }
                                                });
                                            }
                                        }
                                    })
                                    .addOnFailureListener(e -> Log.e("BarcodeScanner", "Barcode scanning failed", e))
                                    .addOnCompleteListener(task -> imageProxy.close());
                        });

                        // Bind the use cases to the camera
                        CameraSelector cameraSelector = new CameraSelector.Builder()
                                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                                .build();

                        cameraProvider.unbindAll();
                        Camera camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

                    } catch (ExecutionException | InterruptedException e) {
                        Log.e("BarcodeScanner", "Camera initialization failed", e);
                    }
                },
                ContextCompat.getMainExecutor(requireContext()));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Shut down the camera executor
        cameraExecutor.shutdown();
    }

}
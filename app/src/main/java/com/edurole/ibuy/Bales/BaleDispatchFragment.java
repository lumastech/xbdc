package com.edurole.ibuy.Bales;

import static androidx.core.content.ContextCompat.getSystemService;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import com.edurole.ibuy.Api;
import com.edurole.ibuy.Models.ApiResponse;
import com.edurole.ibuy.Models.BaleDispatch;
import com.edurole.ibuy.Models.Dispatch;
import com.edurole.ibuy.NavListener;
import com.edurole.ibuy.R;
import com.edurole.ibuy.Utility;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class BaleDispatchFragment extends Fragment {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private PreviewView previewView;
    private TextView tvResult;
    private String scanResult;
    CheckBox actionCheckBox;
    Button addBaleBtn, finishOpt;
    private ExecutorService cameraExecutor;
    Context context;
    Utility utility;
    BaleDispatch baleDispatch;
    ArrayList<BaleDispatch> baleDispatches;
    RecyclerView recyclerView;
    BaleDispatchAdapter baleDispatchAdapter;
    View cameraFrame;
    Dispatch dispatch;
    boolean posting = false;

    NavListener listener;
    public BaleDispatchFragment() {
        // Required empty public constructor
    }

    public static BaleDispatchFragment newInstance() {
        return new BaleDispatchFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bale_dispatch, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        context = getContext();
        utility = new Utility(context);
        dispatch = Utility.SELECT_DISPATCH;


        // Initialize views
        previewView = view.findViewById(R.id.previewView);
        tvResult = view.findViewById(R.id.tvResult);
        recyclerView = view.findViewById(R.id.recyclerView);
        actionCheckBox = view.findViewById(R.id.action_check_box);
        addBaleBtn = view.findViewById(R.id.add_btn);
        finishOpt = view.findViewById(R.id.finish_btn);
        cameraFrame = view.findViewById(R.id.camera_frame);

        if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
            addBaleBtn.setText("Receive");
            actionCheckBox.setChecked(false);
            actionCheckBox.setVisibility(View.GONE);
        }

        if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
            if (getActivity() != null && ((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
                ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("Bale Receiving");
            }
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        getDispatches(dispatch);

        finishOpt.setVisibility(View.GONE);
        cameraFrame.setVisibility(View.GONE);
        addBaleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addBaleBtn.setVisibility(View.GONE);
                cameraFrame.setVisibility(View.VISIBLE);
                finishOpt.setVisibility(View.VISIBLE);
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    startCamera();
                } else {
                    ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
                }
            }
        });

        finishOpt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dispatch.action = "update";
                if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
                    dispatch.Status = "Received";
                }else {
                    dispatch.Status = "In-transit";
                }
                updateDispatch(dispatch);
            }
        });

        // Check camera permissions
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
        }

        // Initialize camera executor
        cameraExecutor = Executors.newSingleThreadExecutor();
    }

    private void updateDispatch(Dispatch data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "Dispatching",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().postDispatch(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        assert response.body() != null;
                        if (response.body().isSuccess()){
                            Toast.makeText(context, "Bales Dispatched!", Toast.LENGTH_SHORT).show();
                            popBack();
                        }else{
                            utility.generalDialog("Bale Dispatch Failed!");
                        }
                        dialog.dismiss();
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(requireContext(), "Camera permission is required to scan barcodes", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void postBaleDispatch(BaleDispatch data){
        posting = true;
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //
            }
        });
        AlertDialog alertDialog;

        alertDialog = builder.create();
        ProgressDialog dialog = ProgressDialog.show(context, "Dispatching",
                "Please wait...", true);
        ConnectivityManager cm = (ConnectivityManager) getSystemService(context, ConnectivityManager.class);
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().postBaleDispatch(data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {

                    if (response.isSuccessful()){
                        assert response.body() != null;
                        if (response.body().isSuccess()){
                            if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
                                Toast.makeText(context, "Bale Received!", Toast.LENGTH_SHORT).show();
                            }else {
                                Toast.makeText(context, "Bale Dispatched!", Toast.LENGTH_SHORT).show();
                            }
                            scanResult = data.BaleID;
                            if (response.body().getBaleDispatches() != null){
                                baleDispatches = response.body().getBaleDispatches();
                                // Set up adapter
                                baleDispatchAdapter = new BaleDispatchAdapter(baleDispatches);
                                recyclerView.setAdapter(baleDispatchAdapter);
                            }
                        }else{
                            if (response.body().getMessage() != null){
                                utility.generalDialog(response.body().getMessage());
                            }else {
                                utility.generalDialog("Bale Dispatch Failed!");
                            }
                        }
                        dialog.dismiss();
                        posting = false;
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                    startCamera();
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    posting = false;
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext());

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
                            // Convert ImageProxy to InputImage
                            InputImage image = InputImage.fromMediaImage(Objects.requireNonNull(imageProxy.getImage()), imageProxy.getImageInfo().getRotationDegrees());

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
                                                    tvResult.setText("Scanned: " + rawValue);
                                                    baleDispatch = new BaleDispatch( rawValue, String.valueOf(dispatch.ID));
                                                    if (!posting) {
                                                        if (actionCheckBox.isChecked()){
                                                            baleDispatch.action = "delete";
                                                        }

                                                        if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
                                                            baleDispatch.action = "update";
                                                        }

                                                        if (!rawValue.equals(scanResult)) {
                                                            postBaleDispatch(baleDispatch);
                                                        }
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


    private void getDispatches(Dispatch data){
        if (Utility.DISPATCH_MODE != null && Utility.DISPATCH_MODE.equals("receiving")){
            data.action = "receiving";
        }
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
        if (cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected()){
            Call<ApiResponse> registerResponseCall = Api.apiCall().getBaleDispatches( data, utility.token());
            registerResponseCall.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call, @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful()){
                        assert response.body() != null;
                        if (response.body().isSuccess()){
                            baleDispatches = response.body().getBaleDispatches();
                            // Set up adapter
                            baleDispatchAdapter = new BaleDispatchAdapter(baleDispatches);
                            recyclerView.setAdapter(baleDispatchAdapter);
                        }else{
                            utility.generalDialog("We received an expected response! Please try again");
                        }
                        dialog.dismiss();
                    }else {
                        dialog.dismiss();
                        utility.generalDialog("We received an expected response! Please try again");
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call, @NonNull Throwable t) {
                    String message = "Error : "+t.getLocalizedMessage();
                    if (Objects.equals(t.getLocalizedMessage(), "End of input at line 1 column 1 path $")){
                        message = "We are having trouble connecting to the internet! Please make sure you have a working Internet connection.";
                    }
                    utility.generalDialog(message);
                    dialog.dismiss();
                    builder.setMessage(message);
                    alertDialog.show();
                }
            });
        }else{
            dialog.dismiss();
            utility.generalDialog("There is no Internet connection!");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Shut down the camera executor
        cameraExecutor.shutdown();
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

    private void popBack() {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack(R.id.nav_bale_dispatch, true);

    }


}
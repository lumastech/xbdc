package com.edurole.ibuy;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.edurole.ibuy.Models.Bank;
import com.edurole.ibuy.Models.Contract;
import com.edurole.ibuy.Models.Crop;
import com.edurole.ibuy.Models.Input;
import com.edurole.ibuy.Models.User;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.edurole.ibuy.databinding.ActivityMainBinding;



public class MainActivity extends AppCompatActivity implements NavListener {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;
    NavController navController;
    Utility utility;
    Context context;
    DataSync dataSync;
    User user;
    TextView testEnv;
    public static CardView cardView;
    private CardView progressBarCard;
    private TextView progressBarText;

    private static final int STORAGE_PERMISSION_REQUEST_CODE = 100;
    private static final int MANAGE_STORAGE_REQUEST_CODE = 101;

    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        context = getApplicationContext();
        utility = new Utility(context);
        dataSync = new DataSync(context);
//        dataSync.syncData();

        testEnv = findViewById(R.id.test_env);
        progressBarCard = findViewById(R.id.progress_bar_card);
        Utility.cardView = progressBarCard;
        progressBarText = findViewById(R.id.progress_bar_text);

        checkAndRequestPermissions();

        if (utility.readFile("baseurl") != null && utility.readFile("baseurl").startsWith("https://ibuytest")) {
            testEnv.setVisibility(View.VISIBLE);
        } else {
            testEnv.setVisibility(View.GONE);
        }

//        testEnv.setVisibility(View.VISIBLE);

        setSupportActionBar(binding.appBarMain.toolbar);
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home)
                .setOpenableLayout(drawer)
                .build();
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        getSupportFragmentManager().beginTransaction().replace(R.id.menu_fragment, new MenuFragment())
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN).commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    public void onNavigate(int id) {
        navController.navigate(id);
    }

    @Override
    public void onNavigate(int id, Bundle bundle) {
        navController.navigate(id, bundle);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.main, menu); // Inflate the menu
        super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            utility.logout();
            return true;
        }

//        if (item.getItemId() == R.id.action_sync) {
//            dataSync.refresh();
//            return true;
//        }

        if (item.getItemId() == R.id.action_backup) {
            growerDataBackup();
            bankDataBackup();
            inputDataBackup();
            contractDataBackup();
            cropDataBackup();
            return true;
        }

        if (item.getItemId() == R.id.action_restore) {
            growerDataRestore();
            bankDataRestore();
            inputDataRestore();
            contractDataRestore();
            cropDataRestore();
            return true;
        }

//        if (item.getItemId() == R.id.action_debug_files) {
//            listBackupFiles();
//            return true;
//        }

        return super.onOptionsItemSelected(item);
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        // For Android 10 and below, request traditional storage permissions
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) { // Android 10 and below
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
        } else {
            // For Android 11+, check MANAGE_EXTERNAL_STORAGE
            if (!Environment.isExternalStorageManager()) {
                requestManageExternalStoragePermission();
                return;
            }
        }

        // Request other permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), STORAGE_PERMISSION_REQUEST_CODE);
        }
    }

    private void requestManageExternalStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivityForResult(intent, MANAGE_STORAGE_REQUEST_CODE);
            } catch (Exception e) {
                // Fallback for devices that don't support the specific intent
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                startActivityForResult(intent, MANAGE_STORAGE_REQUEST_CODE);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == MANAGE_STORAGE_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (Environment.isExternalStorageManager()) {
                    Toast.makeText(this, "Storage access granted", Toast.LENGTH_SHORT).show();
                    // Now check for other permissions
                    checkOtherPermissions();
                } else {
                    Toast.makeText(this, "Storage access is required for backup and restore", Toast.LENGTH_LONG).show();
                    showStoragePermissionRationale();
                }
            }
        }
    }

    private void checkOtherPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        // Request other permissions (camera, location, etc.)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), STORAGE_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
            boolean allPermissionsGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allPermissionsGranted = false;
                    break;
                }
            }
            if (allPermissionsGranted) {
                Toast.makeText(this, "All permissions granted", Toast.LENGTH_SHORT).show();
                // You can automatically retry the backup/restore operation here if you want
            } else {
                Toast.makeText(this, "Storage permissions are required for backup and restore functionality", Toast.LENGTH_LONG).show();
                showStoragePermissionRationale();
            }
        }
    }

    private void showStoragePermissionRationale() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Full Storage Access Required")
                .setMessage("Backup and restore features require full storage access to read and write backup files in the Documents folder. Please grant 'All files access' permission.")
                .setPositiveButton("Grant Permission", (dialog, which) -> {
                    requestManageExternalStoragePermission();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showProgressBar(String message) {
        runOnUiThread(() -> {
            progressBarText.setText(message);
            progressBarCard.setVisibility(View.VISIBLE);
        });
    }

    private void hideProgressBar() {
        runOnUiThread(() -> {
            progressBarCard.setVisibility(View.GONE);
        });
    }

    public boolean hasNoStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ - need MANAGE_EXTERNAL_STORAGE
            return !Environment.isExternalStorageManager();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 - with requestLegacyExternalStorage, traditional permissions should work
            return !(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
        } else {
            // Android 9 and below - traditional permissions
            return !(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
        }
    }

    private Uri createBackupFile(String fileName, String json) throws IOException {
        // Always use the direct file system approach for reliability
        File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        File ibuyDir = new File(documentsDir, "ibuy");
        if (!ibuyDir.exists()) {
            ibuyDir.mkdirs();
        }
        File file = new File(ibuyDir, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(json.getBytes());
            Log.d("Backup", "Successfully created backup at: " + file.getAbsolutePath());

            // Try to notify media scanner (may or may not work, but file is already accessible)
            try {
                MediaScannerConnection.scanFile(context, new String[]{file.getAbsolutePath()}, null, null);
            } catch (Exception e) {
                Log.w("Backup", "Media scanner notification failed, but file was created: " + e.getMessage());
            }

            return Uri.fromFile(file);
        }
    }

    private String readJsonFromFile(String fileName) throws IOException {
        // Use direct file system access for reading
        File documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        File ibuyDir = new File(documentsDir, "ibuy");
        File file = new File(ibuyDir, fileName);

        Log.d("Restore", "Looking for file at: " + file.getAbsolutePath());

        if (file.exists()) {
            StringBuilder stringBuilder = new StringBuilder();
            try (FileInputStream fis = new FileInputStream(file);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
                String json = stringBuilder.toString();
                Log.d("Restore", "Successfully read file: " + fileName + ", size: " + json.length());
                return json;
            }
        } else {
            Log.e("Restore", "File does not exist: " + file.getAbsolutePath());

            // List what files actually exist for debugging
            if (ibuyDir.exists()) {
                File[] files = ibuyDir.listFiles();
                if (files != null) {
                    Log.d("Restore", "Files in ibuy directory:");
                    for (File f : files) {
                        Log.d("Restore", " - " + f.getName() + " (" + f.length() + " bytes)");
                    }
                } else {
                    Log.d("Restore", "ibuy directory exists but is empty or inaccessible");
                }
            } else {
                Log.d("Restore", "ibuy directory does not exist: " + ibuyDir.getAbsolutePath());
            }
        }
        return null;
    }

    public void growerDataBackup() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Backing up growers...");
        executorService.execute(() -> {
            List<User> items = dataSync.getGrowers(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "growers.json";

            try {
                Uri uri = createBackupFile(fileName, json);
                if (uri != null) {
                    Log.d("Backup", "Successfully backed up growers to: " + uri.getPath());
                    runOnUiThread(() -> Toast.makeText(context, "Growers backup completed", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Backup", "Failed to create backup file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create backup", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Backup", "Error backing up growers", e);
                runOnUiThread(() -> Toast.makeText(context, "Error backing up growers: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void bankDataBackup() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Backing up banks...");
        executorService.execute(() -> {
            List<Bank> items = dataSync.getBanks();
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "banks.json";

            try {
                Uri uri = createBackupFile(fileName, json);
                if (uri != null) {
                    Log.d("Backup", "Successfully backed up banks to: " + uri.getPath());
                    runOnUiThread(() -> Toast.makeText(context, "Banks backup completed", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Backup", "Failed to create backup file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create backup", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Backup", "Error backing up banks", e);
                runOnUiThread(() -> Toast.makeText(context, "Error backing up banks: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void inputDataBackup() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Backing up inputs...");
        executorService.execute(() -> {
            List<Input> items = dataSync.getInput(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "inputs.json";

            try {
                Uri uri = createBackupFile(fileName, json);
                if (uri != null) {
                    Log.d("Backup", "Successfully backed up inputs to: " + uri.getPath());
                    runOnUiThread(() -> Toast.makeText(context, "Inputs backup completed", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Backup", "Failed to create backup file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create backup", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Backup", "Error backing up inputs", e);
                runOnUiThread(() -> Toast.makeText(context, "Error backing up inputs: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void contractDataBackup() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Backing up contracts...");
        executorService.execute(() -> {
            List<Contract> items = dataSync.getContracts(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "contracts.json";

            try {
                Uri uri = createBackupFile(fileName, json);
                if (uri != null) {
                    Log.d("Backup", "Successfully backed up contracts to: " + uri.getPath());
                    runOnUiThread(() -> Toast.makeText(context, "Contracts backup completed", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Backup", "Failed to create backup file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create backup", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Backup", "Error backing up contracts", e);
                runOnUiThread(() -> Toast.makeText(context, "Error backing up contracts: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void cropDataBackup() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Backing up crops...");
        executorService.execute(() -> {
            List<Crop> items = dataSync.getAllCrops(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "crops.json";

            try {
                Uri uri = createBackupFile(fileName, json);
                if (uri != null) {
                    Log.d("Backup", "Successfully backed up crops to: " + uri.getPath());
                    runOnUiThread(() -> Toast.makeText(context, "Crops backup completed", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Backup", "Failed to create backup file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "Failed to create backup", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Backup", "Error backing up crops", e);
                runOnUiThread(() -> Toast.makeText(context, "Error backing up crops: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void growerDataRestore() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Restoring growers...");
        executorService.execute(() -> {
            String fileName = "growers.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null && !json.isEmpty()) {
                    Gson gson = new Gson();
                    Type userListType = new TypeToken<List<User>>() {}.getType();
                    List<User> items = gson.fromJson(json, userListType);
                    int count = 0;
                    for (User item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                        count++;
                    }
                    Log.d("Restore", "Restored " + count + " growers");
                    int finalCount = count;
                    runOnUiThread(() -> Toast.makeText(context, "Restored " + finalCount + " growers", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Restore", "No data found in file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "No backup file found for growers", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Restore", "Error restoring growers", e);
                runOnUiThread(() -> Toast.makeText(context, "Error restoring growers: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void bankDataRestore() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Restoring banks...");
        executorService.execute(() -> {
            String fileName = "banks.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null && !json.isEmpty()) {
                    Gson gson = new Gson();
                    Type bankListType = new TypeToken<List<Bank>>() {}.getType();
                    List<Bank> items = gson.fromJson(json, bankListType);
                    int count = 0;
                    for (Bank item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                        count++;
                    }
                    Log.d("Restore", "Restored " + count + " banks");
                    int finalCount = count;
                    runOnUiThread(() -> Toast.makeText(context, "Restored " + finalCount + " banks", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Restore", "No data found in file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "No backup file found for banks", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Restore", "Error restoring banks", e);
                runOnUiThread(() -> Toast.makeText(context, "Error restoring banks: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void inputDataRestore() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Restoring inputs...");
        executorService.execute(() -> {
            String fileName = "inputs.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null && !json.isEmpty()) {
                    Gson gson = new Gson();
                    Type inputListType = new TypeToken<List<Input>>() {}.getType();
                    List<Input> items = gson.fromJson(json, inputListType);
                    int count = 0;
                    for (Input item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                        count++;
                    }
                    Log.d("Restore", "Restored " + count + " inputs");
                    int finalCount = count;
                    runOnUiThread(() -> Toast.makeText(context, "Restored " + finalCount + " inputs", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Restore", "No data found in file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "No backup file found for inputs", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Restore", "Error restoring inputs", e);
                runOnUiThread(() -> Toast.makeText(context, "Error restoring inputs: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void contractDataRestore() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Restoring contracts...");
        executorService.execute(() -> {
            String fileName = "contracts.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null && !json.isEmpty()) {
                    Gson gson = new Gson();
                    Type contractListType = new TypeToken<List<Contract>>() {}.getType();
                    List<Contract> items = gson.fromJson(json, contractListType);
                    int count = 0;
                    for (Contract item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                        count++;
                    }
                    Log.d("Restore", "Restored " + count + " contracts");
                    int finalCount = count;
                    runOnUiThread(() -> Toast.makeText(context, "Restored " + finalCount + " contracts", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Restore", "No data found in file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "No backup file found for contracts", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Restore", "Error restoring contracts", e);
                runOnUiThread(() -> Toast.makeText(context, "Error restoring contracts: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

    public void cropDataRestore() {
        if (hasNoStoragePermission()) {
            Toast.makeText(this, "Storage permission required for backup", Toast.LENGTH_SHORT).show();
            checkAndRequestPermissions();
            return;
        }
        showProgressBar("Restoring crops...");
        executorService.execute(() -> {
            String fileName = "crops.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null && !json.isEmpty()) {
                    Gson gson = new Gson();
                    Type cropListType = new TypeToken<List<Crop>>() {}.getType();
                    List<Crop> items = gson.fromJson(json, cropListType);
                    int count = 0;
                    for (Crop item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                        count++;
                    }
                    Log.d("Restore", "Restored " + count + " crops");
                    int finalCount = count;
                    runOnUiThread(() -> Toast.makeText(context, "Restored " + finalCount + " crops", Toast.LENGTH_SHORT).show());
                } else {
                    Log.e("Restore", "No data found in file: " + fileName);
                    runOnUiThread(() -> Toast.makeText(context, "No backup file found for crops", Toast.LENGTH_LONG).show());
                }
            } catch (IOException e) {
                Log.e("Restore", "Error restoring crops", e);
                runOnUiThread(() -> Toast.makeText(context, "Error restoring crops: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
            hideProgressBar();
        });
    }

}
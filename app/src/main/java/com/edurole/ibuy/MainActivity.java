package com.edurole.ibuy;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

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
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;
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

    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        context = getApplicationContext();
        utility = new Utility(context);
        Utility.cardView = findViewById(R.id.cardView);
        dataSync = new DataSync(context);
//        dataSync.syncData();

        testEnv = findViewById(R.id.test_env);
        progressBarCard = findViewById(R.id.progress_bar_card);
        progressBarText = findViewById(R.id.progress_bar_text);

        if (utility.readFile("baseurl") != null && utility.readFile("baseurl").startsWith("https://ibuytest")) {
            testEnv.setVisibility(View.VISIBLE);
        } else {
            testEnv.setVisibility(View.GONE);
        }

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
    public void onButtonClicked(int id) {
        navController.navigate(id);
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

        if (item.getItemId() == R.id.action_sync) {
            dataSync.refresh();
            return true;
        }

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

//        if (item.getItemId() == R.id.action_test) {
//            utility.writeToFile("baseurl", Utility.TEST_URL);
//            testEnv.setVisibility(View.VISIBLE);
//            dataSync.refresh();
//            return true;
//        }

//        if (item.getItemId() == R.id.action_prod) {
//            utility.writeToFile("baseurl", Utility.PROD_URL);
//            testEnv.setVisibility(View.GONE);
//            dataSync.refresh();
//            return true;
//        }

        return super.onOptionsItemSelected(item);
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

    public void growerDataBackup() {
        showProgressBar("Backing up growers...");
        executorService.execute(() -> {
            List<User> items = dataSync.getGrowers(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "growers.json";

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentResolver resolver = context.getContentResolver();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ibuy");
                    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues);
                    if (uri != null) {
                        try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                            if (outputStream != null) {
                                outputStream.write(json.getBytes());
                            }
                        }
                    }
                } else {
                    // Requires WRITE_EXTERNAL_STORAGE permission for API <= 28
                    File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
                    if (!ibuyDir.exists()) {
                        ibuyDir.mkdirs();
                    }
                    File file = new File(ibuyDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(json.getBytes());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }


    public void bankDataBackup() {
        showProgressBar("Backing up banks...");
        executorService.execute(() -> {
            List<Bank> items = dataSync.getBanks();
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "banks.json";

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentResolver resolver = context.getContentResolver();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ibuy");
                    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues);
                    if (uri != null) {
                        try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                            if (outputStream != null) {
                                outputStream.write(json.getBytes());
                            }
                        }
                    }
                } else {
                    // Requires WRITE_EXTERNAL_STORAGE permission for API <= 28
                    File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
                    if (!ibuyDir.exists()) {
                        ibuyDir.mkdirs();
                    }
                    File file = new File(ibuyDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(json.getBytes());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void inputDataBackup() {
        showProgressBar("Backing up inputs...");
        executorService.execute(() -> {
            List<Input> items = dataSync.getInput(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "inputs.json";

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentResolver resolver = context.getContentResolver();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ibuy");
                    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues);
                    if (uri != null) {
                        try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                            if (outputStream != null) {
                                outputStream.write(json.getBytes());
                            }
                        }
                    }
                } else {
                    // Requires WRITE_EXTERNAL_STORAGE permission for API <= 28
                    File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
                    if (!ibuyDir.exists()) {
                        ibuyDir.mkdirs();
                    }
                    File file = new File(ibuyDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(json.getBytes());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void contractDataBackup() {
        showProgressBar("Backing up contracts...");
        executorService.execute(() -> {
            List<Contract> items = dataSync.getContracts(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "contracts.json";

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentResolver resolver = context.getContentResolver();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ibuy");
                    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues);
                    if (uri != null) {
                        try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                            if (outputStream != null) {
                                outputStream.write(json.getBytes());
                            }
                        }
                    }
                } else {
                    // Requires WRITE_EXTERNAL_STORAGE permission for API <= 28
                    File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
                    if (!ibuyDir.exists()) {
                        ibuyDir.mkdirs();
                    }
                    File file = new File(ibuyDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(json.getBytes());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void cropDataBackup() {
        showProgressBar("Backing up crops...");
        executorService.execute(() -> {
            List<Crop> items = dataSync.getAllCrops(null);
            Gson gson = new Gson();
            String json = gson.toJson(items);
            String fileName = "crops.json";

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentResolver resolver = context.getContentResolver();
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                    contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ibuy");
                    Uri uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues);
                    if (uri != null) {
                        try (OutputStream outputStream = resolver.openOutputStream(uri)) {
                            if (outputStream != null) {
                                outputStream.write(json.getBytes());
                            }
                        }
                    }
                } else {
                    // Requires WRITE_EXTERNAL_STORAGE permission for API <= 28
                    File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
                    if (!ibuyDir.exists()) {
                        ibuyDir.mkdirs();
                    }
                    File file = new File(ibuyDir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(json.getBytes());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    private String readJsonFromFile(String fileName) throws IOException {
        String json = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentResolver resolver = context.getContentResolver();
            Uri collection = MediaStore.Files.getContentUri("external");
            String[] projection = new String[]{MediaStore.Files.FileColumns._ID};
            String selection = MediaStore.Files.FileColumns.RELATIVE_PATH + "=? AND " + MediaStore.Files.FileColumns.DISPLAY_NAME + "=?";
            String[] selectionArgs = new String[]{Environment.DIRECTORY_DOCUMENTS + "/ibuy/", fileName};

            try (Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idColumn = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID);
                    if (idColumn != -1) {
                        long id = cursor.getLong(idColumn);
                        Uri uri = Uri.withAppendedPath(MediaStore.Files.getContentUri("external"), String.valueOf(id));
                        try (InputStream inputStream = resolver.openInputStream(uri);
                             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                            StringBuilder stringBuilder = new StringBuilder();
                            String line;
                            while ((line = reader.readLine()) != null) {
                                stringBuilder.append(line);
                            }
                            json = stringBuilder.toString();
                        }
                    }
                }
            }
        } else {
            File ibuyDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ibuy");
            File file = new File(ibuyDir, fileName);
            if (file.exists()) {
                StringBuilder stringBuilder = new StringBuilder();
                try (FileInputStream fis = new FileInputStream(file);
                     BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        stringBuilder.append(line);
                    }
                    json = stringBuilder.toString();
                }
            }
        }
        return json;
    }

    public void growerDataRestore() {
        showProgressBar("Restoring growers...");
        executorService.execute(() -> {
            String fileName = "growers.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null) {
                    Gson gson = new Gson();
                    Type userListType = new TypeToken<List<User>>() {
                    }.getType();
                    List<User> items = gson.fromJson(json, userListType);
                    for (User item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void bankDataRestore() {
        showProgressBar("Restoring banks...");
        executorService.execute(() -> {
            String fileName = "banks.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null) {
                    Gson gson = new Gson();
                    Type bankListType = new TypeToken<List<Bank>>() {
                    }.getType();
                    List<Bank> items = gson.fromJson(json, bankListType);
                    for (Bank item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void inputDataRestore() {
        showProgressBar("Restoring inputs...");
        executorService.execute(() -> {
            String fileName = "inputs.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null) {
                    Gson gson = new Gson();
                    Type inputListType = new TypeToken<List<Input>>() {
                    }.getType();
                    List<Input> items = gson.fromJson(json, inputListType);
                    for (Input item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void contractDataRestore() {
        showProgressBar("Restoring contracts...");
        executorService.execute(() -> {
            String fileName = "contracts.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null) {
                    Gson gson = new Gson();
                    Type contractListType = new TypeToken<List<Contract>>() {
                    }.getType();
                    List<Contract> items = gson.fromJson(json, contractListType);
                    for (Contract item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }

    public void cropDataRestore() {
        showProgressBar("Restoring crops...");
        executorService.execute(() -> {
            String fileName = "crops.json";
            try {
                String json = readJsonFromFile(fileName);
                if (json != null) {
                    Gson gson = new Gson();
                    Type cropListType = new TypeToken<List<Crop>>() {
                    }.getType();
                    List<Crop> items = gson.fromJson(json, cropListType);
                    for (Crop item : items) {
                        item.id = 0;
                        dataSync.putData(item);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            hideProgressBar();
        });
    }
}

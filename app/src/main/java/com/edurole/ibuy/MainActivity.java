package com.edurole.ibuy;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import com.edurole.ibuy.Models.User;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.edurole.ibuy.databinding.ActivityMainBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
        dataSync.syncData();

        testEnv = findViewById(R.id.test_env);

        if (utility.readFile("baseurl") != null && utility.readFile("baseurl").startsWith("https://ibuytest")){
            testEnv.setVisibility(View.VISIBLE);
        }else {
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


}
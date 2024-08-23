package com.edurole.tbz;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import com.edurole.tbz.databinding.ActivityLauncherBinding;


public class LauncherActivity extends AppCompatActivity {
    private ActivityLauncherBinding binding;
    Utility utility = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLauncherBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        utility  = new Utility(this);
        utility.authCheck();
    }

    @Override
    protected void onResume() {
        super.onResume();
        finish();
    }
}
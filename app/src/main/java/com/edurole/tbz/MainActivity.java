package com.edurole.tbz;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Utility utility;
    Context context;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ImageView scan_barcode_button = findViewById(R.id.scan_barcode_button);
        ImageView register_farmer_bottom = findViewById(R.id.register_farmer_bottom);
        ImageView update_button = findViewById(R.id.update_button);
        ImageView inspection_button = findViewById(R.id.inspection_button);
        ImageView search_button = findViewById(R.id.search_button);
        ImageView permit_button = findViewById(R.id.permit_button);
        TextView username = findViewById(R.id.username);
        View sv  = findViewById(R.id.scrollView);
        sv.setPadding(0, getStatusBarHeight(), 0, 0);

        context = MainActivity.this;
        utility = new Utility(context);

        if (!utility.getValueFromJsom("user", "Name").isEmpty()){
            username.setText(utility.getValueFromJsom("user", "Name"));
        }

        scan_barcode_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        register_farmer_bottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });

        update_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CropActivity.class));
            }
        });

        inspection_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        search_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });

        permit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });
    }

    public int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }
}
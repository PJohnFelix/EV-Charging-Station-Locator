package com.example.evcsv2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private Button buttonSearchEV, buttonProfile, buttonAbout, buttonLogout;
    private TextView textWelcome;
    private String loggedUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize views
        buttonSearchEV = findViewById(R.id.buttonSearchEV);
        buttonProfile = findViewById(R.id.buttonProfile);
        buttonAbout = findViewById(R.id.buttonAbout);
        buttonLogout = findViewById(R.id.buttonLogout);
        textWelcome = findViewById(R.id.textWelcome);

        // ✅ Get username from LoginActivity
        loggedUsername = getIntent().getStringExtra("username");

        if (loggedUsername == null || loggedUsername.trim().isEmpty()) {
            Toast.makeText(this, "⚠ No username received! Redirecting to login...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        loggedUsername = loggedUsername.trim().toLowerCase();

        // ✅ Show welcome message
        textWelcome.setText("Welcome, " + loggedUsername + "!");

        // ✅ Search EV button
        buttonSearchEV.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MapActivity.class);
            startActivity(intent);
        });

        // ✅ Profile button
        buttonProfile.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            intent.putExtra("username", loggedUsername);
            startActivity(intent);
        });

        // ✅ About button
        // About button
        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AboutActivity.class);
            startActivity(intent);
        });

//        buttonAbout.setOnClickListener(v -> {
//            Intent intent = new Intent(HomeActivity.this, AboutActivity.class);
//            startActivity(intent);
//        });

        // ✅ Logout button
        buttonLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}

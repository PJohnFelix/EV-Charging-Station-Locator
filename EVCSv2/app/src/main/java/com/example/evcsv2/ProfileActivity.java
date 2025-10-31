package com.example.evcsv2;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    TextView textName, textEmail, textPhone, textAddress, textUsername, textPassword;
    Button buttonLogout;
    DatabaseHelper databaseHelper;
    String loggedUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        textName = findViewById(R.id.textName);
        textEmail = findViewById(R.id.textEmail);
        textPhone = findViewById(R.id.textPhone);
        textAddress = findViewById(R.id.textAddress);
        textUsername = findViewById(R.id.textUsername);
        textPassword = findViewById(R.id.textPassword);

        buttonLogout = findViewById(R.id.buttonLogout);

        databaseHelper = new DatabaseHelper(this);

        loggedUsername = getIntent().getStringExtra("username");

        if (loggedUsername != null && !loggedUsername.isEmpty()) {
            loggedUsername = loggedUsername.trim().toLowerCase();
            loadUserData(loggedUsername);
        } else {
            Toast.makeText(this, "Error: Username not received!", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Username was null or empty in Intent extras.");
        }

        buttonLogout.setOnClickListener(v -> {
            Toast.makeText(this, "back!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUserData(String username) {
        Cursor cursor = databaseHelper.getUserData(username);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                textName.setText(cursor.getString(cursor.getColumnIndexOrThrow("name")));
                textEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                textPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow("phone")));
                textAddress.setText(cursor.getString(cursor.getColumnIndexOrThrow("address")));
                textUsername.setText(cursor.getString(cursor.getColumnIndexOrThrow("username")));
                textPassword.setText(cursor.getString(cursor.getColumnIndexOrThrow("password")));

                Log.d(TAG, "User data loaded successfully for: " + username);
            } else {
                Toast.makeText(this, "No user data found for: " + username, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "No data found for username: " + username);
            }
            cursor.close();
        } else {
            Toast.makeText(this, "Database error: Cursor is null", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Cursor returned null for username: " + username);
        }
    }
}

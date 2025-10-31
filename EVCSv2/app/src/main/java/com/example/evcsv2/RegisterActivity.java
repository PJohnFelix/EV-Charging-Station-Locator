package com.example.evcsv2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText editTextName, editTextEmail, editTextPhone, editTextAddress, editTextUsername, editTextPassword;
    Button buttonSubmitRegistration;
    TextView textViewBackToLogin;
    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        databaseHelper = new DatabaseHelper(this);

        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextAddress = findViewById(R.id.editTextAddress);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonSubmitRegistration = findViewById(R.id.buttonSubmitRegistration);
        textViewBackToLogin = findViewById(R.id.textViewBackToLogin);

        buttonSubmitRegistration.setOnClickListener(v -> {
            String name = editTextName.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String phone = editTextPhone.getText().toString().trim();
            String address = editTextAddress.getText().toString().trim();
            String username = editTextUsername.getText().toString().trim().toLowerCase(); // convert to lowercase
            String password = editTextPassword.getText().toString().trim();

            // Check all fields are filled
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if username already exists
            if (databaseHelper.getUserData(username).getCount() > 0) {
                Toast.makeText(this, "Username already exists. Choose another.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Add user to database
            boolean inserted = databaseHelper.addUser(name, email, phone, address, username, password);
            if (inserted) {
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Registration Failed. Try again!", Toast.LENGTH_SHORT).show();
            }
        });

        textViewBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }
}

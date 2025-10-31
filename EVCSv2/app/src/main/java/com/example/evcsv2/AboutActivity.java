package com.example.evcsv2;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView textViewAbout = findViewById(R.id.textViewAbout);
        textViewAbout.setText(
                "⚡ EV Charging App ⚡\n\n" +
                        "Version: 1.0\n\n" +
                        "Welcome to the EV Charging App! This application is designed to help electric vehicle " +
                        "owners easily locate nearby charging stations and manage their charging schedules efficiently.\n\n" +
                        "Features include:\n" +
                        "1. Search for the nearest EV charging stations using an interactive map.\n" +
                        "2. View your user profile and account information securely.\n" +
                        "3. Track your charging history and station usage.\n" +
                        "4. Access detailed information about each charging station, including availability, type, and pricing.\n\n" +
                        "Our mission is to provide a seamless and convenient experience for EV owners, " +
                        "encouraging the use of clean energy and promoting a greener future.\n\n" +
                        "For support or feedback, please contact us at support@example.com. " +
                        "We appreciate your suggestions and will continue improving the app based on user feedback.\n\n" +
                        "Thank you for choosing EV Charging App! Drive electric, drive clean."
        );
    }
}

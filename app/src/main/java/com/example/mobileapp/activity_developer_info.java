package com.example.mobileapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class activity_developer_info extends AppCompatActivity {

    private ImageView ivProfileDev, icNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_info);

        // UI Components සම්බන්ධ කිරීම
        ivProfileDev = findViewById(R.id.ivProfileDev);
        icNotifications = findViewById(R.id.ic_notifications_dev);
        Button btnExit = findViewById(R.id.btnExit);

        // 1. Profile Icon - User Info
        if (ivProfileDev != null) {
            ivProfileDev.setOnClickListener(v -> {
                Intent intent = new Intent(activity_developer_info.this, UserInfoActivity.class);
                startActivity(intent);
            });
        }

        // 2. Notification Bell - Support Popup
        if (icNotifications != null) {
            icNotifications.setOnClickListener(v -> showSupportPopup());
        }

        // Exit Button
        btnExit.setOnClickListener(v -> finish());
    }

    // English Support Popup Method
    private void showSupportPopup() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Support")
                .setMessage("Do you need any assistance? Please contact us via support@planit.com.")
                .setPositiveButton("Send Email", (dialog, which) -> sendSupportEmail())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Email Intent Method
    private void sendSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@planit.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request (Developer-Info Page)");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }
}
package com.example.mobileapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class UserInfoActivity extends AppCompatActivity {

    private EditText etName, etEmail;
    private Button btnSignOut, btnEdit, btnSave, btnHelp;
    private ImageView icNotifications, icSettings, btnBack;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        mAuth = FirebaseAuth.getInstance();

        // UI Components සම්බන්ධ කිරීම
        etName = findViewById(R.id.etUserNameInfo);
        etEmail = findViewById(R.id.etUserEmailInfo);
        btnSignOut = findViewById(R.id.btnSignOut);
        btnEdit = findViewById(R.id.btnEditInfo);
        btnSave = findViewById(R.id.btnSaveInfo);
        btnHelp = findViewById(R.id.btnHelp);
        btnBack = findViewById(R.id.btnBack);


        icNotifications = findViewById(R.id.rounded_circle_notifications_24);
        icSettings = findViewById(R.id.ic_settings_user);


        if (mAuth.getCurrentUser() != null) {
            etEmail.setText(mAuth.getCurrentUser().getEmail());

            etName.setText("Randilu Prathibha");
        }

        // --- 1. Navigation (Back Button) ---
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // --- 2. Notification Bell & Help Button ---
        View.OnClickListener emailListener = v -> showSupportPopup();
        if (icNotifications != null) icNotifications.setOnClickListener(emailListener);
        btnHelp.setOnClickListener(emailListener);

        // --- 3. Sign Out Button ---
        btnSignOut.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Sign Out")
                    .setMessage("Really want to sign-out?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        mAuth.signOut();
                        Intent intent = new Intent(this, Loginactivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });


        btnEdit.setOnClickListener(v -> {
            etName.setEnabled(true);
            etEmail.setEnabled(true); // Email එකත් edit කරන්න පුළුවන් කළා
            btnEdit.setVisibility(View.GONE);
            btnSave.setVisibility(View.VISIBLE);
            etName.requestFocus();
        });


        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString();
            String newEmail = etEmail.getText().toString();

            if (newName.isEmpty() || newEmail.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty!", Toast.LENGTH_SHORT).show();
            } else {
                etName.setEnabled(false);
                etEmail.setEnabled(false); // Save කළාම ආපහු lock වෙනවා
                btnSave.setVisibility(View.GONE);
                btnEdit.setVisibility(View.VISIBLE);
                Toast.makeText(this, "User Info Updated!", Toast.LENGTH_SHORT).show();
            }
        });

        // --- 6. Settings Icon (Developer Info) ---
        if (icSettings != null) {
            icSettings.setOnClickListener(v -> {
                startActivity(new Intent(this, activity_developer_info.class));
            });
        }
    }

    // Support Popup Method
    private void showSupportPopup() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Support")
                .setMessage("Do you need any assistance? Please contact us via support@planit.com.")
                .setPositiveButton("Send Email", (dialog, which) -> sendSupportEmail())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@planit.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }
}
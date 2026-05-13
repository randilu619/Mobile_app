package com.example.mobileapp;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SignupActivity extends AppCompatActivity {

    private TextView tvLoginLink;
    private Button btnSignUpSubmit;
    private EditText etUsernameSignup, etPasswordSignup, etConfirmPassword, etEmail;
    private ImageView icSettings, ivProfileSignup, icNotifications;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI Components based on XML IDs
        tvLoginLink = findViewById(R.id.tvLoginLink);
        btnSignUpSubmit = findViewById(R.id.btnSignUpSubmit);
        etUsernameSignup = findViewById(R.id.etUsernameSignup);
        etPasswordSignup = findViewById(R.id.etPasswordSignup);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etEmail = findViewById(R.id.etEmail);

        // Initialize Header Components
        icSettings = findViewById(R.id.ic_settings_signup);
        ivProfileSignup = findViewById(R.id.ivProfileSignup);
        icNotifications = findViewById(R.id.ic_notifications_signup);

        // Add underline effect to the Login link
        tvLoginLink.setPaintFlags(tvLoginLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // Profile Icon click listener
        if (ivProfileSignup != null) {
            ivProfileSignup.setOnClickListener(v -> {
                Toast.makeText(SignupActivity.this, "Please login first to view profile!", Toast.LENGTH_SHORT).show();
            });
        }

        // Notification Bell click listener (Shows Support Dialog)
        if (icNotifications != null) {
            icNotifications.setOnClickListener(v -> showSupportPopup());
        }

        // Settings Icon click listener (Navigates to Developer Info)
        if (icSettings != null) {
            icSettings.setOnClickListener(v -> {
                Intent intent = new Intent(SignupActivity.this, activity_developer_info.class);
                startActivity(intent);
            });
        }

        // Submit Button click listener
        btnSignUpSubmit.setOnClickListener(v -> registerNewUser());

        // Navigate back to Login Activity
        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, Loginactivity.class);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Displays a support dialog to the user
     */
    private void showSupportPopup() {
        new AlertDialog.Builder(this)
                .setTitle("Contact Support")
                .setMessage("Do you need any assistance? Please contact us via support@planit.com.")
                .setPositiveButton("Send Email", (dialog, which) -> sendSupportEmail())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Handles the user registration process with Firebase
     */
    private void registerNewUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPasswordSignup.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Input Validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPasswordSignup.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            etPasswordSignup.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Create user in Firebase
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(SignupActivity.this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignupActivity.this, Loginactivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(SignupActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Triggers an intent to send a support email
     */
    private void sendSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@planit.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request (Signup Page)");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }
}
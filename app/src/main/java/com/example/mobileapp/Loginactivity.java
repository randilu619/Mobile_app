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

public class Loginactivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvSignUp;
    private ImageView icSettings, ivProfileLogin, icNotifications;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginactivity);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize UI Components
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);

        // Initialize Header Components
        icSettings = findViewById(R.id.ic_menu_manage);
        ivProfileLogin = findViewById(R.id.ivProfile);
        icNotifications = findViewById(R.id.ic_notifications);

        // Add underline to Sign-Up link
        tvSignUp.setPaintFlags(tvSignUp.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // Profile Icon click listener
        if (ivProfileLogin != null) {
            ivProfileLogin.setOnClickListener(v -> {
                Toast.makeText(Loginactivity.this, "Please login first to view profile!", Toast.LENGTH_SHORT).show();
            });
        }

        // Notification Bell click listener
        if (icNotifications != null) {
            icNotifications.setOnClickListener(v -> showSupportPopup());
        }

        // Settings Icon click listener (Navigates to Developer Info)
        if (icSettings != null) {
            icSettings.setOnClickListener(v -> {
                Intent intent = new Intent(Loginactivity.this, activity_developer_info.class);
                startActivity(intent);
            });
        }

        // Login Button click listener
        btnLogin.setOnClickListener(v -> loginUser());

        // Navigate to Sign-Up Activity
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(Loginactivity.this, SignupActivity.class);
            startActivity(intent);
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
     * Handles Firebase authentication logic
     */
    private void loginUser() {
        String email = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etUsername.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(Loginactivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(Loginactivity.this, activity_todo.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(Loginactivity.this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Triggers an intent to send a support email
     */
    private void sendSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@planit.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request (Login Page)");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }
}
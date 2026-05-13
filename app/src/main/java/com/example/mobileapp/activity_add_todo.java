package com.example.mobileapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.Calendar;

public class activity_add_todo extends AppCompatActivity {

    private EditText etTitle, etDesc, etDate;
    private Button btnSave, btnEdit, btnDelete;
    private DatabaseReference dbRef;
    private String todoId = null;
    private ImageView icSettings, ivProfileAdd, icNotifications; // Top Bar අයිතම

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_todo);

        // Firebase
        dbRef = FirebaseDatabase.getInstance("https://mobile-app-d1a19-default-rtdb.firebaseio.com/").getReference("Tasks");

        // UI Components
        etTitle = findViewById(R.id.etTodoTitle);
        etDesc = findViewById(R.id.etTodoDesc);
        etDate = findViewById(R.id.etTodoDate);
        btnSave = findViewById(R.id.btnSaveTodo);
        btnEdit = findViewById(R.id.btnEditTodo);
        btnDelete = findViewById(R.id.btnDeleteTodo);

        // --- Top Bar Navigation  ---
        icSettings = findViewById(R.id.ic_settings_add);
        ivProfileAdd = findViewById(R.id.ivProfileAdd);
        icNotifications = findViewById(R.id.ic_notifications_add);

        // 1. Profile Icon - User Info
        if (ivProfileAdd != null) {
            ivProfileAdd.setOnClickListener(v -> {
                Intent intent = new Intent(activity_add_todo.this, UserInfoActivity.class);
                startActivity(intent);
            });
        }

        // 2. Notification Bell - Support Popup
        if (icNotifications != null) {
            icNotifications.setOnClickListener(v -> showSupportPopup());
        }

        // 3. Settings Icon - Developer Info
        if (icSettings != null) {
            icSettings.setOnClickListener(v -> {
                Intent intent = new Intent(activity_add_todo.this, activity_developer_info.class);
                startActivity(intent);
            });
        }


        getIncomingIntent();

        // Listeners
        etDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveData());
        btnEdit.setOnClickListener(v -> updateData());
        btnDelete.setOnClickListener(v -> showDeleteDialog());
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
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request (Add-Todo Page)");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void getIncomingIntent() {
        if (getIntent().hasExtra("id") && getIntent().getStringExtra("id") != null) {
            todoId = getIntent().getStringExtra("id");
            etTitle.setText(getIntent().getStringExtra("title"));
            etDesc.setText(getIntent().getStringExtra("desc"));
            etDate.setText(getIntent().getStringExtra("date"));

            btnSave.setVisibility(View.GONE);
            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnSave.setVisibility(View.VISIBLE);
            btnEdit.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) ->
                        etDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void saveData() {
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            return;
        }

        String id = dbRef.push().getKey();
        TodoModel todo = new TodoModel(id, title, desc, date);

        if (id != null) {
            dbRef.child(id).setValue(todo).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Task Added!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }).addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }

    private void updateData() {
        if (todoId == null) return;

        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            return;
        }

        TodoModel updatedTodo = new TodoModel(todoId, title, desc, date);
        dbRef.child(todoId).setValue(updatedTodo).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Updated Successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }
        }).addOnFailureListener(e -> Toast.makeText(this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showDeleteDialog() {
        if (todoId == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Do you want to delete this permanently?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbRef.child(todoId).removeValue().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
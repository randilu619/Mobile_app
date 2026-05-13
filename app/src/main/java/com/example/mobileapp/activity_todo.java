package com.example.mobileapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class activity_todo extends AppCompatActivity {

    private Button btnAddTodo;
    private RecyclerView rvTodoList;
    private TodoAdapter adapter;
    private List<TodoModel> todoList;
    private DatabaseReference dbRef;
    private ImageView icSettings, ivProfileTodo, icNotifications; // අලුතින් එක් කරන ලදී

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        btnAddTodo = findViewById(R.id.btnAddTodo);
        rvTodoList = findViewById(R.id.rvTodoList);

        // --- Top Bar Components  ---
        icSettings = findViewById(R.id.ic_settings_todo);
        ivProfileTodo = findViewById(R.id.ivProfileTodo);
        icNotifications = findViewById(R.id.ic_notifications_todo);

        // 1. Profile Icon - User Info
        if (ivProfileTodo != null) {
            ivProfileTodo.setOnClickListener(v -> {
                Intent intent = new Intent(activity_todo.this, UserInfoActivity.class);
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
                Intent intent = new Intent(activity_todo.this, activity_developer_info.class);
                startActivity(intent);
            });
        }

        // --- RecyclerView & Firebase Logic ---
        rvTodoList.setLayoutManager(new LinearLayoutManager(this));
        todoList = new ArrayList<>();
        adapter = new TodoAdapter(this, todoList);
        rvTodoList.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance().getReference("Tasks");
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                todoList.clear();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    TodoModel todo = itemSnapshot.getValue(TodoModel.class);
                    if (todo != null) {
                        todoList.add(todo);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(activity_todo.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnAddTodo.setOnClickListener(v -> {
            Intent intent = new Intent(activity_todo.this, activity_add_todo.class);
            startActivity(intent);
        });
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
        intent.putExtra(Intent.EXTRA_SUBJECT, "PLANIT App Support Request (Todo Page)");
        try {
            startActivity(Intent.createChooser(intent, "Send mail..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email apps installed.", Toast.LENGTH_SHORT).show();
        }
    }
}
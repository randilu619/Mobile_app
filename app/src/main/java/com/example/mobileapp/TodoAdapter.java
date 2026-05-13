package com.example.mobileapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

/**
 * Adapter for managing and displaying To-Do items in a RecyclerView.
 */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    private Context context;
    private List<TodoModel> todoList;

    public TodoAdapter(Context context, List<TodoModel> todoList) {
        this.context = context;
        this.todoList = todoList;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflating the layout for individual items (activity_todo_item.xml)
        View view = LayoutInflater.from(context).inflate(R.layout.activity_todo_item, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        TodoModel todo = todoList.get(position);

        if (todo != null) {
            // Binding data to TextViews with null safety checks
            holder.title.setText(todo.getItem() != null ? todo.getItem() : "No Title");
            holder.desc.setText(todo.getDescription() != null ? todo.getDescription() : "No Description");
            holder.date.setText(todo.getDate() != null ? todo.getDate() : "No Date");
        }

        // Navigate to Edit screen when the entire card/item is clicked
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, activity_add_todo.class);
            intent.putExtra("id", todo.getId());
            intent.putExtra("title", todo.getItem());
            intent.putExtra("desc", todo.getDescription());
            intent.putExtra("date", todo.getDate());
            context.startActivity(intent);
        });

        // Edit Icon click listener (triggers the same logic as itemView click)
        if (holder.ivEdit != null) {
            holder.ivEdit.setOnClickListener(v -> holder.itemView.performClick());
        }

        // Delete Icon click listener (Place for delete logic)
        if (holder.ivDelete != null) {
            holder.ivDelete.setOnClickListener(v -> {
                // TODO: Add deletion logic here or via an interface to activity_todo
            });
        }
    }

    @Override
    public int getItemCount() {
        return todoList == null ? 0 : todoList.size();
    }

    /**
     * ViewHolder class to hold and cache view references.
     */
    public static class TodoViewHolder extends RecyclerView.ViewHolder {
        TextView title, desc, date;
        ImageView ivEdit, ivDelete;

        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);
            // Binding IDs from activity_todo_item.xml
            title = itemView.findViewById(R.id.tvTodoTitle);
            desc = itemView.findViewById(R.id.tvTodoDesc);
            date = itemView.findViewById(R.id.tvTodoDate);
            ivEdit = itemView.findViewById(R.id.ivEdit);
            ivDelete = itemView.findViewById(R.id.ivDelete);
        }
    }
}
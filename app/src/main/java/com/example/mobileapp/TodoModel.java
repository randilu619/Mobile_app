package com.example.mobileapp; // ඔයාගේ package name එක මෙතනට දාන්න

public class TodoModel {
    private String id;
    private String item;
    private String description;
    private String date;


    public TodoModel() {
    }


    public TodoModel(String id, String item, String description, String date) {
        this.id = id;
        this.item = item;
        this.description = description;
        this.date = date;
    }


    public String getId() { return id; }
    public String getItem() { return item; }
    public String getDescription() { return description; }
    public String getDate() { return date; }


    public void setItem(String item) { this.item = item; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
}
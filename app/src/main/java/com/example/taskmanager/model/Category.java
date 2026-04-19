package com.example.taskmanager.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "categories")
public class Category implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String colorHex; // e.g., "#FF5722"
    private String icon;     // icon name/emoji
    private long createdAt;

    public Category() {
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public Category(String name, String colorHex, String icon) {
        this();
        this.name = name;
        this.colorHex = colorHex;
        this.icon = icon;
    }

    // --- Getters & Setters ---

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return name;
    }
}

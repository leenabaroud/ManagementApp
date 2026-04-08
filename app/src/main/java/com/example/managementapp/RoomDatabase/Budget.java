package com.example.managementapp.RoomDatabase;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;



@Entity (foreignKeys = {@ForeignKey(
        entity = Category.class,
        parentColumns = {"id"},
        childColumns = {"categoryId"},
        onDelete = ForeignKey.CASCADE)}
        )
public class Budget {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int categoryId;
    private int month;
    private int year;
    private double limitAmount;

    public Budget(int categoryId, int month, int year, double limitAmount) {
        this.categoryId = categoryId;
        this.month = month;
        this.year = year;
        this.limitAmount = limitAmount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getLimitAmount() { return limitAmount; }
    public void setLimitAmount(double limitAmount) { this.limitAmount = limitAmount; }
}


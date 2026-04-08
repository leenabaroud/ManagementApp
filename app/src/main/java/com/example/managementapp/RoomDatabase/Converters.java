package com.example.managementapp.RoomDatabase;

import androidx.room.TypeConverter;

import java.util.Date;

public class Converters {

    // لتحويل من Long إلى Date
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    // لتحويل من Date إلى Long
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}


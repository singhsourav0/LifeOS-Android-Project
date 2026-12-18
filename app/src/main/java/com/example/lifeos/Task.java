package com.example.lifeos;

public class Task {
    public String id, title, time, category;
    public boolean reminder;
    public Task(String id, String title, String time, String category, boolean reminder) {
        this.id=id; this.title=title; this.time=time; this.category=category; this.reminder=reminder;
    }
}

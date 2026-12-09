package com.example.morzeovspijun;

public class Mission {
    private int id;
    private String title;
    private String brief;
    private String message;

    public Mission(int id, String title, String brief, String message) {
        this.id = id;
        this.title = title;
        this.brief = brief;
        this.message = message;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getBrief() { return brief; }
    public String getMessage() { return message; }
}

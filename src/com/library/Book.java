package com.library;

public class Book {
    private int id;
    private String title;
    private String author;
    private int quantity;
    private int available;

    public Book(int id, String title, String author, int quantity, int available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.quantity = quantity;
        this.available = available;
    }

    public Book(String title, String author, int quantity) {
        this(0, title, author, quantity, quantity);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getQuantity() { return quantity; }
    public int getAvailable() { return available; }

    @Override
    public String toString() {
        return String.format("%-4d %-35s %-25s Total: %-3d Available: %d",
                id, title, author, quantity, available);
    }
}

package com.library.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 100)
    private String author;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer available;

    public Book() {}

    public Book(String title, String author, Integer quantity) {
        this.title     = title;
        this.author    = author;
        this.quantity  = quantity;
        this.available = quantity;
    }

    public Integer getId()                    { return id; }
    public void    setId(Integer id)          { this.id = id; }
    public String  getTitle()                 { return title; }
    public void    setTitle(String title)     { this.title = title; }
    public String  getAuthor()                { return author; }
    public void    setAuthor(String author)   { this.author = author; }
    public Integer getQuantity()              { return quantity; }
    public void    setQuantity(Integer q)     { this.quantity = q; }
    public Integer getAvailable()             { return available; }
    public void    setAvailable(Integer a)    { this.available = a; }
}

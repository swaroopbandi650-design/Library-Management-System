package com.library.api.dto;

import com.library.api.entity.Book;

public class BookResponse {

    private Integer id;
    private String  title;
    private String  author;
    private Integer quantity;
    private Integer available;

    public BookResponse() {}

    public BookResponse(Book book) {
        this.id        = book.getId();
        this.title     = book.getTitle();
        this.author    = book.getAuthor();
        this.quantity  = book.getQuantity();
        this.available = book.getAvailable();
    }

    public Integer getId()        { return id; }
    public String  getTitle()     { return title; }
    public String  getAuthor()    { return author; }
    public Integer getQuantity()  { return quantity; }
    public Integer getAvailable() { return available; }
}

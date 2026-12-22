package com.library.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BookRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Author is required")
    private String author;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public String  getTitle()                { return title; }
    public void    setTitle(String title)    { this.title = title; }
    public String  getAuthor()               { return author; }
    public void    setAuthor(String author)  { this.author = author; }
    public Integer getQuantity()             { return quantity; }
    public void    setQuantity(Integer q)    { this.quantity = q; }
}

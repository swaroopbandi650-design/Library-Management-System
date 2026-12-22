package com.library.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class IssueRequest {

    @NotNull(message = "Book ID is required")
    @Min(value = 1, message = "Book ID must be positive")
    private Integer bookId;

    @NotNull(message = "Member ID is required")
    @Min(value = 1, message = "Member ID must be positive")
    private Integer memberId;

    public Integer getBookId()               { return bookId; }
    public void    setBookId(Integer bookId) { this.bookId = bookId; }
    public Integer getMemberId()             { return memberId; }
    public void    setMemberId(Integer id)   { this.memberId = id; }
}

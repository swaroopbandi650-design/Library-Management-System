package com.library.api.dto;

import com.library.api.entity.Issue;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IssueResponse {

    private Integer    id;
    private Integer    bookId;
    private String     bookTitle;
    private Integer    memberId;
    private String     memberName;
    private LocalDate  issueDate;
    private LocalDate  dueDate;
    private LocalDate  returnDate;
    private BigDecimal fine;
    private boolean    returned;
    private boolean    overdue;

    public IssueResponse() {}

    public IssueResponse(Issue issue) {
        this.id         = issue.getId();
        this.bookId     = issue.getBook().getId();
        this.bookTitle  = issue.getBook().getTitle();
        this.memberId   = issue.getMember().getId();
        this.memberName = issue.getMember().getName();
        this.issueDate  = issue.getIssueDate();
        this.dueDate    = issue.getDueDate();
        this.returnDate = issue.getReturnDate();
        this.fine       = issue.getFine();
        this.returned   = issue.isReturned();
        this.overdue    = !issue.isReturned() && LocalDate.now().isAfter(issue.getDueDate());
    }

    public Integer    getId()         { return id; }
    public Integer    getBookId()     { return bookId; }
    public String     getBookTitle()  { return bookTitle; }
    public Integer    getMemberId()   { return memberId; }
    public String     getMemberName() { return memberName; }
    public LocalDate  getIssueDate()  { return issueDate; }
    public LocalDate  getDueDate()    { return dueDate; }
    public LocalDate  getReturnDate() { return returnDate; }
    public BigDecimal getFine()       { return fine; }
    public boolean    isReturned()    { return returned; }
    public boolean    isOverdue()     { return overdue; }
}

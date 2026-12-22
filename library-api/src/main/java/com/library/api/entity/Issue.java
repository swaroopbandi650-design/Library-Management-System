package com.library.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "issues")
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal fine = BigDecimal.ZERO;

    public Issue() {}

    public boolean isReturned() { return returnDate != null; }

    public Integer    getId()                        { return id; }
    public void       setId(Integer id)              { this.id = id; }
    public Book       getBook()                      { return book; }
    public void       setBook(Book book)             { this.book = book; }
    public Member     getMember()                    { return member; }
    public void       setMember(Member member)       { this.member = member; }
    public LocalDate  getIssueDate()                 { return issueDate; }
    public void       setIssueDate(LocalDate d)      { this.issueDate = d; }
    public LocalDate  getDueDate()                   { return dueDate; }
    public void       setDueDate(LocalDate d)        { this.dueDate = d; }
    public LocalDate  getReturnDate()                { return returnDate; }
    public void       setReturnDate(LocalDate d)     { this.returnDate = d; }
    public BigDecimal getFine()                      { return fine; }
    public void       setFine(BigDecimal fine)       { this.fine = fine; }
}

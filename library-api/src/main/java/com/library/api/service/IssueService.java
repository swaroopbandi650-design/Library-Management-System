package com.library.api.service;

import com.library.api.dto.IssueRequest;
import com.library.api.dto.IssueResponse;
import com.library.api.dto.ReturnResponse;
import com.library.api.entity.Book;
import com.library.api.entity.Issue;
import com.library.api.entity.Member;
import com.library.api.exception.LibraryException;
import com.library.api.repository.BookRepository;
import com.library.api.repository.IssueRepository;
import com.library.api.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class IssueService {

    public static final int        LOAN_DAYS    = 14;
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("2.00");

    private final IssueRepository  issueRepository;
    private final BookRepository   bookRepository;
    private final MemberRepository memberRepository;

    public IssueService(IssueRepository issueRepository,
                        BookRepository bookRepository,
                        MemberRepository memberRepository) {
        this.issueRepository  = issueRepository;
        this.bookRepository   = bookRepository;
        this.memberRepository = memberRepository;
    }

    // ── Issue a book ─────────────────────────────────────────────────────────

    /**
     * Creates an issue record inside a single transaction.
     * Uses a PESSIMISTIC_WRITE lock on the book row to prevent race conditions.
     */
    @Transactional
    public IssueResponse issueBook(IssueRequest req) {
        // Validate member exists
        Member member = memberRepository.findById(req.getMemberId())
                .orElseThrow(() -> LibraryException.notFound(
                        "Member not found with id: " + req.getMemberId()));

        // Lock book row for update
        Book book = bookRepository.findByIdForUpdate(req.getBookId())
                .orElseThrow(() -> LibraryException.notFound(
                        "Book not found with id: " + req.getBookId()));

        // Availability check
        if (book.getAvailable() <= 0) {
            throw LibraryException.conflict(
                    "No copies of this book are currently available");
        }

        // Duplicate issue check (same member, same book, not yet returned)
        if (issueRepository.existsActiveDuplicate(req.getBookId(), req.getMemberId())) {
            throw LibraryException.conflict(
                    "This member already has an unreturned copy of this book");
        }

        // Create issue record
        LocalDate today = LocalDate.now();
        Issue issue = new Issue();
        issue.setBook(book);
        issue.setMember(member);
        issue.setIssueDate(today);
        issue.setDueDate(today.plusDays(LOAN_DAYS));

        // Decrement available
        book.setAvailable(book.getAvailable() - 1);
        bookRepository.save(book);

        return new IssueResponse(issueRepository.save(issue));
    }

    // ── Return a book ─────────────────────────────────────────────────────────

    /**
     * Returns a book and computes fine using BigDecimal for precision.
     * Fine = max(0, daysPastDue) * Rs. 2.00
     */
    @Transactional
    public ReturnResponse returnBook(Integer issueId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> LibraryException.notFound(
                        "Issue record not found with id: " + issueId));

        if (issue.isReturned()) {
            throw LibraryException.conflict("This book has already been returned");
        }

        LocalDate today   = LocalDate.now();
        long      lateDays = Math.max(0, ChronoUnit.DAYS.between(issue.getDueDate(), today));
        BigDecimal fine   = FINE_PER_DAY.multiply(BigDecimal.valueOf(lateDays));

        issue.setReturnDate(today);
        issue.setFine(fine);
        issueRepository.save(issue);

        // Increment available
        Book book = issue.getBook();
        book.setAvailable(book.getAvailable() + 1);
        bookRepository.save(book);

        String message = fine.compareTo(BigDecimal.ZERO) > 0
                ? String.format("Book returned late. Fine: Rs. %.2f", fine)
                : "Book returned on time. No fine charged.";

        return new ReturnResponse(issueId, today, fine, message);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<IssueResponse> getActiveIssues() {
        return issueRepository.findAllActive()
                .stream()
                .map(IssueResponse::new)
                .toList();
    }

    public List<IssueResponse> getOverdueIssues() {
        return issueRepository.findAllOverdue(LocalDate.now())
                .stream()
                .map(IssueResponse::new)
                .toList();
    }

    public List<IssueResponse> getIssuesByMember(Integer memberId) {
        return issueRepository.findByMemberId(memberId)
                .stream()
                .map(IssueResponse::new)
                .toList();
    }
}

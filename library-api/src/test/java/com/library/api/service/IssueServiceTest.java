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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock  IssueRepository  issueRepository;
    @Mock  BookRepository   bookRepository;
    @Mock  MemberRepository memberRepository;

    @InjectMocks IssueService issueService;

    private Book   book;
    private Member member;

    @BeforeEach
    void setUp() {
        book = new Book("Clean Code", "Robert Martin", 3);
        book.setAvailable(2);
        // Use reflection to set id (no public setter needed in entity)
        setId(book, 1);

        member = new Member("Swaroop", "swaroop@gmail.com", "9876543210");
        setId(member, 1);
    }

    // ── Fine calculation ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Fine is zero when returned on or before due date")
    void fine_onTime_isZero() {
        Issue issue = buildIssue(LocalDate.now().minusDays(5),
                                 LocalDate.now().plusDays(9));   // due in future
        when(issueRepository.findById(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any())).thenReturn(issue);
        when(bookRepository.save(any())).thenReturn(book);

        ReturnResponse resp = issueService.returnBook(1);

        assertThat(resp.getFine()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(resp.getMessage()).contains("on time");
    }

    @Test
    @DisplayName("Fine is Rs. 2 per late day")
    void fine_lateDays_calculatedCorrectly() {
        // Due date was 5 days ago → fine = 5 * 2 = Rs. 10
        Issue issue = buildIssue(LocalDate.now().minusDays(19),
                                 LocalDate.now().minusDays(5));
        when(issueRepository.findById(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any())).thenReturn(issue);
        when(bookRepository.save(any())).thenReturn(book);

        ReturnResponse resp = issueService.returnBook(1);

        assertThat(resp.getFine()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(resp.getMessage()).contains("Rs. 10.00");
    }

    @Test
    @DisplayName("Fine uses BigDecimal precision — no floating point drift")
    void fine_bigDecimalPrecision() {
        // 3 days late → 3 * 2.00 = 6.00 exactly
        Issue issue = buildIssue(LocalDate.now().minusDays(17),
                                 LocalDate.now().minusDays(3));
        when(issueRepository.findById(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any())).thenReturn(issue);
        when(bookRepository.save(any())).thenReturn(book);

        ReturnResponse resp = issueService.returnBook(1);

        assertThat(resp.getFine()).isEqualByComparingTo(new BigDecimal("6.00"));
    }

    // ── Issue rules ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("Issue succeeds when book is available")
    void issue_success() {
        IssueRequest req = issueRequest(1, 1);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(1)).thenReturn(Optional.of(book));
        when(issueRepository.existsActiveDuplicate(1, 1)).thenReturn(false);
        when(issueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(bookRepository.save(any())).thenReturn(book);

        IssueResponse resp = issueService.issueBook(req);

        assertThat(resp).isNotNull();
        verify(bookRepository).save(argThat(b -> b.getAvailable() == 1)); // decremented
    }

    @Test
    @DisplayName("Issue fails with 409 when no copies available")
    void issue_noAvailableCopies_throws409() {
        book.setAvailable(0);
        IssueRequest req = issueRequest(1, 1);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(1)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> issueService.issueBook(req))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    @DisplayName("Issue fails with 404 when book not found")
    void issue_bookNotFound_throws404() {
        IssueRequest req = issueRequest(99, 1);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> issueService.issueBook(req))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("Issue fails with 404 when member not found")
    void issue_memberNotFound_throws404() {
        IssueRequest req = issueRequest(1, 99);
        when(memberRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> issueService.issueBook(req))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("Issue fails with 409 when member already has unreturned copy")
    void issue_duplicateActive_throws409() {
        IssueRequest req = issueRequest(1, 1);
        when(memberRepository.findById(1)).thenReturn(Optional.of(member));
        when(bookRepository.findByIdForUpdate(1)).thenReturn(Optional.of(book));
        when(issueRepository.existsActiveDuplicate(1, 1)).thenReturn(true);

        assertThatThrownBy(() -> issueService.issueBook(req))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.CONFLICT));
    }

    // ── Return rules ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Return fails with 409 when already returned")
    void return_alreadyReturned_throws409() {
        Issue issue = buildIssue(LocalDate.now().minusDays(5),
                                 LocalDate.now().plusDays(9));
        issue.setReturnDate(LocalDate.now().minusDays(1));  // already returned

        when(issueRepository.findById(1)).thenReturn(Optional.of(issue));

        assertThatThrownBy(() -> issueService.returnBook(1))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    @DisplayName("Return fails with 404 when issue not found")
    void return_issueNotFound_throws404() {
        when(issueRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> issueService.returnBook(999))
                .isInstanceOf(LibraryException.class)
                .satisfies(e -> assertThat(((LibraryException) e).getStatus())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("Available count increments on successful return")
    void return_incrementsAvailable() {
        book.setAvailable(1);
        Issue issue = buildIssue(LocalDate.now().minusDays(3),
                                 LocalDate.now().plusDays(11));
        when(issueRepository.findById(1)).thenReturn(Optional.of(issue));
        when(issueRepository.save(any())).thenReturn(issue);
        when(bookRepository.save(any())).thenReturn(book);

        issueService.returnBook(1);

        verify(bookRepository).save(argThat(b -> b.getAvailable() == 2)); // incremented
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Issue buildIssue(LocalDate issueDate, LocalDate dueDate) {
        Issue issue = new Issue();
        issue.setBook(book);
        issue.setMember(member);
        issue.setIssueDate(issueDate);
        issue.setDueDate(dueDate);
        issue.setFine(BigDecimal.ZERO);
        setId(issue, 1);
        return issue;
    }

    private IssueRequest issueRequest(int bookId, int memberId) {
        IssueRequest req = new IssueRequest();
        req.setBookId(bookId);
        req.setMemberId(memberId);
        return req;
    }

    /** Reflectively set the id field (no public setter on entity). */
    private void setId(Object entity, int id) {
        try {
            var field = entity.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

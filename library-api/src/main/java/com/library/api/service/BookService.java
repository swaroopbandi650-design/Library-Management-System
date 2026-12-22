package com.library.api.service;

import com.library.api.dto.BookRequest;
import com.library.api.dto.BookResponse;
import com.library.api.entity.Book;
import com.library.api.exception.LibraryException;
import com.library.api.repository.BookRepository;
import com.library.api.repository.IssueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository  bookRepository;
    private final IssueRepository issueRepository;

    public BookService(BookRepository bookRepository, IssueRepository issueRepository) {
        this.bookRepository  = bookRepository;
        this.issueRepository = issueRepository;
    }

    public List<BookResponse> getAll() {
        return bookRepository.findAll()
                .stream()
                .map(BookResponse::new)
                .toList();
    }

    public List<BookResponse> search(String keyword) {
        return bookRepository.search(keyword)
                .stream()
                .map(BookResponse::new)
                .toList();
    }

    public BookResponse getById(Integer id) {
        return new BookResponse(findOrThrow(id));
    }

    @Transactional
    public BookResponse create(BookRequest req) {
        Book book = new Book(
                req.getTitle().trim(),
                req.getAuthor().trim(),
                req.getQuantity());
        return new BookResponse(bookRepository.save(book));
    }

    /**
     * Updates title, author, and quantity.
     * Recomputes available = available + (newQty - oldQty).
     * Rejects if the result would be negative (some copies still issued).
     */
    @Transactional
    public BookResponse update(Integer id, BookRequest req) {
        Book book = findOrThrow(id);

        int oldQty     = book.getQuantity();
        int newQty     = req.getQuantity();
        int newAvail   = book.getAvailable() + (newQty - oldQty);

        if (newAvail < 0) {
            throw LibraryException.badRequest(
                    "Quantity is lower than copies currently issued");
        }

        book.setTitle(req.getTitle().trim());
        book.setAuthor(req.getAuthor().trim());
        book.setQuantity(newQty);
        book.setAvailable(newAvail);

        return new BookResponse(bookRepository.save(book));
    }

    /**
     * Deletes a book only if it has no active (unreturned) issues.
     */
    @Transactional
    public void delete(Integer id) {
        findOrThrow(id);   // 404 if not found

        if (issueRepository.hasActiveIssues(id)) {
            throw LibraryException.conflict(
                    "Cannot delete book: it has active (unreturned) issues");
        }
        bookRepository.deleteById(id);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Book findOrThrow(Integer id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> LibraryException.notFound(
                        "Book not found with id: " + id));
    }
}

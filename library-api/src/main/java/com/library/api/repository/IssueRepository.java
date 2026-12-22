package com.library.api.repository;

import com.library.api.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Integer> {

    /** All currently active (unreturned) issues ordered by due date. */
    @Query("SELECT i FROM Issue i JOIN FETCH i.book JOIN FETCH i.member " +
           "WHERE i.returnDate IS NULL ORDER BY i.dueDate ASC")
    List<Issue> findAllActive();

    /** Active issues where due date is before today (overdue). */
    @Query("SELECT i FROM Issue i JOIN FETCH i.book JOIN FETCH i.member " +
           "WHERE i.returnDate IS NULL AND i.dueDate < :today " +
           "ORDER BY i.dueDate ASC")
    List<Issue> findAllOverdue(@Param("today") LocalDate today);

    /** Full issue history for a specific member. */
    @Query("SELECT i FROM Issue i JOIN FETCH i.book JOIN FETCH i.member " +
           "WHERE i.member.id = :memberId ORDER BY i.issueDate DESC")
    List<Issue> findByMemberId(@Param("memberId") Integer memberId);

    /** Check if a member already has an unreturned copy of the same book. */
    @Query("SELECT COUNT(i) > 0 FROM Issue i " +
           "WHERE i.book.id = :bookId AND i.member.id = :memberId " +
           "AND i.returnDate IS NULL")
    boolean existsActiveDuplicate(@Param("bookId")   Integer bookId,
                                  @Param("memberId") Integer memberId);

    /** Check if a member has any active (unreturned) issues. */
    @Query("SELECT COUNT(i) > 0 FROM Issue i " +
           "WHERE i.member.id = :memberId AND i.returnDate IS NULL")
    boolean hasActiveIssuesByMember(@Param("memberId") Integer memberId);

    /** Check if a book has any active (unreturned) issues. */
    @Query("SELECT COUNT(i) > 0 FROM Issue i " +
           "WHERE i.book.id = :bookId AND i.returnDate IS NULL")
    boolean hasActiveIssues(@Param("bookId") Integer bookId);

    /** Count of all currently active issues. */
    @Query("SELECT COUNT(i) FROM Issue i WHERE i.returnDate IS NULL")
    long countActive();

    /** Count of all overdue issues. */
    @Query("SELECT COUNT(i) FROM Issue i " +
           "WHERE i.returnDate IS NULL AND i.dueDate < :today")
    long countOverdue(@Param("today") LocalDate today);
}

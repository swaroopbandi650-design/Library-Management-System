package com.library.api.service;

import com.library.api.dto.StatsResponse;
import com.library.api.repository.BookRepository;
import com.library.api.repository.IssueRepository;
import com.library.api.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private final BookRepository   bookRepository;
    private final MemberRepository memberRepository;
    private final IssueRepository  issueRepository;

    public StatsService(BookRepository bookRepository,
                        MemberRepository memberRepository,
                        IssueRepository issueRepository) {
        this.bookRepository   = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository  = issueRepository;
    }

    public StatsResponse getStats() {
        long totalBooks     = bookRepository.count();
        long totalMembers   = memberRepository.count();
        long activeIssues   = issueRepository.countActive();
        long overdueIssues  = issueRepository.countOverdue(LocalDate.now());
        long availableBooks = bookRepository.sumAvailable();

        return new StatsResponse(
                totalBooks,
                totalMembers,
                activeIssues,
                overdueIssues,
                availableBooks);
    }
}

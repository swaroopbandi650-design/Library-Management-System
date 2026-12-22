package com.library.api.service;

import com.library.api.dto.MemberRequest;
import com.library.api.dto.MemberResponse;
import com.library.api.entity.Member;
import com.library.api.exception.LibraryException;
import com.library.api.repository.IssueRepository;
import com.library.api.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final IssueRepository  issueRepository;

    public MemberService(MemberRepository memberRepository,
                         IssueRepository issueRepository) {
        this.memberRepository = memberRepository;
        this.issueRepository  = issueRepository;
    }

    public List<MemberResponse> getAll() {
        return memberRepository.findAll()
                .stream()
                .map(MemberResponse::new)
                .toList();
    }

    public List<MemberResponse> search(String keyword) {
        return memberRepository.search(keyword)
                .stream()
                .map(MemberResponse::new)
                .toList();
    }

    public MemberResponse getById(Integer id) {
        return new MemberResponse(findOrThrow(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest req) {
        String normalizedEmail = req.getEmail().trim().toLowerCase();
        if (memberRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw LibraryException.conflict("Email already registered");
        }
        Member member = new Member(
                req.getName().trim(),
                normalizedEmail,
                req.getPhone().trim());
        return new MemberResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse update(Integer id, MemberRequest req) {
        Member member = findOrThrow(id);
        String normalizedEmail = req.getEmail().trim().toLowerCase();

        // Allow same email (no change); reject if a DIFFERENT member uses it
        if (!normalizedEmail.equals(member.getEmail())
                && memberRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw LibraryException.conflict("Email already registered");
        }

        member.setName(req.getName().trim());
        member.setEmail(normalizedEmail);
        member.setPhone(req.getPhone().trim());
        return new MemberResponse(memberRepository.save(member));
    }

    /**
     * Deletes a member only if they have no unreturned books.
     */
    @Transactional
    public void delete(Integer id) {
        findOrThrow(id);   // 404 if not found

        boolean hasActive = issueRepository.hasActiveIssuesByMember(id);

        if (hasActive) {
            throw LibraryException.conflict(
                    "Cannot delete member: they have unreturned books");
        }
        memberRepository.deleteById(id);
    }

    public List<com.library.api.dto.IssueResponse> getIssues(Integer id) {
        findOrThrow(id);   // 404 if not found
        return issueRepository.findByMemberId(id)
                .stream()
                .map(com.library.api.dto.IssueResponse::new)
                .toList();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    Member findOrThrow(Integer id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> LibraryException.notFound(
                        "Member not found with id: " + id));
    }
}

package com.library.api.controller;

import com.library.api.dto.IssueResponse;
import com.library.api.dto.MemberRequest;
import com.library.api.dto.MemberResponse;
import com.library.api.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    /**
     * GET /api/members
     * GET /api/members?search=keyword
     */
    @GetMapping
    public ResponseEntity<List<MemberResponse>> getMembers(
            @RequestParam(required = false) String search) {
        List<MemberResponse> result = (search != null && !search.isBlank())
                ? memberService.search(search.trim())
                : memberService.getAll();
        return ResponseEntity.ok(result);
    }

    /** GET /api/members/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getMember(@PathVariable Integer id) {
        return ResponseEntity.ok(memberService.getById(id));
    }

    /** POST /api/members */
    @PostMapping
    public ResponseEntity<MemberResponse> createMember(@Valid @RequestBody MemberRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(req));
    }

    /** PUT /api/members/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<MemberResponse> updateMember(@PathVariable Integer id,
                                                       @Valid @RequestBody MemberRequest req) {
        return ResponseEntity.ok(memberService.update(id, req));
    }

    /** DELETE /api/members/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable Integer id) {
        memberService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/members/{id}/issues */
    @GetMapping("/{id}/issues")
    public ResponseEntity<List<IssueResponse>> getMemberIssues(@PathVariable Integer id) {
        return ResponseEntity.ok(memberService.getIssues(id));
    }
}

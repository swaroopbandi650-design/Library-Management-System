package com.library.api.controller;

import com.library.api.dto.IssueRequest;
import com.library.api.dto.IssueResponse;
import com.library.api.dto.ReturnResponse;
import com.library.api.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    /** POST /api/issues */
    @PostMapping
    public ResponseEntity<IssueResponse> issueBook(@Valid @RequestBody IssueRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(issueService.issueBook(req));
    }

    /** POST /api/issues/{id}/return */
    @PostMapping("/{id}/return")
    public ResponseEntity<ReturnResponse> returnBook(@PathVariable Integer id) {
        return ResponseEntity.ok(issueService.returnBook(id));
    }

    /** GET /api/issues/active */
    @GetMapping("/active")
    public ResponseEntity<List<IssueResponse>> getActiveIssues() {
        return ResponseEntity.ok(issueService.getActiveIssues());
    }

    /** GET /api/issues/overdue */
    @GetMapping("/overdue")
    public ResponseEntity<List<IssueResponse>> getOverdueIssues() {
        return ResponseEntity.ok(issueService.getOverdueIssues());
    }
}

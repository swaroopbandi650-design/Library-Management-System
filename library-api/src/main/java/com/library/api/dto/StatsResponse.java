package com.library.api.dto;

public class StatsResponse {
    private final long totalBooks;
    private final long totalMembers;
    private final long activeIssues;
    private final long overdueIssues;
    private final long availableBooks;

    public StatsResponse(long totalBooks, long totalMembers,
                         long activeIssues, long overdueIssues,
                         long availableBooks) {
        this.totalBooks     = totalBooks;
        this.totalMembers   = totalMembers;
        this.activeIssues   = activeIssues;
        this.overdueIssues  = overdueIssues;
        this.availableBooks = availableBooks;
    }

    public long getTotalBooks()     { return totalBooks; }
    public long getTotalMembers()   { return totalMembers; }
    public long getActiveIssues()   { return activeIssues; }
    public long getOverdueIssues()  { return overdueIssues; }
    public long getAvailableBooks() { return availableBooks; }
}

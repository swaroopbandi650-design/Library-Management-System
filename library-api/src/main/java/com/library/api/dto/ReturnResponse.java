package com.library.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReturnResponse {
    private final Integer    issueId;
    private final LocalDate  returnDate;
    private final BigDecimal fine;
    private final String     message;

    public ReturnResponse(Integer issueId, LocalDate returnDate,
                          BigDecimal fine, String message) {
        this.issueId    = issueId;
        this.returnDate = returnDate;
        this.fine       = fine;
        this.message    = message;
    }

    public Integer    getIssueId()    { return issueId; }
    public LocalDate  getReturnDate() { return returnDate; }
    public BigDecimal getFine()       { return fine; }
    public String     getMessage()    { return message; }
}

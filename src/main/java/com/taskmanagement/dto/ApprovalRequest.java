package com.taskmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ApprovalRequest {

    @NotBlank(message = "Decision is required")
    @Pattern(regexp = "APPROVE|REJECT", message = "Decision must be APPROVE or REJECT")
    private String decision;

    private String comment;

    public ApprovalRequest() {}

    public ApprovalRequest(String decision, String comment) {
        this.decision = decision;
        this.comment = comment;
    }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}

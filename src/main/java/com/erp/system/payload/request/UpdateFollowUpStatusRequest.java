package com.erp.system.payload.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@ToString
public class UpdateFollowUpStatusRequest {

    private String status;

    private String followUpStatus;

    private String description;

    private String notes;

    private String remarks;

    private String remark;

    private String comment;

    private UUID userId;

    public UpdateFollowUpStatusRequest() {
    }

    public UpdateFollowUpStatusRequest(String status, String followUpStatus, String description, String notes, String remarks, String remark, String comment, UUID userId) {
        this.status = status;
        this.followUpStatus = followUpStatus;
        this.description = description;
        this.notes = notes;
        this.remarks = remarks;
        this.remark = remark;
        this.comment = comment;
        this.userId = userId;
    }

    public String getStatus() {
        if (status != null && !status.trim().isEmpty()) {
            return status.trim();
        }
        if (followUpStatus != null && !followUpStatus.trim().isEmpty()) {
            return followUpStatus.trim();
        }
        return status;
    }

    public String getDescription() {
        if (description != null && !description.trim().isEmpty()) {
            return description.trim();
        }
        if (notes != null && !notes.trim().isEmpty()) {
            return notes.trim();
        }
        if (remarks != null && !remarks.trim().isEmpty()) {
            return remarks.trim();
        }
        if (remark != null && !remark.trim().isEmpty()) {
            return remark.trim();
        }
        if (comment != null && !comment.trim().isEmpty()) {
            return comment.trim();
        }
        return description;
    }
}

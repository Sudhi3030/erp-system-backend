package com.erp.system.payload.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class SocialSubmissionResponse {

    private UUID uuid;

    private UUID doctorId;

    private String doctorName;

    private LocalDate submissionDate;

    private String contentType;

    private String title;

    private String description;

    private String contentCaption;

    private String urlLink;

    private String linkDescription;

    private String status;

    private String rejectionReason;

    private UUID reviewedBy;

    private LocalDateTime reviewedAt;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime modifiedAt;
}

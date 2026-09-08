package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@Table("social_submission")
public class SocialSubmissionEntity extends BasicEntity {

    @Id
    private UUID uuid;

    private UUID doctorId;

    private String contentType; // "Article", "Video", "Testimonial", "Post"

    private String title;

    private String description;

    private String contentCaption;

    private String urlLink;

    private String linkDescription;

    private String status; // "Pending", "Approved", "Rejected"

    private String rejectionReason;

    private LocalDate submissionDate;

    private UUID reviewedBy;

    private LocalDateTime reviewedAt;
}

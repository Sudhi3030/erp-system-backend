package com.erp.system.service.impl;

import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateSocialSubmissionRequest;
import com.erp.system.payload.request.ReviewSocialSubmissionRequest;
import com.erp.system.payload.request.UpdateSocialSubmissionRequest;
import com.erp.system.payload.response.SocialSubmissionResponse;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.SocialSubmissionEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.SocialSubmissionRepository;
import com.erp.system.service.socialSubmission.impl.SocialSubmissionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SocialSubmissionServiceImplTest {

    @Mock
    private SocialSubmissionRepository socialSubmissionRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private com.erp.system.persistence.custom.repository.SocialSubmissionCustomRepository socialSubmissionCustomRepository;

    @InjectMocks
    private SocialSubmissionServiceImpl socialSubmissionService;

    private SocialSubmissionEntity submissionEntity;
    private SocialSubmissionResponse submissionResponse;
    private DoctorEntity doctorEntity;
    private UUID submissionId;
    private UUID doctorId;

    @BeforeEach
    void setUp() {
        submissionId = UUID.randomUUID();
        doctorId = UUID.randomUUID();

        doctorEntity = new DoctorEntity();
        doctorEntity.setUuid(doctorId);
        doctorEntity.setSpeciality("General Physician");
        doctorEntity.setActive(true);

        submissionEntity = new SocialSubmissionEntity();
        submissionEntity.setUuid(submissionId);
        submissionEntity.setDoctorId(doctorId);
        submissionEntity.setContentType("Article");
        submissionEntity.setTitle("Benefits of Ayurveda");
        submissionEntity.setDescription("Comprehensive guide on ayurvedic nutrition");
        submissionEntity.setContentCaption("Explore wellness tips #Ayurveda");
        submissionEntity.setUrlLink("https://example.com/ayurveda");
        submissionEntity.setLinkDescription("Clinical study reference");
        submissionEntity.setStatus("Pending");
        submissionEntity.setSubmissionDate(LocalDate.of(2026, 9, 8));
        submissionEntity.setActive(true);
        submissionEntity.setIsDelete(false);

        submissionResponse = SocialSubmissionResponse.builder()
                .uuid(submissionId)
                .doctorId(doctorId)
                .doctorName("Dr. Ananya Sharma")
                .submissionDate(LocalDate.of(2026, 9, 8))
                .contentType("Article")
                .title("Benefits of Ayurveda")
                .description("Comprehensive guide on ayurvedic nutrition")
                .contentCaption("Explore wellness tips #Ayurveda")
                .urlLink("https://example.com/ayurveda")
                .linkDescription("Clinical study reference")
                .status("Pending")
                .active(true)
                .createdAt(LocalDateTime.now())
                .modifiedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllSubmissions() {
        org.springframework.data.domain.Page<SocialSubmissionResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(submissionResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(socialSubmissionCustomRepository.getSubmissionList(any(), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(socialSubmissionService.getAllSubmissions("Ayurveda", "Pending", "Article", 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertNotNull(response.getResult());
                    List<SocialSubmissionResponse> list = (List<SocialSubmissionResponse>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Benefits of Ayurveda", list.get(0).getTitle());
                })
                .verifyComplete();
    }

    @Test
    void testGetSubmissionById_Success() {
        Mockito.when(socialSubmissionRepository.findJoinedById(submissionId))
                .thenReturn(Mono.just(submissionResponse));

        StepVerifier.create(socialSubmissionService.getSubmissionById(submissionId))
                .assertNext(response -> {
                    assertNotNull(response);
                    SocialSubmissionResponse resp = (SocialSubmissionResponse) response.getResult();
                    assertEquals("Benefits of Ayurveda", resp.getTitle());
                    assertEquals("Dr. Ananya Sharma", resp.getDoctorName());
                })
                .verifyComplete();
    }

    @Test
    void testGetSubmissionById_NotFound() {
        Mockito.when(socialSubmissionRepository.findJoinedById(submissionId))
                .thenReturn(Mono.empty());

        StepVerifier.create(socialSubmissionService.getSubmissionById(submissionId))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void testGetSubmissionsByDoctor_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        org.springframework.data.domain.Page<SocialSubmissionResponse> page =
                new org.springframework.data.domain.PageImpl<>(List.of(submissionResponse), org.springframework.data.domain.PageRequest.of(0, 10), 1L);

        Mockito.when(socialSubmissionCustomRepository.getSubmissionList(Mockito.eq(doctorId), any(), any(), any(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(Mono.just(page));

        StepVerifier.create(socialSubmissionService.getSubmissionsByDoctor(doctorId, null, null, 0, 10))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<SocialSubmissionResponse> list = (List<SocialSubmissionResponse>) response.getResult();
                    assertEquals(1, list.size());
                })
                .verifyComplete();
    }

    @Test
    void testCreateSubmission_Success() {
        Mockito.when(doctorRepository.findById(doctorId))
                .thenReturn(Mono.just(doctorEntity));

        Mockito.when(socialSubmissionRepository.save(any(SocialSubmissionEntity.class)))
                .thenReturn(Mono.just(submissionEntity));

        CreateSocialSubmissionRequest request = CreateSocialSubmissionRequest.builder()
                .doctorId(doctorId)
                .contentType("Article")
                .title("Benefits of Ayurveda")
                .description("Comprehensive guide")
                .contentCaption("Wellness tips")
                .urlLink("https://example.com")
                .linkDescription("Reference")
                .build();

        StepVerifier.create(socialSubmissionService.createSubmission(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testResubmitSubmission_Success() {
        submissionEntity.setStatus("Rejected");
        submissionEntity.setRejectionReason("Need more citations");

        Mockito.when(socialSubmissionRepository.findById(submissionId))
                .thenReturn(Mono.just(submissionEntity));

        Mockito.when(socialSubmissionRepository.save(any(SocialSubmissionEntity.class)))
                .thenReturn(Mono.just(submissionEntity));

        UpdateSocialSubmissionRequest request = UpdateSocialSubmissionRequest.builder()
                .uuid(submissionId)
                .title("Benefits of Ayurveda (Revised)")
                .description("Updated guide with citations")
                .build();

        StepVerifier.create(socialSubmissionService.resubmitSubmission(submissionId, request))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("Pending", submissionEntity.getStatus());
                    assertNull(submissionEntity.getRejectionReason());
                })
                .verifyComplete();
    }

    @Test
    void testReviewSubmission_Approved() {
        Mockito.when(socialSubmissionRepository.findById(submissionId))
                .thenReturn(Mono.just(submissionEntity));

        Mockito.when(socialSubmissionRepository.save(any(SocialSubmissionEntity.class)))
                .thenReturn(Mono.just(submissionEntity));

        ReviewSocialSubmissionRequest request = ReviewSocialSubmissionRequest.builder()
                .status("Approved")
                .rejectionReason(null)
                .reviewedBy(UUID.randomUUID())
                .build();

        StepVerifier.create(socialSubmissionService.reviewSubmission(submissionId, request))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("Approved", submissionEntity.getStatus());
                })
                .verifyComplete();
    }

    @Test
    void testReviewSubmission_Rejected() {
        Mockito.when(socialSubmissionRepository.findById(submissionId))
                .thenReturn(Mono.just(submissionEntity));

        Mockito.when(socialSubmissionRepository.save(any(SocialSubmissionEntity.class)))
                .thenReturn(Mono.just(submissionEntity));

        ReviewSocialSubmissionRequest request = ReviewSocialSubmissionRequest.builder()
                .status("Rejected")
                .rejectionReason("Video quality does not meet resolution guidelines")
                .reviewedBy(UUID.randomUUID())
                .build();

        StepVerifier.create(socialSubmissionService.reviewSubmission(submissionId, request))
                .assertNext(response -> {
                    assertNotNull(response);
                    assertEquals("Rejected", submissionEntity.getStatus());
                    assertEquals("Video quality does not meet resolution guidelines", submissionEntity.getRejectionReason());
                })
                .verifyComplete();
    }

    @Test
    void testDeleteSubmission_Success() {
        Mockito.when(socialSubmissionRepository.findById(submissionId))
                .thenReturn(Mono.just(submissionEntity));

        Mockito.when(socialSubmissionRepository.save(any(SocialSubmissionEntity.class)))
                .thenReturn(Mono.just(submissionEntity));

        StepVerifier.create(socialSubmissionService.deleteSubmission(submissionId))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }
}

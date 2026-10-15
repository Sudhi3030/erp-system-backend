package com.erp.system.service.therapy.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapySessionMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapySessionResponse;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.persistence.repository.TherapyRepository;
import com.erp.system.persistence.repository.TherapySessionRepository;
import com.erp.system.service.therapy.TherapySessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TherapySessionServiceImpl implements TherapySessionService {

    private final TherapySessionRepository therapySessionRepository;
    private final TherapySessionMapper therapySessionMapper;
    
    private final PatientRepository patientRepository;
    private final TherapyRepository therapyRepository;

    @Override
    public Mono<ApiGetResponse> getAllSessions(UUID patientId, UUID assignmentId, String status, UUID userId, int page, int size) {
        int limit = size;
        long offset = (long) page * size;

        return therapySessionRepository.findAllBySearchAndPagination(patientId, assignmentId, status, userId, limit, offset)
                .flatMap(ts -> Mono.zip(
                        patientRepository.findById(ts.getPatientId()).map(patient -> patient.getName()).defaultIfEmpty(""),
                        therapyRepository.findById(ts.getTherapyId()).map(therapy -> therapy.getName()).defaultIfEmpty("")
                ).map(tuple -> {
                    TherapySessionResponse resp = therapySessionMapper.toResponse(ts);
                    resp.setPatientName(tuple.getT1());
                    resp.setTherapyName(tuple.getT2());
                    resp.setUserId(ts.getUserId());
                    if (ts.getSessionTime() != null) {
                        resp.setSessionTime(ts.getSessionTime());
                    }
                    return resp;
                }))
                .collectList()
                .flatMap(list -> therapySessionRepository.countBySearch(patientId, assignmentId, status, userId)
                        .map(total -> {
                            ApiGetResponse response = new ApiGetResponse();
                            response.setResult(list);
                            response.setTotalElements(total);
                            response.setNoOfElements(list.size());
                            int pages = (int) Math.ceil((double) total / size);
                            response.setNoOfPages(pages);
                            return response;
                        })
                );
    }

    @Transactional
    @Override
    public Mono<ApiResponse> updateSessionStatus(UUID id, String status, String remarks, LocalDate date) {
        return therapySessionRepository.findById(id)
                .filter(ts -> !ts.getIsDelete())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.THERAPY_SESSION_NOT_FOUND)))
                .flatMap(session -> {
                    session.setStatus(status);
                    if (remarks != null) {
                        session.setRemarks(remarks);
                    }
                    if (date != null) {
                        session.setSessionDate(date);
                    }
                    session.setModifiedAt(LocalDateTime.now());
                    return therapySessionRepository.save(session);
                })
                .thenReturn(new ApiResponse());
    }
}

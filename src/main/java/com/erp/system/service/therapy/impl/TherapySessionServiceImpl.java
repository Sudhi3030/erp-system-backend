package com.erp.system.service.therapy.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.TherapySessionMapper;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.TherapySessionResponse;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.entity.TherapyEntity;
import com.erp.system.persistence.entity.TherapySessionEntity;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TherapySessionServiceImpl implements TherapySessionService {

    private final TherapySessionRepository therapySessionRepository;
    private final TherapySessionMapper therapySessionMapper;
    private final PatientRepository patientRepository;
    private final TherapyRepository therapyRepository;

    @Override
    public Mono<ApiGetResponse> getAllSessions(UUID patientId, UUID assignmentId, String status, UUID userId, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return therapySessionRepository.findAllBySearchAndPagination(patientId, assignmentId, status, userId, limit, offset)
                .collectList()
                .flatMap(sessions -> {
                    if (sessions.isEmpty()) {
                        ApiGetResponse response = new ApiGetResponse();
                        response.setResult(Collections.emptyList());
                        response.setTotalElements(0L);
                        response.setNoOfElements(0);
                        response.setNoOfPages(0);
                        return Mono.just(response);
                    }

                    Set<UUID> patientIds = sessions.stream()
                            .map(TherapySessionEntity::getPatientId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());

                    Set<UUID> therapyIds = sessions.stream()
                            .map(TherapySessionEntity::getTherapyId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());

                    Mono<Map<UUID, String>> patientNamesMono = patientIds.isEmpty()
                            ? Mono.just(Collections.emptyMap())
                            : patientRepository.findAllById(patientIds)
                            .collectMap(PatientEntity::getUuid, p -> p.getName() != null ? p.getName() : "");

                    Mono<Map<UUID, String>> therapyNamesMono = therapyIds.isEmpty()
                            ? Mono.just(Collections.emptyMap())
                            : therapyRepository.findAllById(therapyIds)
                            .collectMap(TherapyEntity::getUuid, t -> t.getName() != null ? t.getName() : "");

                    return Mono.zip(patientNamesMono, therapyNamesMono,
                                    therapySessionRepository.countBySearch(patientId, assignmentId, status, userId))
                            .map(tuple -> {
                                Map<UUID, String> patientMap = tuple.getT1();
                                Map<UUID, String> therapyMap = tuple.getT2();
                                Long total = tuple.getT3();

                                List<TherapySessionResponse> list = sessions.stream().map(ts -> {
                                    TherapySessionResponse resp = therapySessionMapper.toResponse(ts);
                                    resp.setPatientName(patientMap.getOrDefault(ts.getPatientId(), ""));
                                    resp.setTherapyName(therapyMap.getOrDefault(ts.getTherapyId(), ""));
                                    resp.setUserId(ts.getUserId());
                                    if (ts.getSessionTime() != null) {
                                        resp.setSessionTime(ts.getSessionTime());
                                    }
                                    return resp;
                                }).collect(Collectors.toList());

                                ApiGetResponse response = new ApiGetResponse();
                                response.setResult(list);
                                response.setTotalElements(total);
                                response.setNoOfElements(list.size());
                                response.setNoOfPages((int) Math.ceil((double) total / limit));
                                return response;
                            });
                });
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

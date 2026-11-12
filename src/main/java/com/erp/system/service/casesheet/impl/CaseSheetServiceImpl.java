package com.erp.system.service.casesheet.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateCaseSheetRequest;
import com.erp.system.payload.request.UpdateCaseSheetRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.CaseSheetResponse;
import com.erp.system.persistence.entity.CaseSheetEntity;
import com.erp.system.persistence.entity.PatientEntity;
import com.erp.system.persistence.repository.CaseSheetRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.casesheet.CaseSheetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CaseSheetServiceImpl implements CaseSheetService {

    private final CaseSheetRepository caseSheetRepository;
    private final PatientRepository patientRepository;

    @Override
    public Mono<ApiGetResponse> getCaseSheetsByPatient(String patientIdentifier) {
        try {
            UUID patientUuid = UUID.fromString(patientIdentifier);
            return patientRepository.findById(patientUuid)
                    .switchIfEmpty(Mono.just(new PatientEntity()))
                    .flatMap(patient -> caseSheetRepository.findByPatientIdAndIsDeleteFalseOrderByCreatedAtDesc(patientUuid)
                            .map(cs -> mapToResponseDirect(cs, patient))
                            .collectList()
                            .map(list -> {
                                ApiGetResponse res = new ApiGetResponse();
                                res.setResult(list);
                                res.setTotalElements((long) list.size());
                                res.setNoOfElements(list.size());
                                res.setNoOfPages(list.isEmpty() ? 0 : 1);
                                return res;
                            }));
        } catch (IllegalArgumentException e) {
            return patientRepository.findByPatientIdOrIdNumber(patientIdentifier)
                    .switchIfEmpty(Mono.just(new PatientEntity()))
                    .flatMap(patient -> caseSheetRepository.findByPatientIdentifier(patientIdentifier)
                            .map(cs -> mapToResponseDirect(cs, patient))
                            .collectList()
                            .map(list -> {
                                ApiGetResponse res = new ApiGetResponse();
                                res.setResult(list);
                                res.setTotalElements((long) list.size());
                                res.setNoOfElements(list.size());
                                res.setNoOfPages(list.isEmpty() ? 0 : 1);
                                return res;
                            }));
        }
    }

    @Override
    public Mono<ApiGetResponse> getCaseSheetById(UUID id) {
        return caseSheetRepository.findById(id)
                .filter(cs -> !Boolean.TRUE.equals(cs.getIsDelete()))
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("case.sheet.not.found")))
                .flatMap(this::mapToResponse)
                .map(response -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(response);
                    return res;
                });
    }

    @Override
    @Transactional
    public Mono<ApiResponse> createCaseSheet(CreateCaseSheetRequest request) {
        Mono<UUID> resolvePatientIdMono;
        if (request.getPatientId() != null) {
            resolvePatientIdMono = Mono.just(request.getPatientId());
        } else if (request.getPatientIdentifier() != null && !request.getPatientIdentifier().trim().isEmpty()) {
            resolvePatientIdMono = patientRepository.findByPatientIdOrIdNumber(request.getPatientIdentifier())
                    .map(PatientEntity::getUuid)
                    .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND)));
        } else {
            return Mono.error(new BadRequestException(MessageKeyConstants.PATIENT_IS_REQUIRED));
        }

        return resolvePatientIdMono.flatMap(patientId -> {
            CaseSheetEntity entity = CaseSheetEntity.builder()
                    .patientId(patientId)
                    .visitDate(request.getVisitDate() != null ? request.getVisitDate() : LocalDate.now())
                    .presentComplaints(request.getPresentComplaints())
                    .height(request.getHeight())
                    .weight(request.getWeight())
                    .bloodPressure(request.getBloodPressure())
                    .heartRate(request.getHeartRate())
                    .respiratoryRate(request.getRespiratoryRate())
                    .temperature(request.getTemperature())
                    .obgHistory(request.getObgHistory())
                    .appetite(request.getAppetite())
                    .sleep(request.getSleep())
                    .bowel(request.getBowel())
                    .micturition(request.getMicturition())
                    .thirst(request.getThirst())
                    .addiction(request.getAddiction())
                    .gpe(request.getGpe())
                    .systemicExamination(request.getSystemicExamination())
                    .generalDiagnosis(request.getGeneralDiagnosis())
                    .pulseLu(request.getPulseLu())
                    .pulseLi(request.getPulseLi())
                    .pulseSt(request.getPulseSt())
                    .pulseSp(request.getPulseSp())
                    .pulseTw(request.getPulseTw())
                    .pulsePc(request.getPulsePc())
                    .pulseHt(request.getPulseHt())
                    .pulseSi(request.getPulseSi())
                    .pulseLiv(request.getPulseLiv())
                    .pulseGb(request.getPulseGb())
                    .pulseUb(request.getPulseUb())
                    .pulseKid(request.getPulseKid())
                    .finalDiagnosis(request.getFinalDiagnosis())
                    .doctorSignature(request.getDoctorSignature())
                    .build();

            entity.setUserId(request.getUserId());
            entity.setActive(true);
            entity.setIsDelete(false);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setModifiedAt(LocalDateTime.now());

            return caseSheetRepository.save(entity)
                    .thenReturn(new ApiResponse());
        });
    }

    @Override
    @Transactional
    public Mono<ApiResponse> updateCaseSheet(UpdateCaseSheetRequest request) {
        return caseSheetRepository.findById(request.getUuid())
                .filter(cs -> !Boolean.TRUE.equals(cs.getIsDelete()))
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("case.sheet.not.found")))
                .flatMap(existing -> {
                    if (request.getPatientId() != null) existing.setPatientId(request.getPatientId());
                    if (request.getVisitDate() != null) existing.setVisitDate(request.getVisitDate());
                    if (request.getPresentComplaints() != null) existing.setPresentComplaints(request.getPresentComplaints());
                    if (request.getHeight() != null) existing.setHeight(request.getHeight());
                    if (request.getWeight() != null) existing.setWeight(request.getWeight());
                    if (request.getBloodPressure() != null) existing.setBloodPressure(request.getBloodPressure());
                    if (request.getHeartRate() != null) existing.setHeartRate(request.getHeartRate());
                    if (request.getRespiratoryRate() != null) existing.setRespiratoryRate(request.getRespiratoryRate());
                    if (request.getTemperature() != null) existing.setTemperature(request.getTemperature());
                    if (request.getObgHistory() != null) existing.setObgHistory(request.getObgHistory());
                    if (request.getAppetite() != null) existing.setAppetite(request.getAppetite());
                    if (request.getSleep() != null) existing.setSleep(request.getSleep());
                    if (request.getBowel() != null) existing.setBowel(request.getBowel());
                    if (request.getMicturition() != null) existing.setMicturition(request.getMicturition());
                    if (request.getThirst() != null) existing.setThirst(request.getThirst());
                    if (request.getAddiction() != null) existing.setAddiction(request.getAddiction());
                    if (request.getGpe() != null) existing.setGpe(request.getGpe());
                    if (request.getSystemicExamination() != null) existing.setSystemicExamination(request.getSystemicExamination());
                    
                    // Field above Pulse Diagnosis
                    if (request.getGeneralDiagnosis() != null) existing.setGeneralDiagnosis(request.getGeneralDiagnosis());
                    
                    // Pulse Diagnosis
                    if (request.getPulseLu() != null) existing.setPulseLu(request.getPulseLu());
                    if (request.getPulseLi() != null) existing.setPulseLi(request.getPulseLi());
                    if (request.getPulseSt() != null) existing.setPulseSt(request.getPulseSt());
                    if (request.getPulseSp() != null) existing.setPulseSp(request.getPulseSp());
                    if (request.getPulseTw() != null) existing.setPulseTw(request.getPulseTw());
                    if (request.getPulsePc() != null) existing.setPulsePc(request.getPulsePc());
                    if (request.getPulseHt() != null) existing.setPulseHt(request.getPulseHt());
                    if (request.getPulseSi() != null) existing.setPulseSi(request.getPulseSi());
                    if (request.getPulseLiv() != null) existing.setPulseLiv(request.getPulseLiv());
                    if (request.getPulseGb() != null) existing.setPulseGb(request.getPulseGb());
                    if (request.getPulseUb() != null) existing.setPulseUb(request.getPulseUb());
                    if (request.getPulseKid() != null) existing.setPulseKid(request.getPulseKid());

                    if (request.getFinalDiagnosis() != null) existing.setFinalDiagnosis(request.getFinalDiagnosis());
                    if (request.getDoctorSignature() != null) existing.setDoctorSignature(request.getDoctorSignature());
                    if (request.getActive() != null) existing.setActive(request.getActive());
                    if (request.getUserId() != null) existing.setModifiedBy(request.getUserId());
                    existing.setModifiedAt(LocalDateTime.now());

                    return caseSheetRepository.save(existing)
                            .thenReturn(new ApiResponse());
                });
    }

    @Override
    @Transactional
    public Mono<ApiResponse> deleteCaseSheet(UUID id) {
        return caseSheetRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("case.sheet.not.found")))
                .flatMap(existing -> {
                    existing.setIsDelete(true);
                    existing.setActive(false);
                    existing.setModifiedAt(LocalDateTime.now());
                    return caseSheetRepository.save(existing)
                            .thenReturn(new ApiResponse());
                });
    }

    private CaseSheetResponse mapToResponseDirect(CaseSheetEntity entity, PatientEntity patient) {
        CaseSheetResponse res = buildBaseResponse(entity);
        if (patient != null && patient.getUuid() != null) {
            res.setPatientCustomId(patient.getPatientId() != null ? patient.getPatientId() : patient.getIdNumber());
            res.setPatientName(patient.getName());
        }
        return res;
    }

    private Mono<CaseSheetResponse> mapToResponse(CaseSheetEntity entity) {
        CaseSheetResponse res = buildBaseResponse(entity);

        if (entity.getPatientId() != null) {
            return patientRepository.findById(entity.getPatientId())
                    .map(p -> {
                        res.setPatientCustomId(p.getPatientId() != null ? p.getPatientId() : p.getIdNumber());
                        res.setPatientName(p.getName());
                        return res;
                    })
                    .defaultIfEmpty(res);
        }
        return Mono.just(res);
    }

    private CaseSheetResponse buildBaseResponse(CaseSheetEntity entity) {
        return CaseSheetResponse.builder()
                .uuid(entity.getUuid())
                .patientId(entity.getPatientId())
                .visitDate(entity.getVisitDate())
                .presentComplaints(entity.getPresentComplaints())
                .height(entity.getHeight())
                .weight(entity.getWeight())
                .bloodPressure(entity.getBloodPressure())
                .heartRate(entity.getHeartRate())
                .respiratoryRate(entity.getRespiratoryRate())
                .temperature(entity.getTemperature())
                .obgHistory(entity.getObgHistory())
                .appetite(entity.getAppetite())
                .sleep(entity.getSleep())
                .bowel(entity.getBowel())
                .micturition(entity.getMicturition())
                .thirst(entity.getThirst())
                .addiction(entity.getAddiction())
                .gpe(entity.getGpe())
                .systemicExamination(entity.getSystemicExamination())
                .generalDiagnosis(entity.getGeneralDiagnosis())
                .pulseLu(entity.getPulseLu())
                .pulseLi(entity.getPulseLi())
                .pulseSt(entity.getPulseSt())
                .pulseSp(entity.getPulseSp())
                .pulseTw(entity.getPulseTw())
                .pulsePc(entity.getPulsePc())
                .pulseHt(entity.getPulseHt())
                .pulseSi(entity.getPulseSi())
                .pulseLiv(entity.getPulseLiv())
                .pulseGb(entity.getPulseGb())
                .pulseUb(entity.getPulseUb())
                .pulseKid(entity.getPulseKid())
                .finalDiagnosis(entity.getFinalDiagnosis())
                .doctorSignature(entity.getDoctorSignature())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .modifiedAt(entity.getModifiedAt())
                .build();
    }
}

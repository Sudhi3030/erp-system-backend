package com.erp.system.service.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.AppointmentMapper;
import com.erp.system.payload.request.CreateAppointmentRequest;
import com.erp.system.payload.request.UpdateAppointmentRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.AppointmentEntity;
import com.erp.system.payload.enums.AppointmentStatus;
import com.erp.system.persistence.repository.AppointmentRepository;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.PatientRepository;
import com.erp.system.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentMapper appointmentMapper;

    @Override
    public Mono<ApiGetResponse> getAllAppointments(String search, int page, int size) {
        String searchParam = (search == null || search.trim().isEmpty()) ? null : "%" + search.trim() + "%";
        int limit = size;
        long offset = (long) page * size;

        return appointmentRepository.findAllBySearchAndPagination(searchParam, limit, offset)
                .collectList()
                .flatMap(appointments -> appointmentRepository.countBySearch(searchParam)
                        .map(total -> {
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(appointments);
                            apiGetResponse.setTotalElements(total);
                            apiGetResponse.setNoOfElements(appointments.size());
                            int pages = (int) Math.ceil((double) total / size);
                            apiGetResponse.setNoOfPages(pages);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getAppointmentById(UUID id) {
        return appointmentRepository.findJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.APPOINTMENT_NOT_FOUND)))
                .map(appointmentResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(appointmentResponse);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiResponse> createAppointment(CreateAppointmentRequest request) {
        return patientRepository.existsById(request.getPatientId())
                .flatMap(patientExists -> {
                    if (!patientExists) {
                        return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND));
                    }
                    return doctorRepository.existsById(request.getDoctorId());
                })
                .flatMap(doctorExists -> {
                    if (!doctorExists) {
                        return Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND));
                    }
                    AppointmentEntity appointment = appointmentMapper.toEntity(request);
                    appointment.setUuid(UUID.randomUUID());
                    appointment.setStatus(AppointmentStatus.SCHEDULED);
                    appointment.setActive(true);
                    appointment.setIsDelete(false);
                    appointment.setCreatedAt(LocalDateTime.now());
                    appointment.setModifiedAt(LocalDateTime.now());
                    return appointmentRepository.save(appointment);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateAppointment(UpdateAppointmentRequest request) {
        return appointmentRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.APPOINTMENT_NOT_FOUND)))
                .flatMap(existingAppointment -> patientRepository.existsById(request.getPatientId())
                        .flatMap(patientExists -> {
                            if (!patientExists) {
                                return Mono.error(new ResourceNotFoundException(MessageKeyConstants.PATIENT_NOT_FOUND));
                              }
                              return doctorRepository.existsById(request.getDoctorId());
                          })
                          .flatMap(doctorExists -> {
                              if (!doctorExists) {
                                  return Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND));
                              }
                              appointmentMapper.updateEntityFromRequest(request, existingAppointment);
                              existingAppointment.setModifiedAt(LocalDateTime.now());
                              return appointmentRepository.save(existingAppointment);
                          })
                  )
                  .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> completeAppointment(UUID id) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.APPOINTMENT_NOT_FOUND)))
                .flatMap(appointment -> {
                    appointment.setStatus(AppointmentStatus.COMPLETED);
                    appointment.setModifiedAt(LocalDateTime.now());
                    return appointmentRepository.save(appointment);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> cancelAppointment(UUID id, String reason) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.APPOINTMENT_NOT_FOUND)))
                .flatMap(appointment -> {
                    appointment.setStatus(AppointmentStatus.CANCELLED);
                    appointment.setCancelReason(reason);
                    appointment.setModifiedAt(LocalDateTime.now());
                    return appointmentRepository.save(appointment);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteAppointment(UUID id, String reason) {
        return appointmentRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.APPOINTMENT_NOT_FOUND)))
                .flatMap(appointment -> {
                    appointment.setIsDelete(true);
                    appointment.setActive(false);
                    appointment.setDeleteReason(reason);
                    appointment.setModifiedAt(LocalDateTime.now());
                    return appointmentRepository.save(appointment);
                })
                .thenReturn(new ApiResponse());
    }
}

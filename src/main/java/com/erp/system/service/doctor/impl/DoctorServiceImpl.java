package com.erp.system.service.doctor.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.CreateDoctorRequest;
import com.erp.system.payload.request.UpdateDoctorRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.persistence.entity.DoctorEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.DoctorRepository;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.doctor.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.erp.system.persistence.custom.repository.DoctorCustomRepository doctorCustomRepository;

    @Override
    public Mono<ApiGetResponse> getAllDoctors(String search, int page, int size) {
        return doctorCustomRepository.getDoctorList(search, page, size)
                .map(doctorResponses -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(doctorResponses.getContent());
                    apiGetResponse.setTotalElements(doctorResponses.getTotalElements());
                    apiGetResponse.setNoOfElements(doctorResponses.getNumberOfElements());
                    apiGetResponse.setNoOfPages(doctorResponses.getTotalPages());
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllDoctorsNameDropdown() {
        return doctorRepository.findAll()
                .filter(doctor -> !Boolean.TRUE.equals(doctor.getIsDelete()))
                .map(doctor -> new com.erp.system.payload.response.DoctorDropdownResponse(doctor.getUuid(),
                        doctor.getName()))
                .collectList()
                .map(list -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(list);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getDoctorById(UUID id) {
        return doctorRepository.findJoinedById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .map(doctorResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(doctorResponse);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiResponse> createDoctor(CreateDoctorRequest request) {
        return doctorRepository.existsByUserIdAndEmailOrPhone(request.getUserId(), request.getEmail(), request.getPhone())
                .flatMap(doctorExists -> {
                    if (doctorExists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.DOCTOR_ALREADY_EXISTS));
                    }
                    return userRepository.existsByEmail(request.getEmail())
                            .flatMap(exists -> {
                                if (exists) {
                                    return Mono.error(new BadRequestException(MessageKeyConstants.USER_ALREADY_EXISTS));
                                }
                                return rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse("DOCTOR")
                                        .map(role -> role.getUuid())
                                        .defaultIfEmpty(UUID.randomUUID())
                                        .flatMap(roleId -> {
                                            UserEntity user = new UserEntity();
                                            user.setName(request.getName());
                                            user.setEmail(request.getEmail());
                                            user.setPhone(request.getPhone());
                                            user.setPassword(passwordEncoder.encode("Doctor@123"));
                                            user.setRoleId(roleId);
                                            user.setPhoto(request.getPhoto());
                                            user.setActive(true);
                                            user.setCreatedAt(LocalDateTime.now());
                                            user.setUpdatedAt(LocalDateTime.now());
                                            return userRepository.save(user);
                                        });
                            });
                })
                .flatMap(savedUser -> {
                    DoctorEntity doctor = new DoctorEntity();
                    doctor.setUserId(savedUser.getId());
                    if (request.getUserId() != null) {
                        doctor.setCreatedBy(request.getUserId());
                    }
                    doctor.setName(request.getName());
                    doctor.setEmail(request.getEmail());
                    doctor.setPhone(request.getPhone());
                    doctor.setPhoto(request.getPhoto());
                    doctor.setSpeciality(request.getSpeciality());
                    doctor.setDegree(request.getDegree());
                    doctor.setExperience(request.getExperience());
                    doctor.setFees(request.getFees());
                    doctor.setSalary(request.getSalary());
                    doctor.setAddress1(request.getAddress1());
                    doctor.setAddress2(request.getAddress2());
                    doctor.setAbout(request.getAbout());
                    doctor.setAvailable(true);
                    doctor.setActive(true);
                    doctor.setIsDelete(false);
                    doctor.setCreatedAt(LocalDateTime.now());
                    doctor.setModifiedAt(LocalDateTime.now());
                    return doctorRepository.save(doctor);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateDoctor(UpdateDoctorRequest request) {
        return doctorRepository.existsByUserIdAndEmailOrPhoneExcludingUuid(request.getUserId(), request.getEmail(), request.getPhone(), request.getUuid())
                .flatMap(doctorExists -> {
                    if (doctorExists) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.DOCTOR_ALREADY_EXISTS));
                    }
                    return doctorRepository.findById(request.getUuid())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                            .flatMap(existingDoctor -> userRepository.findById(existingDoctor.getUserId())
                                    .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                                    .flatMap(existingUser -> {
                                        if (!existingUser.getEmail().equalsIgnoreCase(request.getEmail())) {
                                            return userRepository.existsByEmail(request.getEmail())
                                                    .flatMap(exists -> {
                                                        if (exists) {
                                                            return Mono.error(new BadRequestException(
                                                                    MessageKeyConstants.USER_ALREADY_EXISTS));
                                                        }
                                                        return performUserAndUpdate(existingUser, request, existingDoctor);
                                                    });
                                        }
                                        return performUserAndUpdate(existingUser, request, existingDoctor);
                                    }));
                });
    }

    private Mono<ApiResponse> performUserAndUpdate(UserEntity existingUser, UpdateDoctorRequest request,
            DoctorEntity existingDoctor) {
        existingUser.setName(request.getName());
        existingUser.setEmail(request.getEmail());
        existingUser.setPhone(request.getPhone());
        existingUser.setPhoto(request.getPhoto());
        existingUser.setUpdatedAt(LocalDateTime.now());
        if (request.getActive() != null) {
            existingUser.setActive(request.getActive());
        }

        return userRepository.save(existingUser)
                .flatMap(savedUser -> {
                    existingDoctor.setName(request.getName());
                    existingDoctor.setEmail(request.getEmail());
                    existingDoctor.setPhone(request.getPhone());
                    existingDoctor.setPhoto(request.getPhoto());
                    existingDoctor.setSpeciality(request.getSpeciality());
                    existingDoctor.setDegree(request.getDegree());
                    existingDoctor.setExperience(request.getExperience());
                    existingDoctor.setFees(request.getFees());
                    existingDoctor.setSalary(request.getSalary());
                    existingDoctor.setAddress1(request.getAddress1());
                    existingDoctor.setAddress2(request.getAddress2());
                    existingDoctor.setAbout(request.getAbout());
                    existingDoctor.setModifiedAt(LocalDateTime.now());
                    if (request.getActive() != null) {
                        existingDoctor.setActive(request.getActive());
                    }
                    if (request.getAvailable() != null) {
                        existingDoctor.setAvailable(request.getAvailable());
                    }
                    return doctorRepository.save(existingDoctor);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateStatus(UUID id, Boolean active) {
        return doctorRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(existingDoctor -> {
                    existingDoctor.setActive(active);
                    existingDoctor.setModifiedAt(LocalDateTime.now());
                    return doctorRepository.save(existingDoctor)
                            .flatMap(savedDoctor -> userRepository.findById(savedDoctor.getUserId())
                                    .flatMap(user -> {
                                        user.setActive(active);
                                        user.setUpdatedAt(LocalDateTime.now());
                                        return userRepository.save(user);
                                    }));
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteDoctor(UUID id) {
        return doctorRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(existingDoctor -> {
                    existingDoctor.setIsDelete(true);
                    existingDoctor.setActive(false);
                    existingDoctor.setModifiedAt(LocalDateTime.now());
                    return doctorRepository.save(existingDoctor)
                            .flatMap(savedDoctor -> userRepository.findById(savedDoctor.getUserId())
                                    .flatMap(user -> {
                                        user.setActive(false);
                                        user.setUpdatedAt(LocalDateTime.now());
                                        return userRepository.save(user);
                                    }));
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> updateAvailability(UUID id, Boolean available) {
        return doctorRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.DOCTOR_NOT_FOUND)))
                .flatMap(existingDoctor -> {
                    existingDoctor.setAvailable(available);
                    existingDoctor.setModifiedAt(LocalDateTime.now());
                    return doctorRepository.save(existingDoctor);
                })
                .thenReturn(new ApiResponse());
    }
}

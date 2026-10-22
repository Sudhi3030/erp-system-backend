package com.erp.system.service.user.impl;

import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.mapper.UserMapper;
import com.erp.system.payload.request.CreateUserRequest;
import com.erp.system.payload.request.UpdateUserRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.UserResponse;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.entity.UserEntity;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.UserRepository;
import com.erp.system.service.emailService.MailService;
import com.erp.system.service.user.UserService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final com.erp.system.persistence.repository.DoctorRepository doctorRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final MailService mailService;

    @Getter
    @AllArgsConstructor
    private static class RoleDetails {
        private final UUID roleId;
        private final String roleName;
    }

    private Mono<RoleDetails> resolveRole(CreateUserRequest request) {
        if (request.getRoleId() != null) {
            return rolesRepository.findById(request.getRoleId())
                    .map(roleEntity -> new RoleDetails(roleEntity.getUuid(), roleEntity.getRoleName()))
                    .defaultIfEmpty(new RoleDetails(
                            request.getRoleId(),
                            request.getRoleName() != null && !request.getRoleName().isBlank()
                                    ? request.getRoleName()
                                    : (request.getRole() != null ? request.getRole().name() : "USER")
                    ));
        } else if (request.getRoleName() != null && !request.getRoleName().isBlank()) {
            return rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse(request.getRoleName().trim())
                    .map(roleEntity -> new RoleDetails(roleEntity.getUuid(), roleEntity.getRoleName()))
                    .defaultIfEmpty(new RoleDetails(null, request.getRoleName().trim()));
        } else if (request.getRole() != null) {
            return rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse(request.getRole().name())
                    .map(roleEntity -> new RoleDetails(roleEntity.getUuid(), roleEntity.getRoleName()))
                    .defaultIfEmpty(new RoleDetails(null, request.getRole().name()));
        } else {
            return Mono.error(new BadRequestException(MessageKeyConstants.ROLE_IS_REQUIRED));
        }
    }

    @Override
    public Mono<ApiResponse> createUser(CreateUserRequest request) {
        Mono<UserEntity> userMono = userRepository.findByEmail(request.getEmail());
        if (userMono == null) {
            userMono = Mono.empty();
        }
        Mono<Boolean> existsMono = userRepository.existsByEmail(request.getEmail());
        if (existsMono == null) {
            existsMono = Mono.just(false);
        }

        return userMono
                .flatMap(existingUser -> {
                    if (Boolean.TRUE.equals(existingUser.getActive())) {
                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_ALREADY_EXISTS));
                    }
                    // User exists but is deactivated: allow re-adding / reactivating with new details
                    return resolveRole(request)
                            .flatMap(roleDetails -> {
                                existingUser.setName(request.getName());
                                existingUser.setPhone(request.getPhone());
                                if (request.getPassword() != null && !request.getPassword().isBlank()) {
                                    existingUser.setPassword(passwordEncoder.encode(request.getPassword()));
                                }
                                existingUser.setRoleId(roleDetails.getRoleId());
                                existingUser.setActive(true);
                                existingUser.setUpdatedAt(LocalDateTime.now());
                                if (request.getPhoto() != null) {
                                    existingUser.setPhoto(request.getPhoto());
                                }
                                return userRepository.save(existingUser)
                                        .flatMap(savedUser -> syncDoctorIfPresent(savedUser, roleDetails.getRoleName(), request))
                                        .flatMap(savedUser ->
                                                mailService.sendUserWelcomeEmail(
                                                        savedUser.getEmail(),
                                                        savedUser.getName(),
                                                        roleDetails.getRoleName(),
                                                        request.getPassword()
                                                )
                                                .onErrorResume(e -> {
                                                    log.error("Failed to send welcome email to {}: {}", savedUser.getEmail(), e.getMessage());
                                                    return Mono.empty();
                                                })
                                                .thenReturn(savedUser)
                                        );
                            });
                })
                .switchIfEmpty(
                        existsMono
                                .flatMap(exists -> {
                                    if (Boolean.TRUE.equals(exists)) {
                                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_ALREADY_EXISTS));
                                    }
                                    return resolveRole(request)
                                            .flatMap(roleDetails -> {
                                                UserEntity user = userMapper.toEntity(request);
                                                user.setRoleId(roleDetails.getRoleId());
                                                user.setPassword(passwordEncoder.encode(request.getPassword()));
                                                user.setActive(true);
                                                user.setCreatedAt(LocalDateTime.now());
                                                user.setUpdatedAt(LocalDateTime.now());
                                                return userRepository.save(user)
                                                        .flatMap(savedUser -> syncDoctorIfPresent(savedUser, roleDetails.getRoleName(), request))
                                                        .flatMap(savedUser ->
                                                                mailService.sendUserWelcomeEmail(
                                                                        savedUser.getEmail(),
                                                                        savedUser.getName(),
                                                                        roleDetails.getRoleName(),
                                                                        request.getPassword()
                                                                )
                                                                .onErrorResume(e -> {
                                                                    log.error("Failed to send welcome email to {}: {}", savedUser.getEmail(), e.getMessage());
                                                                    return Mono.empty();
                                                                })
                                                                .thenReturn(savedUser)
                                                        );
                                            });
                                })
                )
                .thenReturn(new ApiResponse());
    }

    private Mono<UserEntity> syncDoctorIfPresent(UserEntity user, String roleName, CreateUserRequest request) {
        if (doctorRepository == null) {
            return Mono.just(user);
        }
        Mono<com.erp.system.persistence.entity.DoctorEntity> docMono = doctorRepository.findByUserId(user.getId());
        if (docMono == null) {
            docMono = Mono.empty();
        }
        return docMono
                .flatMap(doctor -> {
                    doctor.setName(request.getName());
                    doctor.setPhone(request.getPhone());
                    doctor.setActive(true);
                    doctor.setIsDelete(false);
                    Mono<com.erp.system.persistence.entity.DoctorEntity> saveMono = doctorRepository.save(doctor);
                    return saveMono != null ? saveMono : Mono.just(doctor);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    if ("DOCTOR".equalsIgnoreCase(roleName)) {
                        com.erp.system.persistence.entity.DoctorEntity newDoc = new com.erp.system.persistence.entity.DoctorEntity();
                        newDoc.setUserId(user.getId());
                        newDoc.setName(request.getName());
                        newDoc.setEmail(request.getEmail());
                        newDoc.setPhone(request.getPhone());
                        newDoc.setActive(true);
                        newDoc.setAvailable(true);
                        newDoc.setIsDelete(false);
                        newDoc.setCreatedAt(LocalDateTime.now());
                        newDoc.setModifiedAt(LocalDateTime.now());
                        Mono<com.erp.system.persistence.entity.DoctorEntity> saveMono = doctorRepository.save(newDoc);
                        return saveMono != null ? saveMono : Mono.just(newDoc);
                    }
                    return Mono.empty();
                }))
                .defaultIfEmpty(new com.erp.system.persistence.entity.DoctorEntity())
                .thenReturn(user);
    }

    @Override
    public Mono<ApiResponse> updateUser(UpdateUserRequest request) {
        return userRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(existingUser -> {
                    if (!existingUser.getEmail().equalsIgnoreCase(request.getEmail())) {
                        return userRepository.existsByEmail(request.getEmail())
                                .flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(new BadRequestException(MessageKeyConstants.USER_ALREADY_EXISTS));
                                    }
                                    return performUpdate(existingUser, request);
                                });
                    }
                    return performUpdate(existingUser, request);
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiGetResponse> getAllUsers() {
        return userRepository.findAll()
                .flatMap(user -> {
                    UserResponse userResponse = userMapper.toResponse(user);
                    if (user.getRoleId() != null) {
                        return rolesRepository.findById(user.getRoleId())
                                .map(role -> {
                                    userResponse.setRoleName(role.getRoleName());
                                    userResponse.setRole(role.getRoleName());
                                    return userResponse;
                                })
                                .defaultIfEmpty(userResponse);
                    }
                    return Mono.just(userResponse);
                })
                .collectList()
                .map(users -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(users);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getUserById(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(user -> {
                    UserResponse userResponse = userMapper.toResponse(user);
                    if (user.getRoleId() != null) {
                        return rolesRepository.findById(user.getRoleId())
                                .map(role -> {
                                    userResponse.setRoleName(role.getRoleName());
                                    userResponse.setRole(role.getRoleName());
                                    return userResponse;
                                })
                                .defaultIfEmpty(userResponse);
                    }
                    return Mono.just(userResponse);
                })
                .map(userResponse -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(userResponse);
                    return apiGetResponse;
                });
    }

    private Mono<UserEntity> performUpdate(UserEntity existingUser, UpdateUserRequest request) {
        userMapper.updateEntityFromRequest(request, existingUser);
        
        // Helper to update doctor entity if applicable
        reactor.core.publisher.Mono<UserEntity> saveWithDoctorUpdate = userRepository.save(existingUser)
            .flatMap(savedUser -> {
                if (savedUser.getRoleId() != null) {
                    Mono<RolesEntity> rMono = rolesRepository.findById(savedUser.getRoleId());
                    if (rMono == null) {
                        return reactor.core.publisher.Mono.just(savedUser);
                    }
                    return rMono
                        .map(RolesEntity::getRoleName)
                        .defaultIfEmpty("USER")
                        .flatMap(roleName -> {
                            if ("DOCTOR".equalsIgnoreCase(roleName) && doctorRepository != null) {
                                Mono<com.erp.system.persistence.entity.DoctorEntity> dMono = doctorRepository.findByUserId(savedUser.getId());
                                if (dMono == null) {
                                    return reactor.core.publisher.Mono.just(savedUser);
                                }
                                return dMono
                                    .flatMap(doctor -> {
                                        if (request.getAddress() != null) doctor.setAddress1(request.getAddress());
                                        if (request.getSpeciality() != null) doctor.setSpeciality(request.getSpeciality());
                                        if (request.getAbout() != null) doctor.setAbout(request.getAbout());
                                        if (request.getName() != null) doctor.setName(request.getName());
                                        if (request.getPhone() != null) doctor.setPhone(request.getPhone());
                                        return doctorRepository.save(doctor);
                                    })
                                    .thenReturn(savedUser);
                            }
                            return reactor.core.publisher.Mono.just(savedUser);
                        });
                }
                return reactor.core.publisher.Mono.just(savedUser);
            });

        if (request.getRoleId() != null) {
            existingUser.setRoleId(request.getRoleId());
            existingUser.setUpdatedAt(LocalDateTime.now());
            return saveWithDoctorUpdate;
        } else if (request.getRoleName() != null && !request.getRoleName().isBlank()) {
            return rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse(request.getRoleName().trim())
                    .map(RolesEntity::getUuid)
                    .flatMap(roleId -> {
                        existingUser.setRoleId(roleId);
                        existingUser.setUpdatedAt(LocalDateTime.now());
                        return saveWithDoctorUpdate;
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        existingUser.setUpdatedAt(LocalDateTime.now());
                        return saveWithDoctorUpdate;
                    }));
        } else if (request.getRole() != null) {
            return rolesRepository.findByRoleNameIgnoreCaseAndIsDeleteFalse(request.getRole().name())
                    .map(RolesEntity::getUuid)
                    .flatMap(roleId -> {
                        existingUser.setRoleId(roleId);
                        existingUser.setUpdatedAt(LocalDateTime.now());
                        return saveWithDoctorUpdate;
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        existingUser.setUpdatedAt(LocalDateTime.now());
                        return saveWithDoctorUpdate;
                    }));
        }
        existingUser.setUpdatedAt(LocalDateTime.now());
        return saveWithDoctorUpdate;
    }

    @Override
    public Mono<ApiResponse> updateStatus(UUID id, Boolean active) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(existingUser -> {
                    existingUser.setActive(active);
                    existingUser.setUpdatedAt(LocalDateTime.now());
                    return userRepository.save(existingUser)
                            .flatMap(savedUser -> {
                                if (doctorRepository != null) {
                                    Mono<com.erp.system.persistence.entity.DoctorEntity> docMono = doctorRepository.findByUserId(savedUser.getId());
                                    if (docMono != null) {
                                        return docMono
                                                .flatMap(doc -> {
                                                    doc.setActive(active);
                                                    Mono<com.erp.system.persistence.entity.DoctorEntity> saveMono = doctorRepository.save(doc);
                                                    return saveMono != null ? saveMono : Mono.just(doc);
                                                })
                                                .defaultIfEmpty(new com.erp.system.persistence.entity.DoctorEntity())
                                                .thenReturn(savedUser);
                                    }
                                }
                                return Mono.just(savedUser);
                            });
                }).thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> deleteUser(UUID id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException(MessageKeyConstants.USER_NOT_FOUND)))
                .flatMap(userRepository::delete).thenReturn(new ApiResponse());
    }
}

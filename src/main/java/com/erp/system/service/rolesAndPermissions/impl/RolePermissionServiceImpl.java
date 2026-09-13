package com.erp.system.service.rolesAndPermissions.impl;

import com.erp.system.exception.BadRequestException;
import com.erp.system.exception.ResourceNotFoundException;
import com.erp.system.payload.request.RoleRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.payload.response.RoleResponseDto;
import com.erp.system.payload.response.ScreenResponseDto;
import com.erp.system.persistence.entity.RolePermissionMappingEntity;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.repository.PermissionsRepository;
import com.erp.system.persistence.repository.RolePermissionsMappingRepository;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.ScreenRepository;
import com.erp.system.service.rolesAndPermissions.RolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RolePermissionServiceImpl implements RolePermissionService {

    private final RolesRepository rolesRepository;
    private final ScreenRepository screenRepository;
    private final PermissionsRepository permissionsRepository;
    private final RolePermissionsMappingRepository rolePermissionsMappingRepository;

    @Override
    public Mono<ApiResponse> addRole(RoleRequest request) {
        return rolesRepository.existsByRoleNameIgnoreCaseAndIsDeleteFalse(request.getRoleName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new BadRequestException("Role already exists"));
                    }
                    RolesEntity role = new RolesEntity();
                    role.setUuid(UUID.randomUUID());
                    role.setRoleName(request.getRoleName());
                    role.setDescription(request.getDescription());
                    role.setActive(true);
                    role.setIsDelete(false);
                    role.setCreatedAt(LocalDateTime.now());
                    role.setModifiedAt(LocalDateTime.now());
                    return rolesRepository.save(role);
                })
                .flatMap(savedRole -> {
                    if (request.getPermissionIds() == null || request.getPermissionIds().isEmpty()) {
                        return Mono.just(savedRole);
                    }
                    return Flux.fromIterable(request.getPermissionIds())
                            .flatMap(permissionId -> {
                                RolePermissionMappingEntity mapping = new RolePermissionMappingEntity();
                                mapping.setUuid(UUID.randomUUID());
                                mapping.setRoleId(savedRole.getUuid());
                                mapping.setPermissionId(permissionId);
                                mapping.setActive(true);
                                mapping.setIsDelete(false);
                                mapping.setCreatedAt(LocalDateTime.now());
                                mapping.setModifiedAt(LocalDateTime.now());
                                return rolePermissionsMappingRepository.save(mapping);
                            })
                            .then(Mono.just(savedRole));
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiResponse> editRole(RoleRequest request) {
        return rolesRepository.findById(request.getUuid())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Role not found")))
                .flatMap(existingRole -> {
                    existingRole.setRoleName(request.getRoleName());
                    existingRole.setDescription(request.getDescription());
                    existingRole.setModifiedAt(LocalDateTime.now());
                    return rolesRepository.save(existingRole);
                })
                .flatMap(savedRole -> rolePermissionsMappingRepository.deleteAllByRoleId(savedRole.getUuid())
                        .then(Mono.just(savedRole))
                )
                .flatMap(savedRole -> {
                    if (request.getPermissionIds() == null || request.getPermissionIds().isEmpty()) {
                        return Mono.just(savedRole);
                    }
                    return Flux.fromIterable(request.getPermissionIds())
                            .flatMap(permissionId -> {
                                RolePermissionMappingEntity mapping = new RolePermissionMappingEntity();
                                mapping.setUuid(UUID.randomUUID());
                                mapping.setRoleId(savedRole.getUuid());
                                mapping.setPermissionId(permissionId);
                                mapping.setActive(true);
                                mapping.setIsDelete(false);
                                mapping.setCreatedAt(LocalDateTime.now());
                                mapping.setModifiedAt(LocalDateTime.now());
                                return rolePermissionsMappingRepository.save(mapping);
                            })
                            .then(Mono.just(savedRole));
                })
                .thenReturn(new ApiResponse());
    }

    @Override
    public Mono<ApiGetResponse> getRoleById(UUID roleId) {
        return rolesRepository.findById(roleId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Role not found")))
                .flatMap(role -> permissionsRepository.findAllByRoleId(role.getUuid())
                        .collectList()
                        .map(permissions -> {
                            RoleResponseDto dto = RoleResponseDto.builder()
                                    .uuid(role.getUuid())
                                    .roleName(role.getRoleName())
                                    .description(role.getDescription())
                                    .active(role.getActive())
                                    .permissions(permissions)
                                    .build();
                            ApiGetResponse apiGetResponse = new ApiGetResponse();
                            apiGetResponse.setResult(dto);
                            return apiGetResponse;
                        })
                );
    }

    @Override
    public Mono<ApiGetResponse> getAllRoles() {
        return rolesRepository.findAll()
                .filter(role -> !role.getIsDelete())
                .flatMap(role -> permissionsRepository.findAllByRoleId(role.getUuid())
                        .collectList()
                        .map(permissions -> RoleResponseDto.builder()
                                .uuid(role.getUuid())
                                .roleName(role.getRoleName())
                                .description(role.getDescription())
                                .active(role.getActive())
                                .permissions(permissions)
                                .build())
                )
                .collectList()
                .map(rolesList -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(rolesList);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getAllScreensWithPermissions() {
        return screenRepository.findAll()
                .filter(screen -> !screen.getIsDelete())
                .flatMap(screen -> permissionsRepository.findAllByScreenId(screen.getUuid())
                        .collectList()
                        .map(permissions -> ScreenResponseDto.builder()
                                .uuid(screen.getUuid())
                                .screenName(screen.getScreenName())
                                .description(screen.getDescription())
                                .permissions(permissions)
                                .build())
                )
                .collectList()
                .map(screensList -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(screensList);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPermissionsByRoleId(UUID roleId) {
        return permissionsRepository.findAllByRoleId(roleId)
                .collectList()
                .map(permissions -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(permissions);
                    return apiGetResponse;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPermissionsByUserId(UUID userId) {
        return permissionsRepository.findAllByUserId(userId)
                .collectList()
                .map(permissions -> {
                    ApiGetResponse apiGetResponse = new ApiGetResponse();
                    apiGetResponse.setResult(permissions);
                    return apiGetResponse;
                });
    }
}

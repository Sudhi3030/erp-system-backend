package com.erp.system.service.rolesAndPermissions;

import com.erp.system.payload.request.RoleRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RolePermissionService {

    Mono<ApiResponse> addRole(RoleRequest request);

    Mono<ApiResponse> editRole(RoleRequest request);

    Mono<ApiGetResponse> getRoleById(UUID roleId);

    Mono<ApiGetResponse> getAllRoles();

    Mono<ApiGetResponse> getAllScreensWithPermissions();

    Mono<ApiGetResponse> getPermissionsByRoleId(UUID roleId);

    Mono<ApiGetResponse> getPermissionsByUserId(UUID userId);
}

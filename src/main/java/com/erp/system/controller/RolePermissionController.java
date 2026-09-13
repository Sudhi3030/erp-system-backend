package com.erp.system.controller;

import com.erp.system.common.util.CommonUtils;
import com.erp.system.constants.MessageKeyConstants;
import com.erp.system.payload.request.RoleRequest;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.ApiResponse;
import com.erp.system.service.rolesAndPermissions.RolePermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;
    private final MessageSource messageSource;

    @PostMapping("/roles/create")
    public Mono<ResponseEntity<ApiResponse>> createRole(@Valid @RequestBody RoleRequest request) {
        return rolePermissionService.addRole(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @PutMapping("/roles/update")
    public Mono<ResponseEntity<ApiResponse>> updateRole(@Valid @RequestBody RoleRequest request) {
        return rolePermissionService.editRole(request)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/roles/{id}")
    public Mono<ResponseEntity<ApiGetResponse>> getRoleById(@PathVariable UUID id) {
        return rolePermissionService.getRoleById(id)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/roles/all")
    public Mono<ResponseEntity<ApiGetResponse>> getAllRoles() {
        return rolePermissionService.getAllRoles()
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/screens/all-with-permissions")
    public Mono<ResponseEntity<ApiGetResponse>> getAllScreensWithPermissions() {
        return rolePermissionService.getAllScreensWithPermissions()
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/permissions/role/{roleId}")
    public Mono<ResponseEntity<ApiGetResponse>> getPermissionsByRoleId(@PathVariable UUID roleId) {
        return rolePermissionService.getPermissionsByRoleId(roleId)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }

    @GetMapping("/permissions/user/{userId}")
    public Mono<ResponseEntity<ApiGetResponse>> getPermissionsByUserId(@PathVariable UUID userId) {
        return rolePermissionService.getPermissionsByUserId(userId)
                .flatMap(response -> Mono.just(CommonUtils.buildSuccessResponse(MessageKeyConstants.SUCCESS, messageSource, HttpStatus.OK, response)))
                .map(response -> ResponseEntity.status(HttpStatus.OK).body(response));
    }
}

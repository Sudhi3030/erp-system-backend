package com.erp.system.service.impl;

import com.erp.system.payload.request.RoleRequest;
import com.erp.system.payload.response.RoleResponseDto;
import com.erp.system.payload.response.ScreenResponseDto;
import com.erp.system.persistence.entity.PermissionsEntity;
import com.erp.system.persistence.entity.RolePermissionMappingEntity;
import com.erp.system.persistence.entity.RolesEntity;
import com.erp.system.persistence.entity.ScreensEntity;
import com.erp.system.persistence.repository.PermissionsRepository;
import com.erp.system.persistence.repository.RolePermissionsMappingRepository;
import com.erp.system.persistence.repository.RolesRepository;
import com.erp.system.persistence.repository.ScreenRepository;
import com.erp.system.service.RolePermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@SpringBootTest
class RolePermissionServiceImplTest {

    @Autowired
    private RolePermissionService rolePermissionService;

    @MockBean
    private RolesRepository rolesRepository;

    @MockBean
    private ScreenRepository screenRepository;

    @MockBean
    private PermissionsRepository permissionsRepository;

    @MockBean
    private RolePermissionsMappingRepository rolePermissionsMappingRepository;

    private RolesEntity rolesEntity;
    private ScreensEntity screensEntity;
    private PermissionsEntity permissionsEntity;
    private RolePermissionMappingEntity rolePermissionMappingEntity;

    private UUID roleId;
    private UUID screenId;
    private UUID permissionId;
    private UUID mappingId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        roleId = UUID.randomUUID();
        screenId = UUID.randomUUID();
        permissionId = UUID.randomUUID();
        mappingId = UUID.randomUUID();
        userId = UUID.randomUUID();

        rolesEntity = new RolesEntity();
        rolesEntity.setUuid(roleId);
        rolesEntity.setRoleName("MANAGER");
        rolesEntity.setDescription("Manager role");
        rolesEntity.setActive(true);
        rolesEntity.setIsDelete(false);

        screensEntity = new ScreensEntity();
        screensEntity.setUuid(screenId);
        screensEntity.setScreenName("Dashboard");
        screensEntity.setDescription("Dashboard Screen");
        screensEntity.setActive(true);
        screensEntity.setIsDelete(false);

        permissionsEntity = new PermissionsEntity();
        permissionsEntity.setUuid(permissionId);
        permissionsEntity.setPermissionName("View Dashboard");
        permissionsEntity.setScreenId(screenId);
        permissionsEntity.setDescription("Permission to view dashboard");
        permissionsEntity.setRoleId(roleId);
        permissionsEntity.setActive(true);
        permissionsEntity.setIsDelete(false);

        rolePermissionMappingEntity = new RolePermissionMappingEntity();
        rolePermissionMappingEntity.setUuid(mappingId);
        rolePermissionMappingEntity.setRoleId(roleId);
        rolePermissionMappingEntity.setPermissionId(permissionId);
        rolePermissionMappingEntity.setActive(true);
        rolePermissionMappingEntity.setIsDelete(false);
    }

    @Test
    void testAddRole_Success() {
        Mockito.when(rolesRepository.existsByRoleNameIgnoreCaseAndIsDeleteFalse("MANAGER"))
                .thenReturn(Mono.just(false));

        Mockito.when(rolesRepository.save(any(RolesEntity.class)))
                .thenReturn(Mono.just(rolesEntity));

        Mockito.when(rolePermissionsMappingRepository.save(any(RolePermissionMappingEntity.class)))
                .thenReturn(Mono.just(rolePermissionMappingEntity));

        RoleRequest request = RoleRequest.builder()
                .roleName("MANAGER")
                .description("Manager role")
                .permissionIds(Collections.singletonList(permissionId))
                .build();

        StepVerifier.create(rolePermissionService.addRole(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testEditRole_Success() {
        Mockito.when(rolesRepository.findById(roleId))
                .thenReturn(Mono.just(rolesEntity));

        Mockito.when(rolesRepository.save(any(RolesEntity.class)))
                .thenReturn(Mono.just(rolesEntity));

        Mockito.when(rolePermissionsMappingRepository.deleteAllByRoleId(roleId))
                .thenReturn(Mono.empty());

        Mockito.when(rolePermissionsMappingRepository.save(any(RolePermissionMappingEntity.class)))
                .thenReturn(Mono.just(rolePermissionMappingEntity));

        RoleRequest request = RoleRequest.builder()
                .uuid(roleId)
                .roleName("MANAGER UPDATED")
                .description("Updated manager description")
                .permissionIds(Collections.singletonList(permissionId))
                .build();

        StepVerifier.create(rolePermissionService.editRole(request))
                .assertNext(response -> {
                    assertNotNull(response);
                })
                .verifyComplete();
    }

    @Test
    void testGetRoleById_Success() {
        Mockito.when(rolesRepository.findById(roleId))
                .thenReturn(Mono.just(rolesEntity));

        Mockito.when(permissionsRepository.findAllByRoleId(roleId))
                .thenReturn(Flux.just(permissionsEntity));

        StepVerifier.create(rolePermissionService.getRoleById(roleId))
                .assertNext(response -> {
                    assertNotNull(response);
                    RoleResponseDto dto = (RoleResponseDto) response.getResult();
                    assertEquals("MANAGER", dto.getRoleName());
                    assertEquals(1, dto.getPermissions().size());
                })
                .verifyComplete();
    }

    @Test
    void testGetAllRoles() {
        Mockito.when(rolesRepository.findAll())
                .thenReturn(Flux.just(rolesEntity));

        Mockito.when(permissionsRepository.findAllByRoleId(roleId))
                .thenReturn(Flux.just(permissionsEntity));

        StepVerifier.create(rolePermissionService.getAllRoles())
                .assertNext(response -> {
                    assertNotNull(response);
                    List<RoleResponseDto> list = (List<RoleResponseDto>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("MANAGER", list.get(0).getRoleName());
                })
                .verifyComplete();
    }

    @Test
    void testGetAllScreensWithPermissions() {
        Mockito.when(screenRepository.findAll())
                .thenReturn(Flux.just(screensEntity));

        Mockito.when(permissionsRepository.findAllByScreenId(screenId))
                .thenReturn(Flux.just(permissionsEntity));

        StepVerifier.create(rolePermissionService.getAllScreensWithPermissions())
                .assertNext(response -> {
                    assertNotNull(response);
                    List<ScreenResponseDto> list = (List<ScreenResponseDto>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("Dashboard", list.get(0).getScreenName());
                    assertEquals(1, list.get(0).getPermissions().size());
                })
                .verifyComplete();
    }

    @Test
    void testGetPermissionsByRoleId() {
        Mockito.when(permissionsRepository.findAllByRoleId(roleId))
                .thenReturn(Flux.just(permissionsEntity));

        StepVerifier.create(rolePermissionService.getPermissionsByRoleId(roleId))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<PermissionsEntity> list = (List<PermissionsEntity>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("View Dashboard", list.get(0).getPermissionName());
                })
                .verifyComplete();
    }

    @Test
    void testGetPermissionsByUserId() {
        Mockito.when(permissionsRepository.findAllByUserId(userId))
                .thenReturn(Flux.just(permissionsEntity));

        StepVerifier.create(rolePermissionService.getPermissionsByUserId(userId))
                .assertNext(response -> {
                    assertNotNull(response);
                    List<PermissionsEntity> list = (List<PermissionsEntity>) response.getResult();
                    assertEquals(1, list.size());
                    assertEquals("View Dashboard", list.get(0).getPermissionName());
                })
                .verifyComplete();
    }
}

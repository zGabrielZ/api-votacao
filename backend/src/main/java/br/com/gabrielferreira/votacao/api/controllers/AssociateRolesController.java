package br.com.gabrielferreira.votacao.api.controllers;

import br.com.gabrielferreira.votacao.api.dtos.output.RoleOutputDTO;
import br.com.gabrielferreira.votacao.api.dtos.output.page.PageResponse;
import br.com.gabrielferreira.votacao.api.mappers.role.output.RoleOutputMapper;
import br.com.gabrielferreira.votacao.core.utils.PageTranslate;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.services.AssociateService;
import br.com.gabrielferreira.votacao.domain.services.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Associates Roles", description = "Associate role management endpoints")
@RestController
@RequestMapping("/v1/associates/{associateId}/roles")
@RequiredArgsConstructor
public class AssociateRolesController {

    private final AssociateService associateService;
    private final RoleService roleService;
    private final RoleOutputMapper roleOutputMapper;

    @Operation(summary = "Get roles for an associate with optional filters")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Associate roles found successfully")
    })
    @GetMapping
    public ResponseEntity<PageResponse<RoleOutputDTO>> findRolesByAssociateId(
            @PathVariable UUID associateId,
            @RequestParam(required = false) UUID id,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String authority,
            @ParameterObject @PageableDefault(size = 5, sort = "description", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        associateService.findById(associateId);
        pageable = PageTranslate.toPageable(pageable, PageTranslate.getRolePageableFieldsMapping());
        Page<RoleEntity> roles = roleService.findRolesByAssociateId(associateId, id, description, authority, pageable);

        PageResponse<RoleOutputDTO> pageResponse = roleOutputMapper.toPageDto(roles);
        return ResponseEntity.ok(pageResponse);
    }

    @Operation(summary = "Get a role assigned to an associate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Associate role found successfully")
    })
    @GetMapping("/{roleId}")
    public ResponseEntity<RoleOutputDTO> findRoleByAssociateId(
            @PathVariable UUID associateId,
            @PathVariable UUID roleId
    ) {
        RoleEntity role = associateService.findRole(associateId, roleId);
        return ResponseEntity.ok(roleOutputMapper.toRoleOutputDTO(role));
    }

    @Operation(summary = "Add a role to an associate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role added successfully")
    })
    @PutMapping("/{roleId}")
    public ResponseEntity<Void> addRole(
            @PathVariable UUID associateId,
            @PathVariable UUID roleId
    ) {
        associateService.addRole(associateId, roleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove a role from an associate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role removed successfully")
    })
    @DeleteMapping("/{roleId}")
    public ResponseEntity<Void> removeRole(
            @PathVariable UUID associateId,
            @PathVariable UUID roleId
    ) {
        associateService.removeRole(associateId, roleId);
        return ResponseEntity.noContent().build();
    }
}

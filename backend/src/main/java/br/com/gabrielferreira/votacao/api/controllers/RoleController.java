package br.com.gabrielferreira.votacao.api.controllers;

import br.com.gabrielferreira.votacao.api.dtos.output.RoleOutputDTO;
import br.com.gabrielferreira.votacao.api.mappers.role.output.RoleOutputMapper;
import br.com.gabrielferreira.votacao.domain.services.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Roles", description = "Role lookup endpoints")
@RestController
@RequestMapping("/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final RoleOutputMapper roleOutputMapper;

    @Operation(summary = "List all roles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Roles retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<RoleOutputDTO>> findAll() {
        List<RoleOutputDTO> roles = roleOutputMapper.toRoleOutputDTOList(roleService.findAll());
        return ResponseEntity.ok(roles);
    }

    @Operation(summary = "Get role by external ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role found successfully")
    })
    @GetMapping("/{roleId}")
    public ResponseEntity<RoleOutputDTO> findById(
            @Parameter(
                    description = "Role external identifier",
                    example = "123e4567-e89b-12d3-a456-426614174000",
                    required = true
            )
            @PathVariable UUID roleId
    ) {
        RoleOutputDTO role = roleOutputMapper.toRoleOutputDTO(roleService.findById(roleId));
        return ResponseEntity.ok(role);
    }
}

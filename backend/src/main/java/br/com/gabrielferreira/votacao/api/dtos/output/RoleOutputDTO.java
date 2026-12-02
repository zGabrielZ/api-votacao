package br.com.gabrielferreira.votacao.api.dtos.output;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.io.Serializable;
import java.util.UUID;

@Builder
public record RoleOutputDTO(
        @Schema(
                description = "Role external ID",
                example = "123e4567-e89b-12d3-a456-426614174000"
        )
        UUID id,

        @Schema(
                description = "Role description",
                example = "Associate"
        )
        String description,

        @Schema(
                description = "Role authority",
                example = "ROLE_ASSOCIATE"
        )
        String authority
) implements Serializable {
}

package br.com.gabrielferreira.votacao.api.mappers.role.output;

import br.com.gabrielferreira.votacao.api.dtos.output.RoleOutputDTO;
import br.com.gabrielferreira.votacao.api.dtos.output.page.PageResponse;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleOutputMapper {

    RoleOutputMapper INSTANCE = Mappers.getMapper(RoleOutputMapper.class);

    @Mapping(source = "idExternalUuid", target = "id")
    RoleOutputDTO toRoleOutputDTO(RoleEntity roleEntity);

    List<RoleOutputDTO> toRoleOutputDTOList(List<RoleEntity> roleEntities);

    default PageResponse<RoleOutputDTO> toPageDto(Page<RoleEntity> page) {
        if (CollectionUtils.isEmpty(page.getContent())) {
            return PageResponse.<RoleOutputDTO>builder()
                    .content(Collections.emptyList())
                    .number((long) page.getNumber())
                    .size((long) page.getSize())
                    .totalElements(page.getTotalElements())
                    .totalPages((long) page.getTotalPages())
                    .build();
        }

        List<RoleOutputDTO> content = page.getContent().stream()
                .map(this::toRoleOutputDTO)
                .toList();

        return PageResponse.<RoleOutputDTO>builder()
                .content(content)
                .size((long) page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages((long) page.getTotalPages())
                .number((long) page.getNumber())
                .build();
    }
}

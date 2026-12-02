package br.com.gabrielferreira.votacao.api.mappers.role.output;

import br.com.gabrielferreira.votacao.api.dtos.output.RoleOutputDTO;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoleOutputMapper {

    RoleOutputMapper INSTANCE = Mappers.getMapper(RoleOutputMapper.class);

    @Mapping(source = "idExternalUuid", target = "id")
    RoleOutputDTO toRoleOutputDTO(RoleEntity roleEntity);

    List<RoleOutputDTO> toRoleOutputDTOList(List<RoleEntity> roleEntities);
}

package br.com.gabrielferreira.votacao.domain.repositories.filter.role;

import lombok.Builder;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Builder
public record RoleFilter(
        UUID associateId,
        UUID roleId,
        String description,
        String authority
) implements Serializable {

    public boolean hasAssociateId() {
        return Objects.nonNull(this.associateId);
    }

    public boolean hasRoleId() {
        return Objects.nonNull(this.roleId);
    }

    public boolean hasDescription() {
        return StringUtils.isNotBlank(this.description);
    }

    public boolean hasAuthority() {
        return StringUtils.isNotBlank(this.authority);
    }
}

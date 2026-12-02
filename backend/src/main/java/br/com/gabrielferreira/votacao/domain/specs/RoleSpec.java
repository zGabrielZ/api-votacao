package br.com.gabrielferreira.votacao.domain.specs;

import br.com.gabrielferreira.votacao.domain.entities.AssociateEntity;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.repositories.filter.role.RoleFilter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RoleSpec implements Specification<RoleEntity> {

    @Serial
    private static final long serialVersionUID = 1L;

    private final RoleFilter roleFilter;

    @Override
    public Predicate toPredicate(
            @NonNull Root<RoleEntity> root,
            @NonNull CriteriaQuery<?> query,
            @NonNull CriteriaBuilder criteriaBuilder
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (roleFilter.hasAssociateId()) {
            Subquery<Long> associateSubquery = query.subquery(Long.class);
            Root<AssociateEntity> associateRoot = associateSubquery.from(AssociateEntity.class);
            Join<AssociateEntity, RoleEntity> associateRole = associateRoot.join("roles");
            associateSubquery.select(associateRoot.get("id"));
            associateSubquery.where(
                    criteriaBuilder.equal(associateRoot.get("idExternalUuid"), roleFilter.associateId()),
                    criteriaBuilder.equal(associateRole.get("id"), root.get("id"))
            );
            predicates.add(criteriaBuilder.exists(associateSubquery));
        }

        if (roleFilter.hasRoleId()) {
            predicates.add(criteriaBuilder.equal(root.get("idExternalUuid"), roleFilter.roleId()));
        }

        if (roleFilter.hasDescription()) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("description")),
                    "%" + roleFilter.description().toLowerCase() + "%"
            ));
        }

        if (roleFilter.hasAuthority()) {
            predicates.add(criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("authority")),
                    "%" + roleFilter.authority().toLowerCase() + "%"
            ));
        }

        if (predicates.isEmpty()) {
            return criteriaBuilder.conjunction();
        }

        return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
    }
}

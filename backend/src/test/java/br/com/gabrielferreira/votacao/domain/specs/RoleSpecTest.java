package br.com.gabrielferreira.votacao.domain.specs;

import br.com.gabrielferreira.votacao.domain.entities.AssociateEntity;
import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.repositories.filter.role.RoleFilter;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Unit tests for RoleSpec")
@ExtendWith(MockitoExtension.class)
class RoleSpecTest {

    @Mock
    private Root<RoleEntity> root;

    @Mock
    private CriteriaQuery<?> query;

    @Mock
    private CriteriaBuilder criteriaBuilder;

    @Captor
    private ArgumentCaptor<Predicate[]> predicatesCaptor;

    private Predicate mockPredicate;

    @BeforeEach
    void setUp() {
        mockPredicate = mock(Predicate.class);
    }

    @Test
    void givenEmptyFilterWhenToPredicateThenReturnConjunction() {
        RoleSpec spec = new RoleSpec(RoleFilter.builder().build());
        when(criteriaBuilder.conjunction()).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(criteriaBuilder).conjunction();
    }

    @Test
    void givenAssociateIdFilterWhenToPredicateThenCreateExistsPredicate() {
        UUID associateId = UUID.randomUUID();
        RoleSpec spec = new RoleSpec(RoleFilter.builder()
                .associateId(associateId)
                .build());

        @SuppressWarnings("unchecked")
        Subquery<Long> subquery = mock(Subquery.class);
        @SuppressWarnings("unchecked")
        Root<AssociateEntity> associateRoot = mock(Root.class);
        @SuppressWarnings("unchecked")
        Join<AssociateEntity, RoleEntity> associateRole = mock(Join.class);
        @SuppressWarnings("unchecked")
        Path<Long> associateDatabaseId = mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<UUID> associateExternalId = mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<Long> roleDatabaseId = mock(Path.class);

        when(query.subquery(Long.class)).thenReturn(subquery);
        when(subquery.from(AssociateEntity.class)).thenReturn(associateRoot);
        doReturn(associateRole).when(associateRoot).join("roles");
        doReturn(associateDatabaseId).when(associateRoot).get("id");
        doReturn(associateExternalId).when(associateRoot).get("idExternalUuid");
        doReturn(roleDatabaseId).when(associateRole).get("id");
        doReturn(roleDatabaseId).when(root).get("id");
        when(criteriaBuilder.equal(associateExternalId, associateId)).thenReturn(mockPredicate);
        when(criteriaBuilder.equal(roleDatabaseId, roleDatabaseId)).thenReturn(mockPredicate);
        when(criteriaBuilder.exists(subquery)).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(subquery).select(associateDatabaseId);
        verify(subquery).where(mockPredicate, mockPredicate);
        verify(criteriaBuilder).exists(subquery);
    }

    @Test
    void givenRoleIdFilterWhenToPredicateThenCreateEqualPredicate() {
        UUID roleId = UUID.randomUUID();
        RoleSpec spec = new RoleSpec(RoleFilter.builder()
                .roleId(roleId)
                .build());

        @SuppressWarnings("unchecked")
        Path<UUID> path = mock(Path.class);
        doReturn(path).when(root).get("idExternalUuid");
        when(criteriaBuilder.equal(path, roleId)).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(root).get("idExternalUuid");
        verify(criteriaBuilder).equal(path, roleId);
    }

    @Test
    void givenDescriptionFilterWhenToPredicateThenCreateCaseInsensitiveLikePredicate() {
        RoleSpec spec = new RoleSpec(RoleFilter.builder()
                .description("Associate")
                .build());

        @SuppressWarnings("unchecked")
        Path<String> path = mock(Path.class);
        @SuppressWarnings("unchecked")
        Expression<String> lowerExpression = mock(Expression.class);
        doReturn(path).when(root).get("description");
        when(criteriaBuilder.lower(path)).thenReturn(lowerExpression);
        when(criteriaBuilder.like(lowerExpression, "%associate%")).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(criteriaBuilder).like(lowerExpression, "%associate%");
    }

    @Test
    void givenAuthorityFilterWhenToPredicateThenCreateCaseInsensitiveLikePredicate() {
        RoleSpec spec = new RoleSpec(RoleFilter.builder()
                .authority("ROLE_ASSOCIATE")
                .build());

        @SuppressWarnings("unchecked")
        Path<String> path = mock(Path.class);
        @SuppressWarnings("unchecked")
        Expression<String> lowerExpression = mock(Expression.class);
        doReturn(path).when(root).get("authority");
        when(criteriaBuilder.lower(path)).thenReturn(lowerExpression);
        when(criteriaBuilder.like(lowerExpression, "%role_associate%")).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(criteriaBuilder).like(lowerExpression, "%role_associate%");
    }

    @Test
    void givenMultipleFiltersWhenToPredicateThenCombineWithAnd() {
        UUID roleId = UUID.randomUUID();
        RoleSpec spec = new RoleSpec(RoleFilter.builder()
                .roleId(roleId)
                .description("Associate")
                .authority("ROLE_ASSOCIATE")
                .build());

        @SuppressWarnings("unchecked")
        Path<UUID> roleIdPath = mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> descriptionPath = mock(Path.class);
        @SuppressWarnings("unchecked")
        Path<String> authorityPath = mock(Path.class);
        @SuppressWarnings("unchecked")
        Expression<String> lowerDescriptionExpression = mock(Expression.class);
        @SuppressWarnings("unchecked")
        Expression<String> lowerAuthorityExpression = mock(Expression.class);
        doReturn(roleIdPath).when(root).get("idExternalUuid");
        doReturn(descriptionPath).when(root).get("description");
        doReturn(authorityPath).when(root).get("authority");
        when(criteriaBuilder.equal(roleIdPath, roleId)).thenReturn(mockPredicate);
        when(criteriaBuilder.lower(descriptionPath)).thenReturn(lowerDescriptionExpression);
        when(criteriaBuilder.like(lowerDescriptionExpression, "%associate%")).thenReturn(mockPredicate);
        when(criteriaBuilder.lower(authorityPath)).thenReturn(lowerAuthorityExpression);
        when(criteriaBuilder.like(lowerAuthorityExpression, "%role_associate%")).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
        verify(criteriaBuilder).and(predicatesCaptor.capture());
        assertEquals(3, predicatesCaptor.getValue().length);
    }
}

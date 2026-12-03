package br.com.gabrielferreira.votacao.api.controllers;

import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Integration tests for AssociateRolesController")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AssociateRolesControllerIntegrationTest {

    private static final String URL = "/v1/associates";
    private static final UUID ASSOCIATE_ID = UUID.fromString("275cbc94-7342-4770-9c20-874b50ca3ac5");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RoleRepository roleRepository;

    private UUID associateRoleId;

    private UUID adminRoleId;

    @BeforeEach
    void setUp() {
        associateRoleId = roleRepository.findByAuthority("ROLE_ASSOCIATE").orElseThrow().getIdExternalUuid();
        adminRoleId = roleRepository.findByAuthority("ROLE_ADMIN").orElseThrow().getIdExternalUuid();
    }

    @Test
    @Order(1)
    @SneakyThrows
    void givenAssociateRoleIsAssignedWhenGetRoleThenReturnRole() {
        String path = rolePath(associateRoleId);
        mockMvc.perform(put(path)).andExpect(status().isNoContent());

        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(associateRoleId.toString()))
                .andExpect(jsonPath("$.description").value("Associate"))
                .andExpect(jsonPath("$.authority").value("ROLE_ASSOCIATE"));
    }

    @Test
    @Order(2)
    @SneakyThrows
    void givenRoleIsNotAssignedWhenGetRoleThenReturnNotFound() {
        mockMvc.perform(get(rolePath(adminRoleId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Role not found with ID: " + adminRoleId));
    }

    @Test
    @Order(3)
    @SneakyThrows
    void givenAssociateWithRolesWhenGetRolesThenReturnPagedAndFilteredRoles() {
        mockMvc.perform(put(rolePath(associateRoleId))).andExpect(status().isNoContent());

        mockMvc.perform(get(URL + "/" + ASSOCIATE_ID + "/roles")
                        .param("id", associateRoleId.toString())
                        .param("description", "associate")
                        .param("authority", "associate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].authority").value("ROLE_ASSOCIATE"))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @Order(4)
    @SneakyThrows
    void givenRoleIsNotAssignedWhenPutAssociateRoleThenReturnNoContentAndAddOnlyOnce() {
        String path = rolePath(adminRoleId);

        mockMvc.perform(put(path)).andExpect(status().isNoContent());
        mockMvc.perform(put(path)).andExpect(status().isNoContent());

        assertEquals(1, roleCount(adminRoleId));
    }

    @Test
    @Order(5)
    @SneakyThrows
    void givenRoleAssignedWhenDeleteAssociateRoleThenReturnNoContentAndRemoveIdempotently() {
        mockMvc.perform(put(rolePath(associateRoleId))).andExpect(status().isNoContent());
        String path = rolePath(adminRoleId);
        mockMvc.perform(put(path)).andExpect(status().isNoContent());

        mockMvc.perform(delete(path)).andExpect(status().isNoContent());
        mockMvc.perform(delete(path)).andExpect(status().isNoContent());

        assertEquals(0, roleCount(adminRoleId));
    }

    @Test
    @Order(6)
    @SneakyThrows
    void givenAssociateHasOnlyOneRoleWhenDeleteAssociateRoleThenReturnBadRequest() {
        mockMvc.perform(put(rolePath(associateRoleId))).andExpect(status().isNoContent());

        mockMvc.perform(delete(rolePath(associateRoleId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"))
                .andExpect(jsonPath("$.detail").value("Associate must have at least one role"));

        assertEquals(1, roleCount(associateRoleId));
    }

    private String rolePath(UUID roleId) {
        return URL + "/" + ASSOCIATE_ID + "/roles/" + roleId;
    }

    private Integer roleCount(UUID roleId) {
        return jdbcTemplate.queryForObject("""
                select count(*)
                from TB_ASSOCIATE_ROLE ar
                join TB_ASSOCIATE a on a.ID = ar.ASSOCIATE_ID
                join TB_ROLE r on r.ID = ar.ROLE_ID
                where a.ID_EXTERNAL_UUID = ? and r.ID_EXTERNAL_UUID = ?
                """, Integer.class, ASSOCIATE_ID, roleId);
    }
}

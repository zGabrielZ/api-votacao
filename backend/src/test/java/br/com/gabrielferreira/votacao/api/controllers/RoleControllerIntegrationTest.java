package br.com.gabrielferreira.votacao.api.controllers;

import br.com.gabrielferreira.votacao.domain.entities.RoleEntity;
import br.com.gabrielferreira.votacao.domain.repositories.RoleRepository;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Integration tests for RoleController")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RoleControllerIntegrationTest {

    private static final String URL = "/v1/roles";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    private RoleEntity associateRole;

    @BeforeEach
    void setUp() {
        associateRole = roleRepository.findByAuthority("ROLE_ASSOCIATE")
                .orElseGet(() -> roleRepository.save(RoleEntity.builder()
                        .description("Associate")
                        .authority("ROLE_ASSOCIATE")
                        .build()));
        roleRepository.findByAuthority("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(RoleEntity.builder()
                        .description("Administrator")
                        .authority("ROLE_ADMIN")
                        .build()));
    }

    @Test
    @SneakyThrows
    void whenGetRolesThenReturnUnpagedRoleList() {
        mockMvc.perform(get(URL)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[*].authority", hasItem("ROLE_ADMIN")))
                .andExpect(jsonPath("$[*].authority", hasItem("ROLE_ASSOCIATE")))
                .andExpect(jsonPath("$[*].id", notNullValue()));
    }

    @Test
    @SneakyThrows
    void givenRoleExistsWhenGetRoleByExternalIdThenReturnRole() {
        mockMvc.perform(get(URL + "/" + associateRole.getIdExternalUuid())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(associateRole.getIdExternalUuid().toString()))
                .andExpect(jsonPath("$.description").value("Associate"))
                .andExpect(jsonPath("$.authority").value("ROLE_ASSOCIATE"));
    }

    @Test
    @SneakyThrows
    void givenRoleDoesNotExistWhenGetRoleByExternalIdThenReturnNotFound() {
        UUID unknownRoleId = UUID.fromString("00000000-0000-4000-8000-000000000000");

        mockMvc.perform(get(URL + "/" + unknownRoleId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}

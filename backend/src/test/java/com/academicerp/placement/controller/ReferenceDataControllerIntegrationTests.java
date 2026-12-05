
package com.academicerp.placement.controller;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.context.annotation.Import;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.context.support.WithAnonymousUser;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(ControllerTestSecurityConfig.class)
@WithMockUser(roles = {"USER"})
class ReferenceDataControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;


    // TEST 1

    @Test
    void shouldRetrieveAllDomains()
            throws Exception {

        mockMvc.perform(
                        get("/api/domains")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(4)))

                .andExpect(jsonPath("$[*].domainId",
                        containsInAnyOrder(1, 2, 3, 4)));
    }


    // TEST 2

    @Test
    void shouldRetrieveAllSpecialisations()
            throws Exception {

        mockMvc.perform(
                        get("/api/specialisations")
                )

                .andExpect(status().isOk())

                .andExpect(jsonPath("$", hasSize(3)))

                .andExpect(jsonPath("$[*].name",
                        hasItem("Theory & Systems")));
    }


    // TEST 3

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void shouldAllowAdminToRetrieveReferenceData()
            throws Exception {

        mockMvc.perform(
                        get("/api/domains")
                )

                .andExpect(status().isOk());
    }


    // TEST 4

    @Test
    @WithAnonymousUser
    void shouldRejectUnauthenticatedReferenceDataRequest()
            throws Exception {

        mockMvc.perform(
                        get("/api/domains")
                )

                .andExpect(status().isUnauthorized());
    }

}

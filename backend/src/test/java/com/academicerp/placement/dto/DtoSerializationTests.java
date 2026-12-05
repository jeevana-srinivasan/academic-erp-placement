
package com.academicerp.placement.dto;

import com.academicerp.placement.dto.request.*;
import com.academicerp.placement.dto.response.*;
import com.academicerp.placement.enums.ApplicationStatusFilter;
import com.academicerp.placement.enums.Role;
import org.springframework.test.context.ActiveProfiles;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DtoSerializationTests {

    @Autowired
    private JsonMapper jsonMapper;


    // TEST 1
    @Test
    void shouldDeserializeSelectionRequest() {

        String json = """
                {
                    "studentId": 1,
                    "comments": "Selected after review"
                }
                """;

        SelectStudentRequest request =
                jsonMapper.readValue(
                        json,
                        SelectStudentRequest.class
                );

        assertEquals(
                1L,
                request.getStudentId()
        );

        assertEquals(
                "Selected after review",
                request.getComments()
        );
    }


    // TEST 2
    @Test
    void shouldDeserializeExplicitFalseAccessStatus() {

        String json = """
                {
                    "enabled": false
                }
                """;

        UpdateEmployeeAccessRequest request =
                jsonMapper.readValue(
                        json,
                        UpdateEmployeeAccessRequest.class
                );

        assertEquals(
                Boolean.FALSE,
                request.getEnabled()
        );
    }


    // TEST 3
    @Test
    void shouldSerializePlacementStudentResponse() {

        PlacementStudentResponse response =
                PlacementStudentResponse.builder()

                        .studentId(1L)

                        .rollNumber("DEMO001")

                        .fullName("Ananya Rao")

                        .cgpa(new BigDecimal("9.20"))

                        .eligible(true)

                        .applicationStatus(
                                ApplicationStatusFilter.APPLIED
                        )

                        .placed(false)

                        .selectable(true)

                        .build();

        String json =
                jsonMapper.writeValueAsString(response);

        JsonNode tree =
                jsonMapper.readTree(json);

        assertEquals(
                "Ananya Rao",
                tree.get("fullName").asText()
        );

        assertTrue(
                tree.get("eligible").asBoolean()
        );

        assertTrue(
                tree.get("selectable").asBoolean()
        );

        assertEquals(
                "APPLIED",
                tree.get("applicationStatus").asText()
        );

        assertTrue(
                tree.get("eligibilityReasons").isArray()
        );

        assertEquals(
                0,
                tree.get("eligibilityReasons").size()
        );
    }


    // TEST 4
    @Test
    void shouldNotExposeInternalEmployeeFields() {

        EmployeeResponse response =
                EmployeeResponse.builder()

                        .employeeId(2L)

                        .fullName("Outreach Employee")

                        .email("outreach@example.com")

                        .departmentName("Outreach")

                        .role(Role.USER)

                        .accessEnabled(true)

                        .googleLinked(false)

                        .build();

        String json =
                jsonMapper.writeValueAsString(response);

        JsonNode tree =
                jsonMapper.readTree(json);

        assertEquals(
                "USER",
                tree.get("role").asText()
        );

        assertTrue(
                tree.get("accessEnabled").asBoolean()
        );

        assertFalse(tree.has("googleSubject"));

        assertFalse(tree.has("tokenVersion"));
    }


    // TEST 5
    @Test
    void shouldSerializeUnrestrictedPlacementWithEmptyLists() {

        PlacementDetailResponse response =
                PlacementDetailResponse.builder()

                        .placementId(105L)

                        .organisationName("Infosys")

                        .profile("Systems Engineer")

                        .intake(6)

                        .build();

        String json =
                jsonMapper.writeValueAsString(response);

        JsonNode tree =
                jsonMapper.readTree(json);

        assertTrue(
                tree.get("allowedDomains").isArray()
        );

        assertEquals(
                0,
                tree.get("allowedDomains").size()
        );

        assertTrue(
                tree.get("allowedSpecialisations").isArray()
        );

        assertEquals(
                0,
                tree.get("allowedSpecialisations").size()
        );
    }

}


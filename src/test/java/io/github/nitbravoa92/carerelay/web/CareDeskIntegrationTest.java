package io.github.nitbravoa92.carerelay.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CareDeskIntegrationTest {

    @Container
    @ServiceConnection
    static final MySQLContainer mysql = new MySQLContainer(DockerImageName.parse("mysql:8.4"));

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bookingAndTransferRulesHold() throws Exception {
        long personId = createPerson();
        mockMvc.perform(get("/api/v1/people/{personId}", personId).header(HttpHeaders.AUTHORIZATION, coordinatorAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ada Lopez"))
                .andExpect(jsonPath("$.streetAddress").value("10 Oak Street"));

        long incidentId = openIncident(personId);
        mockMvc.perform(get("/api/v1/incidents").param("status", "OPEN").header(HttpHeaders.AUTHORIZATION, coordinatorAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].incidentId").value((int) incidentId))
                .andExpect(jsonPath("$[0].incidentStatus").value("OPEN"))
                .andExpect(jsonPath("$[0].openedByUsername").value("coordinator"));

        long firstVisitId = scheduleVisit(incidentId, "2026-12-12T10:00:00", "2026-12-12T12:00:00");
        assign(firstVisitId, "caregiver")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitStatus").value("ASSIGNED"))
                .andExpect(jsonPath("$.caregiverUsername").value("caregiver"));
        mockMvc.perform(get("/api/v1/incidents/{incidentId}", incidentId).header(HttpHeaders.AUTHORIZATION, coordinatorAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incidentStatus").value("IN_PROGRESS"));

        long overlappingVisitId = scheduleVisit(incidentId, "2026-12-12T11:00:00", "2026-12-12T13:00:00");
        assign(overlappingVisitId, "caregiver")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("CAREGIVER_ALREADY_BOOKED"));

        long laterVisitId = scheduleVisit(incidentId, "2026-12-12T12:00:00", "2026-12-12T14:00:00");
        assign(laterVisitId, "caregiver")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitStatus").value("ASSIGNED"))
                .andExpect(jsonPath("$.caregiverUsername").value("caregiver"));

        mockMvc.perform(post("/api/v1/visits/{visitId}/departure", firstVisitId).header(HttpHeaders.AUTHORIZATION, caregiverAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitStatus").value("EN_ROUTE"));
        mockMvc.perform(post("/api/v1/visits/{visitId}/completion", firstVisitId).header(HttpHeaders.AUTHORIZATION, caregiverAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitStatus").value("COMPLETED"));

        long otherVisitId = scheduleVisit(incidentId, "2026-12-12T16:00:00", "2026-12-12T18:00:00");
        assign(otherVisitId, "other-caregiver").andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/visits/{visitId}/departure", otherVisitId).header(HttpHeaders.AUTHORIZATION, caregiverAuth()))
                .andExpect(status().isForbidden());

        long earlyTransferId = requestTransfer(incidentId, "Imaging");
        accept(earlyTransferId).andExpect(status().isOk()).andExpect(jsonPath("$.transferStatus").value("ACCEPTED"));
        pickup(earlyTransferId).andExpect(jsonPath("$.transferStatus").value("PICKED_UP"));
        arrive(earlyTransferId)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("DESTINATION_NOT_CONFIRMED"));

        long transferId = requestTransfer(incidentId, "Day Clinic");
        mockMvc.perform(post("/api/v1/transfers/{transferId}/acceptance", transferId)
                        .header(HttpHeaders.AUTHORIZATION, caregiverAuth())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitCode\":\"UNIT-9\"}"))
                .andExpect(status().isForbidden());
        accept(transferId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitCode").value("UNIT-4"))
                .andExpect(jsonPath("$.transferStatus").value("ACCEPTED"));
        confirm(transferId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destinationConfirmed").value(true));
        pickup(transferId).andExpect(status().isOk()).andExpect(jsonPath("$.transferStatus").value("PICKED_UP"));
        arrive(transferId).andExpect(status().isOk()).andExpect(jsonPath("$.transferStatus").value("ARRIVED"));

        mockMvc.perform(get("/api/v1/incidents/{incidentId}", incidentId).header(HttpHeaders.AUTHORIZATION, coordinatorAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transfers[?(@.transferId == " + transferId + ")].transferStatus").value(hasItem("ARRIVED")));
    }

    private long createPerson() throws Exception {
        String body = postJson("/api/v1/people", """
                {"fullName":"Ada Lopez","streetAddress":"10 Oak Street","phoneNumber":"555-0100","mobility":"WALKING","crewNote":"Ring twice"}
                """, coordinatorAuth())
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return numberAt(body, "$.personId");
    }

    private long openIncident(long personId) throws Exception {
        String body = postJson("/api/v1/incidents", """
                {"personId":%d,"urgency":"SAME_DAY","summary":"Morning check-in"}
                """.formatted(personId), coordinatorAuth())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.incidentStatus").value("OPEN"))
                .andExpect(jsonPath("$.incidentStatusLabel").value("Open"))
                .andExpect(jsonPath("$.urgencyLabel").value("Same day"))
                .andReturn().getResponse().getContentAsString();
        return numberAt(body, "$.incidentId");
    }

    private long scheduleVisit(long incidentId, String windowStart, String windowEnd) throws Exception {
        String body = postJson("/api/v1/incidents/" + incidentId + "/visits", """
                {"windowStart":"%s","windowEnd":"%s"}
                """.formatted(windowStart, windowEnd), coordinatorAuth())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visitStatus").value("REQUESTED"))
                .andExpect(jsonPath("$.visitStatusLabel").value("Requested"))
                .andReturn().getResponse().getContentAsString();
        return numberAt(body, "$.visitId");
    }

    private ResultActions assign(long visitId, String caregiverUsername) throws Exception {
        return postJson("/api/v1/visits/" + visitId + "/assignment", """
                {"caregiverUsername":"%s"}
                """.formatted(caregiverUsername), coordinatorAuth());
    }

    private long requestTransfer(long incidentId, String destinationName) throws Exception {
        String body = postJson("/api/v1/incidents/" + incidentId + "/transfers", """
                {"pickupAddress":"10 Oak Street","destinationName":"%s","destinationAddress":"20 Pine Street","vehicleType":"WHEELCHAIR"}
                """.formatted(destinationName), coordinatorAuth())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transferStatus").value("REQUESTED"))
                .andExpect(jsonPath("$.transferStatusLabel").value("Requested"))
                .andExpect(jsonPath("$.vehicleTypeLabel").value("Wheelchair"))
                .andExpect(jsonPath("$.destinationConfirmationLabel").value("Awaiting destination"))
                .andReturn().getResponse().getContentAsString();
        return numberAt(body, "$.transferId");
    }

    private ResultActions accept(long transferId) throws Exception {
        return postJson("/api/v1/transfers/" + transferId + "/acceptance", "{\"unitCode\":\"UNIT-4\"}", dispatcherAuth());
    }

    private ResultActions confirm(long transferId) throws Exception {
        return postEmpty("/api/v1/transfers/" + transferId + "/destination-confirmation", dispatcherAuth());
    }

    private ResultActions pickup(long transferId) throws Exception {
        return postEmpty("/api/v1/transfers/" + transferId + "/pickup", dispatcherAuth());
    }

    private ResultActions arrive(long transferId) throws Exception {
        return postEmpty("/api/v1/transfers/" + transferId + "/arrival", dispatcherAuth());
    }

    private ResultActions postJson(String path, String json, String authorization) throws Exception {
        return mockMvc.perform(post(path)
                .header(HttpHeaders.AUTHORIZATION, authorization)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions postEmpty(String path, String authorization) throws Exception {
        return mockMvc.perform(post(path).header(HttpHeaders.AUTHORIZATION, authorization));
    }

    private static long numberAt(String body, String jsonPath) {
        Number value = JsonPath.read(body, jsonPath);
        return value.longValue();
    }

    private static String coordinatorAuth() {
        return basic("coordinator", "coordinator-secret");
    }

    private static String caregiverAuth() {
        return basic("caregiver", "caregiver-secret");
    }

    private static String dispatcherAuth() {
        return basic("dispatcher", "dispatcher-secret");
    }

    private static String basic(String username, String password) {
        String token = Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }
}

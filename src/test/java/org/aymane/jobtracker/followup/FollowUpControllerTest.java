package org.aymane.jobtracker.followup;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.followup.dto.FollowUpDoneRequest;
import org.aymane.jobtracker.followup.dto.FollowUpRequest;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FollowUpController.class)
@Import(GlobalExceptionHandler.class)
class FollowUpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FollowUpService followUpService;

    @Test
    void getFollowUps_shouldReturnAllFollowUps() throws Exception {
        List<FollowUpResponse> followUps = List.of(
                createResponse(1L, false),
                createResponse(2L, true)
        );

        when(followUpService.getFollowUps()).thenReturn(followUps);

        mockMvc.perform(get("/follow-ups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))

                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].plannedDate").value("2026-06-08"))
                .andExpect(jsonPath("$[0].done").value(false))
                .andExpect(jsonPath("$[0].doneDate").doesNotExist())
                .andExpect(jsonPath("$[0].notes").value("Follow recruiter by email"))
                .andExpect(jsonPath("$[0].jobApplicationId").value(1))
                .andExpect(jsonPath("$[0].applicationStatus").value("ENVOYEE"))
                .andExpect(jsonPath("$[0].jobOfferId").value(1))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyId").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"))

                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].done").value(true));

        verify(followUpService).getFollowUps();
    }

    @Test
    void getFollowUp_whenFollowUpExists_shouldReturnFollowUp() throws Exception {
        FollowUpResponse response = createResponse(1L, false);

        when(followUpService.getFollowUp(1L)).thenReturn(response);

        mockMvc.perform(get("/follow-ups/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.plannedDate").value("2026-06-08"))
                .andExpect(jsonPath("$.done").value(false))
                .andExpect(jsonPath("$.notes").value("Follow recruiter by email"))
                .andExpect(jsonPath("$.jobApplicationId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(followUpService).getFollowUp(1L);
    }

    @Test
    void getFollowUp_whenFollowUpDoesNotExist_shouldReturn404() throws Exception {
        when(followUpService.getFollowUp(99L))
                .thenThrow(new ResourceNotFoundException("Follow-up not found with id: 99"));

        mockMvc.perform(get("/follow-ups/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Follow-up not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/follow-ups/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(followUpService).getFollowUp(99L);
    }

    @Test
    void getFollowUpsByApplication_whenApplicationExists_shouldReturnFollowUps() throws Exception {
        List<FollowUpResponse> followUps = List.of(createResponse(1L, false));

        when(followUpService.getFollowUpsByApplication(1L)).thenReturn(followUps);

        mockMvc.perform(get("/follow-ups/application/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].jobApplicationId").value(1));

        verify(followUpService).getFollowUpsByApplication(1L);
    }

    @Test
    void getFollowUpsByApplication_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(followUpService.getFollowUpsByApplication(99L))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        mockMvc.perform(get("/follow-ups/application/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/follow-ups/application/99"));

        verify(followUpService).getFollowUpsByApplication(99L);
    }

    @Test
    void getTodoFollowUps_shouldReturnTodoFollowUps() throws Exception {
        List<FollowUpResponse> followUps = List.of(createResponse(1L, false));

        when(followUpService.getTodoFollowUps()).thenReturn(followUps);

        mockMvc.perform(get("/follow-ups/todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].done").value(false))
                .andExpect(jsonPath("$[0].plannedDate").value("2026-06-08"));

        verify(followUpService).getTodoFollowUps();
    }

    @Test
    void createFollowUp_whenRequestIsValid_shouldReturn201() throws Exception {
        FollowUpResponse response = createResponse(1L, false);

        when(followUpService.createFollowUp(any(FollowUpRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "plannedDate": "2026-06-08",
                  "notes": "Follow recruiter by email",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(post("/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/follow-ups/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.plannedDate").value("2026-06-08"))
                .andExpect(jsonPath("$.done").value(false))
                .andExpect(jsonPath("$.jobApplicationId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(followUpService).createFollowUp(any(FollowUpRequest.class));
    }

    @Test
    void createFollowUp_whenPlannedDateIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "notes": "Follow recruiter by email",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(post("/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/follow-ups"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(followUpService);
    }

    @Test
    void createFollowUp_whenApplicationIdIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "plannedDate": "2026-06-08",
                  "notes": "Follow recruiter by email"
                }
                """;

        mockMvc.perform(post("/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/follow-ups"));

        verifyNoInteractions(followUpService);
    }

    @Test
    void createFollowUp_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(followUpService.createFollowUp(any(FollowUpRequest.class)))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        String jsonRequest = """
                {
                  "plannedDate": "2026-06-08",
                  "notes": "Follow recruiter by email",
                  "jobApplicationId": 99
                }
                """;

        mockMvc.perform(post("/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/follow-ups"));

        verify(followUpService).createFollowUp(any(FollowUpRequest.class));
    }

    @Test
    void updateFollowUp_whenRequestIsValid_shouldReturn200() throws Exception {
        FollowUpResponse response = createResponse(1L, false);

        when(followUpService.updateFollowUp(eq(1L), any(FollowUpRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "plannedDate": "2026-06-08",
                  "notes": "Updated follow-up notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(put("/follow-ups/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.plannedDate").value("2026-06-08"))
                .andExpect(jsonPath("$.done").value(false));

        verify(followUpService).updateFollowUp(eq(1L), any(FollowUpRequest.class));
    }

    @Test
    void updateFollowUpDone_whenDoneTrue_shouldReturn200() throws Exception {
        FollowUpResponse response = createResponse(1L, true);

        when(followUpService.updateFollowUpDone(eq(1L), any(FollowUpDoneRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "done": true
                }
                """;

        mockMvc.perform(patch("/follow-ups/1/done")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.done").value(true))
                .andExpect(jsonPath("$.doneDate").value("2026-06-08"));

        verify(followUpService).updateFollowUpDone(eq(1L), any(FollowUpDoneRequest.class));
    }

    @Test
    void updateFollowUpDone_whenDoneIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                }
                """;

        mockMvc.perform(patch("/follow-ups/1/done")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/follow-ups/1/done"));

        verifyNoInteractions(followUpService);
    }

    @Test
    void updateFollowUp_whenFollowUpDoesNotExist_shouldReturn404() throws Exception {
        when(followUpService.updateFollowUp(eq(99L), any(FollowUpRequest.class)))
                .thenThrow(new ResourceNotFoundException("Follow-up not found with id: 99"));

        String jsonRequest = """
                {
                  "plannedDate": "2026-06-08",
                  "notes": "Should fail",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(put("/follow-ups/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Follow-up not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/follow-ups/99"));

        verify(followUpService).updateFollowUp(eq(99L), any(FollowUpRequest.class));
    }

    @Test
    void deleteFollowUp_whenFollowUpExists_shouldReturn204() throws Exception {
        doNothing().when(followUpService).deleteFollowUp(1L);

        mockMvc.perform(delete("/follow-ups/1"))
                .andExpect(status().isNoContent());

        verify(followUpService).deleteFollowUp(1L);
    }

    @Test
    void deleteFollowUp_whenFollowUpDoesNotExist_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Follow-up not found with id: 99"))
                .when(followUpService)
                .deleteFollowUp(99L);

        mockMvc.perform(delete("/follow-ups/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Follow-up not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/follow-ups/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(followUpService).deleteFollowUp(99L);
    }

    private FollowUpResponse createResponse(Long id, boolean done) {
        return new FollowUpResponse(
                id,
                LocalDate.of(2026, 6, 8),
                done,
                done ? LocalDate.of(2026, 6, 8) : null,
                "Follow recruiter by email",
                1L,
                ApplicationStatus.ENVOYEE,
                1L,
                "Java Backend Developer",
                1L,
                "Capgemini"
        );
    }
}
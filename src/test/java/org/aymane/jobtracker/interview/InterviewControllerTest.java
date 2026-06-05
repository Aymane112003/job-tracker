package org.aymane.jobtracker.interview;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.interview.dto.InterviewRequest;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InterviewController.class)
@Import(GlobalExceptionHandler.class)
class InterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InterviewService interviewService;

    @Test
    void getInterviews_shouldReturnAllInterviews() throws Exception {
        List<InterviewResponse> interviews = List.of(
                createResponse(1L, InterviewType.RH),
                createResponse(2L, InterviewType.TECHNIQUE)
        );

        when(interviewService.getInterviews()).thenReturn(interviews);

        mockMvc.perform(get("/interviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))

                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].interviewDateTime").value("2026-06-10T10:30:00"))
                .andExpect(jsonPath("$[0].type").value("RH"))
                .andExpect(jsonPath("$[0].notes").value("Interview notes"))
                .andExpect(jsonPath("$[0].jobApplicationId").value(1))
                .andExpect(jsonPath("$[0].applicationStatus").value("ENTRETIEN_RH"))
                .andExpect(jsonPath("$[0].jobOfferId").value(1))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyId").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"))

                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].type").value("TECHNIQUE"));

        verify(interviewService).getInterviews();
    }

    @Test
    void getInterview_whenInterviewExists_shouldReturnInterview() throws Exception {
        InterviewResponse response = createResponse(1L, InterviewType.RH);

        when(interviewService.getInterview(1L)).thenReturn(response);

        mockMvc.perform(get("/interviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.interviewDateTime").value("2026-06-10T10:30:00"))
                .andExpect(jsonPath("$.type").value("RH"))
                .andExpect(jsonPath("$.notes").value("Interview notes"))
                .andExpect(jsonPath("$.jobApplicationId").value(1))
                .andExpect(jsonPath("$.applicationStatus").value("ENTRETIEN_RH"))
                .andExpect(jsonPath("$.jobOfferId").value(1))
                .andExpect(jsonPath("$.jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$.companyId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(interviewService).getInterview(1L);
    }

    @Test
    void getInterview_whenInterviewDoesNotExist_shouldReturn404() throws Exception {
        when(interviewService.getInterview(99L))
                .thenThrow(new ResourceNotFoundException("Interview not found with id: 99"));

        mockMvc.perform(get("/interviews/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Interview not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/interviews/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(interviewService).getInterview(99L);
    }

    @Test
    void getInterviewsByApplication_whenApplicationExists_shouldReturnInterviews() throws Exception {
        List<InterviewResponse> interviews = List.of(createResponse(1L, InterviewType.RH));

        when(interviewService.getInterviewsByApplication(1L)).thenReturn(interviews);

        mockMvc.perform(get("/interviews/application/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].jobApplicationId").value(1))
                .andExpect(jsonPath("$[0].type").value("RH"));

        verify(interviewService).getInterviewsByApplication(1L);
    }

    @Test
    void getInterviewsByApplication_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(interviewService.getInterviewsByApplication(99L))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        mockMvc.perform(get("/interviews/application/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/interviews/application/99"));

        verify(interviewService).getInterviewsByApplication(99L);
    }

    @Test
    void createInterview_whenRequestIsValid_shouldReturn201() throws Exception {
        InterviewResponse response = createResponse(1L, InterviewType.RH);

        when(interviewService.createInterview(any(InterviewRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "type": "RH",
                  "notes": "Interview notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/interviews/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.interviewDateTime").value("2026-06-10T10:30:00"))
                .andExpect(jsonPath("$.type").value("RH"))
                .andExpect(jsonPath("$.jobApplicationId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(interviewService).createInterview(any(InterviewRequest.class));
    }

    @Test
    void createInterview_whenDateTimeIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "type": "RH",
                  "notes": "Interview notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/interviews"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(interviewService);
    }

    @Test
    void createInterview_whenTypeIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "notes": "Interview notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/interviews"));

        verifyNoInteractions(interviewService);
    }

    @Test
    void createInterview_whenApplicationIdIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "type": "RH",
                  "notes": "Interview notes"
                }
                """;

        mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/interviews"));

        verifyNoInteractions(interviewService);
    }

    @Test
    void createInterview_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(interviewService.createInterview(any(InterviewRequest.class)))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "type": "RH",
                  "notes": "Interview notes",
                  "jobApplicationId": 99
                }
                """;

        mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/interviews"));

        verify(interviewService).createInterview(any(InterviewRequest.class));
    }

    @Test
    void updateInterview_whenRequestIsValid_shouldReturn200() throws Exception {
        InterviewResponse response = createResponse(1L, InterviewType.TECHNIQUE);

        when(interviewService.updateInterview(eq(1L), any(InterviewRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "type": "TECHNIQUE",
                  "notes": "Technical interview notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(put("/interviews/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("TECHNIQUE"))
                .andExpect(jsonPath("$.jobApplicationId").value(1));

        verify(interviewService).updateInterview(eq(1L), any(InterviewRequest.class));
    }

    @Test
    void updateInterview_whenInterviewDoesNotExist_shouldReturn404() throws Exception {
        when(interviewService.updateInterview(eq(99L), any(InterviewRequest.class)))
                .thenThrow(new ResourceNotFoundException("Interview not found with id: 99"));

        String jsonRequest = """
                {
                  "interviewDateTime": "2026-06-10T10:30:00",
                  "type": "RH",
                  "notes": "Interview notes",
                  "jobApplicationId": 1
                }
                """;

        mockMvc.perform(put("/interviews/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Interview not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/interviews/99"));

        verify(interviewService).updateInterview(eq(99L), any(InterviewRequest.class));
    }

    @Test
    void deleteInterview_whenInterviewExists_shouldReturn204() throws Exception {
        doNothing().when(interviewService).deleteInterview(1L);

        mockMvc.perform(delete("/interviews/1"))
                .andExpect(status().isNoContent());

        verify(interviewService).deleteInterview(1L);
    }

    @Test
    void deleteInterview_whenInterviewDoesNotExist_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Interview not found with id: 99"))
                .when(interviewService)
                .deleteInterview(99L);

        mockMvc.perform(delete("/interviews/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Interview not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/interviews/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(interviewService).deleteInterview(99L);
    }

    private InterviewResponse createResponse(Long id, InterviewType type) {
        return new InterviewResponse(
                id,
                LocalDateTime.of(2026, 6, 10, 10, 30),
                type,
                "Interview notes",
                1L,
                ApplicationStatus.ENTRETIEN_RH,
                1L,
                "Java Backend Developer",
                1L,
                "Capgemini"
        );
    }
}

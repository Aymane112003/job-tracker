package org.aymane.jobtracker.dashboard;

import org.aymane.jobtracker.dashboard.dto.ApplicationStatusCountResponse;
import org.aymane.jobtracker.dashboard.dto.DashboardSummaryResponse;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.interview.InterviewType;
import org.aymane.jobtracker.interview.dto.InterviewResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void getSummary_shouldReturnSummary() throws Exception {
        DashboardSummaryResponse response = new DashboardSummaryResponse(
                10,
                6,
                2,
                2,
                3,
                1
        );

        when(dashboardService.getSummary()).thenReturn(response);

        mockMvc.perform(get("/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(10))
                .andExpect(jsonPath("$.applicationsInProgress").value(6))
                .andExpect(jsonPath("$.acceptedApplications").value(2))
                .andExpect(jsonPath("$.rejectedApplications").value(2))
                .andExpect(jsonPath("$.todoFollowUps").value(3))
                .andExpect(jsonPath("$.upcomingInterviews").value(1));

        verify(dashboardService).getSummary();
    }

    @Test
    void getApplicationsByStatus_shouldReturnCountsByStatus() throws Exception {
        List<ApplicationStatusCountResponse> response = List.of(
                new ApplicationStatusCountResponse(ApplicationStatus.ENVOYEE, 3),
                new ApplicationStatusCountResponse(ApplicationStatus.ENTRETIEN_RH, 2),
                new ApplicationStatusCountResponse(ApplicationStatus.ENTRETIEN_TECH, 1),
                new ApplicationStatusCountResponse(ApplicationStatus.REFUSEE, 4),
                new ApplicationStatusCountResponse(ApplicationStatus.ACCEPTEE, 1)
        );

        when(dashboardService.getApplicationsByStatus()).thenReturn(response);

        mockMvc.perform(get("/dashboard/applications-by-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[0].status").value("ENVOYEE"))
                .andExpect(jsonPath("$[0].count").value(3))
                .andExpect(jsonPath("$[1].status").value("ENTRETIEN_RH"))
                .andExpect(jsonPath("$[1].count").value(2))
                .andExpect(jsonPath("$[2].status").value("ENTRETIEN_TECH"))
                .andExpect(jsonPath("$[2].count").value(1))
                .andExpect(jsonPath("$[3].status").value("REFUSEE"))
                .andExpect(jsonPath("$[3].count").value(4))
                .andExpect(jsonPath("$[4].status").value("ACCEPTEE"))
                .andExpect(jsonPath("$[4].count").value(1));

        verify(dashboardService).getApplicationsByStatus();
    }

    @Test
    void getApplicationsInProgress_shouldReturnApplicationsInProgress() throws Exception {
        List<JobApplicationResponse> response = List.of(
                new JobApplicationResponse(
                        1L,
                        LocalDate.of(2026, 6, 1),
                        ApplicationStatus.ENTRETIEN_RH,
                        "Application notes",
                        1L,
                        "Java Backend Developer",
                        1L,
                        "Capgemini"
                )
        );

        when(dashboardService.getApplicationsInProgress()).thenReturn(response);

        mockMvc.perform(get("/dashboard/applications-in-progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("ENTRETIEN_RH"))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"));

        verify(dashboardService).getApplicationsInProgress();
    }

    @Test
    void getUpcomingInterviews_shouldReturnUpcomingInterviews() throws Exception {
        List<InterviewResponse> response = List.of(
                new InterviewResponse(
                        1L,
                        LocalDateTime.of(2026, 6, 10, 10, 30),
                        InterviewType.RH,
                        "Interview notes",
                        1L,
                        ApplicationStatus.ENTRETIEN_RH,
                        1L,
                        "Java Backend Developer",
                        1L,
                        "Capgemini"
                )
        );

        when(dashboardService.getUpcomingInterviews()).thenReturn(response);

        mockMvc.perform(get("/dashboard/upcoming-interviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].type").value("RH"))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"));

        verify(dashboardService).getUpcomingInterviews();
    }

    @Test
    void getTodoFollowUps_shouldReturnTodoFollowUps() throws Exception {
        List<FollowUpResponse> response = List.of(
                new FollowUpResponse(
                        1L,
                        LocalDate.of(2026, 6, 8),
                        false,
                        null,
                        "Follow recruiter by email",
                        1L,
                        ApplicationStatus.ENVOYEE,
                        1L,
                        "Java Backend Developer",
                        1L,
                        "Capgemini"
                )
        );

        when(dashboardService.getTodoFollowUps()).thenReturn(response);

        mockMvc.perform(get("/dashboard/follow-ups-todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].done").value(false))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"));

        verify(dashboardService).getTodoFollowUps();
    }
}
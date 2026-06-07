package org.aymane.jobtracker.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JobTrackerWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void completeWorkflow_shouldCreateResourcesAndUpdateDashboard() throws Exception {
        Long companyId = createCompany();
        Long jobOfferId = createJobOffer(companyId);
        Long applicationId = createApplication(jobOfferId);

        updateApplicationStatus(applicationId);

        Long interviewId = createInterview(applicationId);
        Long followUpId = createFollowUp(applicationId);

        mockMvc.perform(get("/companies/{id}", companyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(companyId))
                .andExpect(jsonPath("$.name").value("Capgemini"));

        mockMvc.perform(get("/job-offers/{id}", jobOfferId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(jobOfferId))
                .andExpect(jsonPath("$.companyId").value(companyId))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        mockMvc.perform(get("/applications/{id}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(applicationId))
                .andExpect(jsonPath("$.status").value("ENTRETIEN_RH"))
                .andExpect(jsonPath("$.jobOfferId").value(jobOfferId))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        mockMvc.perform(get("/interviews/{id}", interviewId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(interviewId))
                .andExpect(jsonPath("$.jobApplicationId").value(applicationId))
                .andExpect(jsonPath("$.type").value("RH"))
                .andExpect(jsonPath("$.jobOfferTitle").value("Java Backend Developer"));

        mockMvc.perform(get("/follow-ups/{id}", followUpId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(followUpId))
                .andExpect(jsonPath("$.done").value(false))
                .andExpect(jsonPath("$.jobApplicationId").value(applicationId));

        mockMvc.perform(get("/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(1))
                .andExpect(jsonPath("$.applicationsInProgress").value(1))
                .andExpect(jsonPath("$.acceptedApplications").value(0))
                .andExpect(jsonPath("$.rejectedApplications").value(0))
                .andExpect(jsonPath("$.todoFollowUps").value(1))
                .andExpect(jsonPath("$.upcomingInterviews").value(1));

        mockMvc.perform(get("/dashboard/applications-in-progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(applicationId))
                .andExpect(jsonPath("$[0].status").value("ENTRETIEN_RH"));

        mockMvc.perform(get("/dashboard/upcoming-interviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(interviewId));

        mockMvc.perform(get("/dashboard/follow-ups-todo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(followUpId));

        markFollowUpAsDone(followUpId);

        mockMvc.perform(get("/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todoFollowUps").value(0));

        mockMvc.perform(delete("/follow-ups/{id}", followUpId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/follow-ups/{id}", followUpId))
                .andExpect(status().isNotFound());
    }

    @Test
    void creatingJobOfferWithUnknownCompany_shouldReturn404() throws Exception {
        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs with Spring Boot",
                  "technologies": "Java, Spring Boot, Hibernate, H2",
                  "salary": 45000,
                  "companyId": 999
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Company not found with id: 999"))
                .andExpect(jsonPath("$.path").value("/job-offers"));
    }

    @Test
    void creatingApplicationWithInvalidStatus_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYE",
                  "notes": "Invalid status",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request body. Please check JSON format, enum values, and date format."))
                .andExpect(jsonPath("$.path").value("/applications"));
    }

    private Long createCompany() throws Exception {
        String jsonRequest = """
                {
                  "name": "Capgemini",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                }
                """;

        String response = mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Capgemini"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private Long createJobOffer(Long companyId) throws Exception {
        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs with Spring Boot",
                  "technologies": "Java, Spring Boot, Hibernate, H2",
                  "salary": 45000,
                  "companyId": %d
                }
                """.formatted(companyId);

        String response = mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Java Backend Developer"))
                .andExpect(jsonPath("$.companyId").value(companyId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private Long createApplication(Long jobOfferId) throws Exception {
        String applicationDate = LocalDate.now().toString();

        String jsonRequest = """
                {
                  "applicationDate": "%s",
                  "status": "ENVOYEE",
                  "notes": "Application sent",
                  "jobOfferId": %d
                }
                """.formatted(applicationDate, jobOfferId);

        String response = mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("ENVOYEE"))
                .andExpect(jsonPath("$.jobOfferId").value(jobOfferId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private void updateApplicationStatus(Long applicationId) throws Exception {
        String jsonRequest = """
                {
                  "status": "ENTRETIEN_RH"
                }
                """;

        mockMvc.perform(patch("/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(applicationId))
                .andExpect(jsonPath("$.status").value("ENTRETIEN_RH"));
    }

    private Long createInterview(Long applicationId) throws Exception {
        String interviewDateTime = LocalDateTime.now()
                .plusDays(2)
                .withHour(10)
                .withMinute(30)
                .withSecond(0)
                .withNano(0)
                .toString();

        String jsonRequest = """
                {
                  "interviewDateTime": "%s",
                  "type": "RH",
                  "notes": "HR interview",
                  "jobApplicationId": %d
                }
                """.formatted(interviewDateTime, applicationId);

        String response = mockMvc.perform(post("/interviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.type").value("RH"))
                .andExpect(jsonPath("$.jobApplicationId").value(applicationId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private Long createFollowUp(Long applicationId) throws Exception {
        String plannedDate = LocalDate.now().toString();

        String jsonRequest = """
                {
                  "plannedDate": "%s",
                  "notes": "Follow recruiter by email",
                  "jobApplicationId": %d
                }
                """.formatted(plannedDate, applicationId);

        String response = mockMvc.perform(post("/follow-ups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.done").value(false))
                .andExpect(jsonPath("$.jobApplicationId").value(applicationId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return extractId(response);
    }

    private void markFollowUpAsDone(Long followUpId) throws Exception {
        String jsonRequest = """
                {
                  "done": true
                }
                """;

        mockMvc.perform(patch("/follow-ups/{id}/done", followUpId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(followUpId))
                .andExpect(jsonPath("$.done").value(true));
    }

    private Long extractId(String json) {
        Pattern pattern = Pattern.compile("\"id\":(\\d+)");
        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalStateException("Unable to extract id from JSON: " + json);
        }

        return Long.valueOf(matcher.group(1));
    }
}
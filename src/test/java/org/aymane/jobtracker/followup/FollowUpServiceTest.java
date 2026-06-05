package org.aymane.jobtracker.followup;

import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.Company;
import org.aymane.jobtracker.followup.dto.FollowUpDoneRequest;
import org.aymane.jobtracker.followup.dto.FollowUpRequest;
import org.aymane.jobtracker.followup.dto.FollowUpResponse;
import org.aymane.jobtracker.jobapplication.ApplicationStatus;
import org.aymane.jobtracker.jobapplication.JobApplication;
import org.aymane.jobtracker.jobapplication.JobApplicationRepository;
import org.aymane.jobtracker.joboffer.JobOffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FollowUpServiceTest {

    @Mock
    private FollowUpRepository followUpRepository;

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @InjectMocks
    private FollowUpService followUpService;

    @Test
    void getFollowUps_shouldReturnAllFollowUps() {
        JobApplication application = createJobApplication();

        FollowUp followUp1 = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        FollowUp followUp2 = new FollowUp(
                2L,
                LocalDate.of(2026, 6, 10),
                true,
                LocalDate.of(2026, 6, 10),
                "Follow-up done",
                application
        );

        when(followUpRepository.findAll()).thenReturn(List.of(followUp1, followUp2));

        List<FollowUpResponse> result = followUpService.getFollowUps();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(0).isDone()).isFalse();
        assertThat(result.get(0).getDoneDate()).isNull();
        assertThat(result.get(0).getJobApplicationId()).isEqualTo(1L);
        assertThat(result.get(0).getJobOfferTitle()).isEqualTo("Java Backend Developer");
        assertThat(result.get(0).getCompanyName()).isEqualTo("Capgemini");

        verify(followUpRepository).findAll();
    }

    @Test
    void getFollowUp_whenFollowUpExists_shouldReturnFollowUp() {
        JobApplication application = createJobApplication();

        FollowUp followUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        when(followUpRepository.findById(1L)).thenReturn(Optional.of(followUp));

        FollowUpResponse result = followUpService.getFollowUp(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPlannedDate()).isEqualTo(LocalDate.of(2026, 6, 8));
        assertThat(result.isDone()).isFalse();
        assertThat(result.getNotes()).isEqualTo("Follow recruiter by email");
        assertThat(result.getJobApplicationId()).isEqualTo(1L);
        assertThat(result.getCompanyName()).isEqualTo("Capgemini");

        verify(followUpRepository).findById(1L);
    }

    @Test
    void getFollowUp_whenFollowUpDoesNotExist_shouldThrowResourceNotFoundException() {
        when(followUpRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> followUpService.getFollowUp(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Follow-up not found with id: 99");

        verify(followUpRepository).findById(99L);
    }

    @Test
    void getFollowUpsByApplication_whenApplicationExists_shouldReturnFollowUps() {
        JobApplication application = createJobApplication();

        FollowUp followUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        when(jobApplicationRepository.existsById(1L)).thenReturn(true);
        when(followUpRepository.findByJobApplicationId(1L)).thenReturn(List.of(followUp));

        List<FollowUpResponse> result = followUpService.getFollowUpsByApplication(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getJobApplicationId()).isEqualTo(1L);
        assertThat(result.get(0).isDone()).isFalse();

        verify(jobApplicationRepository).existsById(1L);
        verify(followUpRepository).findByJobApplicationId(1L);
    }

    @Test
    void getFollowUpsByApplication_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        when(jobApplicationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> followUpService.getFollowUpsByApplication(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).existsById(99L);
        verify(followUpRepository, never()).findByJobApplicationId(99L);
    }

    @Test
    void getTodoFollowUps_shouldReturnNotDoneFollowUpsPlannedTodayOrBefore() {
        JobApplication application = createJobApplication();

        FollowUp followUp = new FollowUp(
                1L,
                LocalDate.now(),
                false,
                null,
                "Follow recruiter today",
                application
        );

        when(followUpRepository.findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now()))
                .thenReturn(List.of(followUp));

        List<FollowUpResponse> result = followUpService.getTodoFollowUps();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isDone()).isFalse();
        assertThat(result.get(0).getPlannedDate()).isEqualTo(LocalDate.now());

        verify(followUpRepository).findByDoneFalseAndPlannedDateLessThanEqual(LocalDate.now());
    }

    @Test
    void createFollowUp_whenApplicationExists_shouldCreateFollowUp() {
        JobApplication application = createJobApplication();

        FollowUpRequest request = new FollowUpRequest();
        request.setPlannedDate(LocalDate.of(2026, 6, 8));
        request.setNotes("Follow recruiter by email");
        request.setJobApplicationId(1L);

        FollowUp savedFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(followUpRepository.save(any(FollowUp.class))).thenReturn(savedFollowUp);

        FollowUpResponse result = followUpService.createFollowUp(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPlannedDate()).isEqualTo(LocalDate.of(2026, 6, 8));
        assertThat(result.isDone()).isFalse();
        assertThat(result.getDoneDate()).isNull();
        assertThat(result.getNotes()).isEqualTo("Follow recruiter by email");
        assertThat(result.getJobApplicationId()).isEqualTo(1L);

        verify(jobApplicationRepository).findById(1L);
        verify(followUpRepository).save(any(FollowUp.class));
    }

    @Test
    void createFollowUp_whenApplicationDoesNotExist_shouldThrowResourceNotFoundException() {
        FollowUpRequest request = new FollowUpRequest();
        request.setPlannedDate(LocalDate.of(2026, 6, 8));
        request.setNotes("Follow recruiter by email");
        request.setJobApplicationId(99L);

        when(jobApplicationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> followUpService.createFollowUp(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Job application not found with id: 99");

        verify(jobApplicationRepository).findById(99L);
        verify(followUpRepository, never()).save(any(FollowUp.class));
    }

    @Test
    void updateFollowUp_whenFollowUpAndApplicationExist_shouldUpdateFollowUp() {
        JobApplication application = createJobApplication();

        FollowUp existingFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Old notes",
                application
        );

        FollowUpRequest request = new FollowUpRequest();
        request.setPlannedDate(LocalDate.of(2026, 6, 9));
        request.setNotes("Updated follow-up notes");
        request.setJobApplicationId(1L);

        FollowUp updatedFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 9),
                false,
                null,
                "Updated follow-up notes",
                application
        );

        when(followUpRepository.findById(1L)).thenReturn(Optional.of(existingFollowUp));
        when(jobApplicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(followUpRepository.save(existingFollowUp)).thenReturn(updatedFollowUp);

        FollowUpResponse result = followUpService.updateFollowUp(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getPlannedDate()).isEqualTo(LocalDate.of(2026, 6, 9));
        assertThat(result.getNotes()).isEqualTo("Updated follow-up notes");

        verify(followUpRepository).findById(1L);
        verify(jobApplicationRepository).findById(1L);
        verify(followUpRepository).save(existingFollowUp);
    }

    @Test
    void updateFollowUp_whenFollowUpDoesNotExist_shouldThrowResourceNotFoundException() {
        FollowUpRequest request = new FollowUpRequest();
        request.setPlannedDate(LocalDate.of(2026, 6, 9));
        request.setNotes("Updated follow-up notes");
        request.setJobApplicationId(1L);

        when(followUpRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> followUpService.updateFollowUp(99L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Follow-up not found with id: 99");

        verify(followUpRepository).findById(99L);
        verify(jobApplicationRepository, never()).findById(anyLong());
        verify(followUpRepository, never()).save(any(FollowUp.class));
    }

    @Test
    void updateFollowUpDone_whenDoneTrue_shouldMarkFollowUpAsDone() {
        JobApplication application = createJobApplication();

        FollowUp existingFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        FollowUp updatedFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                true,
                LocalDate.now(),
                "Follow recruiter by email",
                application
        );

        FollowUpDoneRequest request = new FollowUpDoneRequest();
        request.setDone(true);

        when(followUpRepository.findById(1L)).thenReturn(Optional.of(existingFollowUp));
        when(followUpRepository.save(existingFollowUp)).thenReturn(updatedFollowUp);

        FollowUpResponse result = followUpService.updateFollowUpDone(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.isDone()).isTrue();
        assertThat(result.getDoneDate()).isEqualTo(LocalDate.now());

        verify(followUpRepository).findById(1L);
        verify(followUpRepository).save(existingFollowUp);
    }

    @Test
    void updateFollowUpDone_whenDoneFalse_shouldMarkFollowUpAsNotDone() {
        JobApplication application = createJobApplication();

        FollowUp existingFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                true,
                LocalDate.of(2026, 6, 8),
                "Follow recruiter by email",
                application
        );

        FollowUp updatedFollowUp = new FollowUp(
                1L,
                LocalDate.of(2026, 6, 8),
                false,
                null,
                "Follow recruiter by email",
                application
        );

        FollowUpDoneRequest request = new FollowUpDoneRequest();
        request.setDone(false);

        when(followUpRepository.findById(1L)).thenReturn(Optional.of(existingFollowUp));
        when(followUpRepository.save(existingFollowUp)).thenReturn(updatedFollowUp);

        FollowUpResponse result = followUpService.updateFollowUpDone(1L, request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.isDone()).isFalse();
        assertThat(result.getDoneDate()).isNull();

        verify(followUpRepository).findById(1L);
        verify(followUpRepository).save(existingFollowUp);
    }

    @Test
    void deleteFollowUp_whenFollowUpExists_shouldDeleteFollowUp() {
        when(followUpRepository.existsById(1L)).thenReturn(true);

        followUpService.deleteFollowUp(1L);

        verify(followUpRepository).existsById(1L);
        verify(followUpRepository).deleteById(1L);
    }

    @Test
    void deleteFollowUp_whenFollowUpDoesNotExist_shouldThrowResourceNotFoundException() {
        when(followUpRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> followUpService.deleteFollowUp(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Follow-up not found with id: 99");

        verify(followUpRepository).existsById(99L);
        verify(followUpRepository, never()).deleteById(99L);
    }

    private Company createCompany() {
        return new Company(1L, "Capgemini", "Casablanca", "https://www.capgemini.com");
    }

    private JobOffer createJobOffer() {
        return new JobOffer(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                createCompany()
        );
    }

    private JobApplication createJobApplication() {
        return new JobApplication(
                1L,
                LocalDate.of(2026, 6, 1),
                ApplicationStatus.ENVOYEE,
                "Application notes",
                createJobOffer()
        );
    }
}
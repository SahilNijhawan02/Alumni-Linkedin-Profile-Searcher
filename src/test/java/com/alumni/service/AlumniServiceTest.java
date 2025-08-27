package com.alumni.service;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.model.AlumniProfile;
import com.alumni.repository.AlumniProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlumniServiceTest {

    @Mock
    private AlumniProfileRepository alumniProfileRepository;

    @Mock
    private PhantomBusterService phantomBusterService;

    @InjectMocks
    private AlumniService alumniService;

    private AlumniSearchRequest searchRequest;
    private AlumniProfile mockProfile;

    @BeforeEach
    void setUp() {
        searchRequest = AlumniSearchRequest.builder()
                .university("Test University")
                .designation("Software Engineer")
                .passoutYear("2020")
                .build();

        mockProfile = AlumniProfile.builder()
                .id(1L)
                .name("John Doe")
                .currentRole("Software Engineer")
                .university("Test University")
                .location("New York, NY")
                .linkedinHeadline("Passionate Software Engineer")
                .passoutYear(2020)
                .build();
    }

    @Test
    void searchAndSaveAlumniProfiles_WhenExistingProfilesFound_ShouldReturnExistingProfiles() {
        // Given
        List<AlumniProfile> existingProfiles = Arrays.asList(mockProfile);
        when(alumniProfileRepository.findByUniversityAndDesignationAndPassoutYear(
                "Test University", "Software Engineer", 2020))
                .thenReturn(existingProfiles);

        // When
        List<AlumniProfile> result = alumniService.searchAndSaveAlumniProfiles(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(phantomBusterService, never()).searchAlumniProfiles(any());
        verify(alumniProfileRepository, never()).saveAll(any());
    }

    @Test
    void searchAndSaveAlumniProfiles_WhenNoExistingProfiles_ShouldSearchAndSaveNewProfiles() {
        // Given
        List<AlumniProfile> newProfiles = Arrays.asList(mockProfile);
        when(alumniProfileRepository.findByUniversityAndDesignationAndPassoutYear(
                "Test University", "Software Engineer", 2020))
                .thenReturn(Collections.emptyList());
        when(phantomBusterService.searchAlumniProfiles(searchRequest))
                .thenReturn(newProfiles);
        when(alumniProfileRepository.saveAll(newProfiles))
                .thenReturn(newProfiles);

        // When
        List<AlumniProfile> result = alumniService.searchAndSaveAlumniProfiles(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(phantomBusterService).searchAlumniProfiles(searchRequest);
        verify(alumniProfileRepository).saveAll(newProfiles);
    }

    @Test
    void searchAndSaveAlumniProfiles_WhenInvalidPassoutYear_ShouldSearchWithoutYearFilter() {
        // Given
        searchRequest.setPassoutYear("invalid");
        List<AlumniProfile> existingProfiles = Arrays.asList(mockProfile);
        when(alumniProfileRepository.findByUniversityAndDesignation(
                "Test University", "Software Engineer"))
                .thenReturn(existingProfiles);

        // When
        List<AlumniProfile> result = alumniService.searchAndSaveAlumniProfiles(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(alumniProfileRepository).findByUniversityAndDesignation(
                "Test University", "Software Engineer");
    }

    @Test
    void searchAndSaveAlumniProfiles_WhenPhantomBusterReturnsEmpty_ShouldReturnEmptyList() {
        // Given
        when(alumniProfileRepository.findByUniversityAndDesignationAndPassoutYear(
                "Test University", "Software Engineer", 2020))
                .thenReturn(Collections.emptyList());
        when(phantomBusterService.searchAlumniProfiles(searchRequest))
                .thenReturn(Collections.emptyList());

        // When
        List<AlumniProfile> result = alumniService.searchAndSaveAlumniProfiles(searchRequest);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(alumniProfileRepository, never()).saveAll(any());
    }

    @Test
    void getAllAlumniProfiles_ShouldReturnAllProfiles() {
        // Given
        List<AlumniProfile> allProfiles = Arrays.asList(mockProfile);
        when(alumniProfileRepository.findAll()).thenReturn(allProfiles);

        // When
        List<AlumniProfile> result = alumniService.getAllAlumniProfiles();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(alumniProfileRepository).findAll();
    }

    @Test
    void getAlumniProfilesByUniversity_ShouldReturnUniversityProfiles() {
        // Given
        String university = "Test University";
        List<AlumniProfile> universityProfiles = Arrays.asList(mockProfile);
        when(alumniProfileRepository.findByUniversityContainingIgnoreCase(university))
                .thenReturn(universityProfiles);

        // When
        List<AlumniProfile> result = alumniService.getAlumniProfilesByUniversity(university);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(alumniProfileRepository).findByUniversityContainingIgnoreCase(university);
    }

    @Test
    void searchAndSaveAlumniProfiles_WhenExceptionOccurs_ShouldThrowRuntimeException() {
        // Given
        when(alumniProfileRepository.findByUniversityAndDesignationAndPassoutYear(
                "Test University", "Software Engineer", 2020))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                alumniService.searchAndSaveAlumniProfiles(searchRequest));
    }
} 
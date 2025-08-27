package com.alumni.controller;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.dto.ApiResponse;
import com.alumni.model.AlumniProfile;
import com.alumni.service.AlumniService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AlumniControllerTest {

    @Mock
    private AlumniService alumniService;

    @InjectMocks
    private AlumniController alumniController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private AlumniSearchRequest searchRequest;
    private AlumniProfile mockProfile;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(alumniController).build();
        objectMapper = new ObjectMapper();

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
    void searchAlumniProfiles_WithValidRequest_ShouldReturnSuccessResponse() throws Exception {
        // Given
        List<AlumniProfile> profiles = Arrays.asList(mockProfile);
        when(alumniService.searchAndSaveAlumniProfiles(any(AlumniSearchRequest.class)))
                .thenReturn(profiles);

        // When & Then
        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(searchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("John Doe"))
                .andExpect(jsonPath("$.data[0].currentRole").value("Software Engineer"));
    }

    @Test
    void searchAlumniProfiles_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        AlumniSearchRequest invalidRequest = new AlumniSearchRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchAlumniProfiles_WhenServiceThrowsException_ShouldReturnInternalServerError() throws Exception {
        // Given
        when(alumniService.searchAndSaveAlumniProfiles(any(AlumniSearchRequest.class)))
                .thenThrow(new RuntimeException("Service error"));

        // When & Then
        mockMvc.perform(post("/api/alumni/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(searchRequest)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value("error"));
    }

    @Test
    void getAllAlumniProfiles_ShouldReturnSuccessResponse() throws Exception {
        // Given
        List<AlumniProfile> profiles = Arrays.asList(mockProfile);
        when(alumniService.getAllAlumniProfiles()).thenReturn(profiles);

        // When & Then
        mockMvc.perform(get("/api/alumni/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("John Doe"));
    }

    @Test
    void getAlumniProfilesByUniversity_ShouldReturnSuccessResponse() throws Exception {
        // Given
        String university = "Test University";
        List<AlumniProfile> profiles = Arrays.asList(mockProfile);
        when(alumniService.getAlumniProfilesByUniversity(university)).thenReturn(profiles);

        // When & Then
        mockMvc.perform(get("/api/alumni/university/{university}", university))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].university").value("Test University"));
    }

    @Test
    void healthCheck_ShouldReturnSuccessResponse() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/alumni/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").value("Alumni LinkedIn Profile Searcher is running"));
    }
} 
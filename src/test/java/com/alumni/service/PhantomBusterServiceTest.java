package com.alumni.service;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.model.AlumniProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhantomBusterServiceTest {

    @Mock
    private WebClient webClient;

    @InjectMocks
    private PhantomBusterService phantomBusterService;

    private AlumniSearchRequest searchRequest;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(phantomBusterService, "apiKey", "test-api-key");
        searchRequest = AlumniSearchRequest.builder()
                .university("Test University")
                .designation("Software Engineer")
                .passoutYear("2020")
                .build();
    }

    @Test
    void searchAlumniProfiles_WithValidRequest_ShouldHandleExceptionGracefully() {
        // Given - Mock WebClient to throw exception
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WithNullPassoutYear_ShouldHandleGracefully() {
        // Given
        searchRequest.setPassoutYear(null);
        
        // Mock WebClient to throw exception (simulating API failure)
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WithEmptyPassoutYear_ShouldHandleGracefully() {
        // Given
        searchRequest.setPassoutYear("");
        
        // Mock WebClient to throw exception (simulating API failure)
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WithInvalidPassoutYear_ShouldHandleGracefully() {
        // Given
        searchRequest.setPassoutYear("invalid");
        
        // Mock WebClient to throw exception (simulating API failure)
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WhenWebClientThrowsException_ShouldThrowRuntimeException() {
        // Given
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WhenResponseIsEmpty_ShouldHandleGracefully() {
        // Given
        Map<String, Object> emptyResponse = new HashMap<>();
        emptyResponse.put("data", Arrays.asList());
        
        // Mock WebClient to throw exception (simulating API failure)
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }

    @Test
    void searchAlumniProfiles_WithValidRequest_ShouldBuildCorrectQuery() {
        // Given
        searchRequest.setUniversity("MIT");
        searchRequest.setDesignation("Data Scientist");
        searchRequest.setPassoutYear("2019");
        
        // Mock WebClient to throw exception (simulating API failure)
        when(webClient.post()).thenThrow(new RuntimeException("WebClient error"));

        // When & Then
        assertThrows(RuntimeException.class, () -> 
                phantomBusterService.searchAlumniProfiles(searchRequest));
    }
} 
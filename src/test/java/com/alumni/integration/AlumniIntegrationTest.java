package com.alumni.integration;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.model.AlumniProfile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AlumniIntegrationTest {

    @Test
    void testAlumniSearchRequest_Builder_ShouldWorkCorrectly() {
        // Given & When
        AlumniSearchRequest request = AlumniSearchRequest.builder()
                .university("Test University")
                .designation("Software Engineer")
                .passoutYear("2020")
                .build();

        // Then
        assertNotNull(request);
        assertEquals("Test University", request.getUniversity());
        assertEquals("Software Engineer", request.getDesignation());
        assertEquals("2020", request.getPassoutYear());
    }

    @Test
    void testAlumniProfile_Builder_ShouldWorkCorrectly() {
        // Given & When
        AlumniProfile profile = AlumniProfile.builder()
                .name("John Doe")
                .currentRole("Software Engineer")
                .university("Test University")
                .location("New York, NY")
                .linkedinHeadline("Passionate Software Engineer")
                .passoutYear(2020)
                .build();

        // Then
        assertNotNull(profile);
        assertEquals("John Doe", profile.getName());
        assertEquals("Software Engineer", profile.getCurrentRole());
        assertEquals("Test University", profile.getUniversity());
        assertEquals("New York, NY", profile.getLocation());
        assertEquals("Passionate Software Engineer", profile.getLinkedinHeadline());
        assertEquals(2020, profile.getPassoutYear());
    }

    @Test
    void testAlumniSearchRequest_WithNullValues_ShouldHandleGracefully() {
        // Given & When
        AlumniSearchRequest request = AlumniSearchRequest.builder()
                .university("Test University")
                .designation("Software Engineer")
                .passoutYear(null)
                .build();

        // Then
        assertNotNull(request);
        assertEquals("Test University", request.getUniversity());
        assertEquals("Software Engineer", request.getDesignation());
        assertNull(request.getPassoutYear());
    }

    @Test
    void testAlumniProfile_WithNullValues_ShouldHandleGracefully() {
        // Given & When
        AlumniProfile profile = AlumniProfile.builder()
                .name("John Doe")
                .currentRole("Software Engineer")
                .university("Test University")
                .location(null)
                .linkedinHeadline(null)
                .passoutYear(null)
                .build();

        // Then
        assertNotNull(profile);
        assertEquals("John Doe", profile.getName());
        assertEquals("Software Engineer", profile.getCurrentRole());
        assertEquals("Test University", profile.getUniversity());
        assertNull(profile.getLocation());
        assertNull(profile.getLinkedinHeadline());
        assertNull(profile.getPassoutYear());
    }
} 
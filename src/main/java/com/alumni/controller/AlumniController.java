package com.alumni.controller;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.dto.ApiResponse;
import com.alumni.model.AlumniProfile;
import com.alumni.service.AlumniService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumni")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AlumniController {

    private final AlumniService alumniService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<AlumniProfile>>> searchAlumniProfiles(
            @Valid @RequestBody AlumniSearchRequest request) {
        try {
            log.info("Received search request: {}", request);
            
            List<AlumniProfile> profiles = alumniService.searchAndSaveAlumniProfiles(request);
            
            ApiResponse<List<AlumniProfile>> response = ApiResponse.success(profiles, 
                    "Successfully retrieved " + profiles.size() + " alumni profiles");
            
            log.info("Search completed successfully. Found {} profiles", profiles.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in searchAlumniProfiles: {}", e.getMessage(), e);
            
            ApiResponse<List<AlumniProfile>> errorResponse = ApiResponse.error(
                    "Failed to search alumni profiles: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<AlumniProfile>>> getAllAlumniProfiles() {
        try {
            log.info("Received request to retrieve all alumni profiles");
            
            List<AlumniProfile> profiles = alumniService.getAllAlumniProfiles();
            
            ApiResponse<List<AlumniProfile>> response = ApiResponse.success(profiles, 
                    "Successfully retrieved " + profiles.size() + " alumni profiles");
            
            log.info("Retrieved {} alumni profiles successfully", profiles.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in getAllAlumniProfiles: {}", e.getMessage(), e);
            
            ApiResponse<List<AlumniProfile>> errorResponse = ApiResponse.error(
                    "Failed to retrieve alumni profiles: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/university/{university}")
    public ResponseEntity<ApiResponse<List<AlumniProfile>>> getAlumniProfilesByUniversity(
            @PathVariable String university) {
        try {
            log.info("Received request to retrieve alumni profiles for university: {}", university);
            
            List<AlumniProfile> profiles = alumniService.getAlumniProfilesByUniversity(university);
            
            ApiResponse<List<AlumniProfile>> response = ApiResponse.success(profiles, 
                    "Successfully retrieved " + profiles.size() + " alumni profiles for " + university);
            
            log.info("Retrieved {} alumni profiles for university: {}", profiles.size(), university);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in getAlumniProfilesByUniversity: {}", e.getMessage(), e);
            
            ApiResponse<List<AlumniProfile>> errorResponse = ApiResponse.error(
                    "Failed to retrieve alumni profiles for university: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Alumni LinkedIn Profile Searcher is running", "Service is healthy"));
    }
} 
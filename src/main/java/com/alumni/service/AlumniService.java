package com.alumni.service;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.model.AlumniProfile;
import com.alumni.repository.AlumniProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlumniService {

    private final AlumniProfileRepository alumniProfileRepository;
    private final PhantomBusterService phantomBusterService;

    @Transactional
    public List<AlumniProfile> searchAndSaveAlumniProfiles(AlumniSearchRequest request) {
        try {
            log.info("Starting alumni profile search for request: {}", request);

            // First, try to find existing profiles in database
            List<AlumniProfile> existingProfiles = findExistingProfiles(request);
            
            if (!existingProfiles.isEmpty()) {
                log.info("Found {} existing profiles in database", existingProfiles.size());
                return existingProfiles;
            }

            // If no existing profiles, search using PhantomBuster API
            log.info("No existing profiles found, searching via PhantomBuster API");
            List<AlumniProfile> newProfiles = phantomBusterService.searchAlumniProfiles(request);

            if (newProfiles.isEmpty()) {
                log.warn("No profiles found via PhantomBuster API");
                return List.of();
            }

            // Save new profiles to database
            List<AlumniProfile> savedProfiles = alumniProfileRepository.saveAll(newProfiles);
            log.info("Successfully saved {} new alumni profiles", savedProfiles.size());

            return savedProfiles;

        } catch (Exception e) {
            log.error("Error in searchAndSaveAlumniProfiles: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to search and save alumni profiles", e);
        }
    }

    private List<AlumniProfile> findExistingProfiles(AlumniSearchRequest request) {
        if (request.getPassoutYear() != null && !request.getPassoutYear().trim().isEmpty()) {
            try {
                Integer passoutYear = Integer.parseInt(request.getPassoutYear().trim());
                return alumniProfileRepository.findByUniversityAndDesignationAndPassoutYear(
                        request.getUniversity(), 
                        request.getDesignation(), 
                        passoutYear
                );
            } catch (NumberFormatException e) {
                log.warn("Invalid passout year format: {}, searching without year filter", request.getPassoutYear());
            }
        }

        return alumniProfileRepository.findByUniversityAndDesignation(
                request.getUniversity(), 
                request.getDesignation()
        );
    }

    @Transactional(readOnly = true)
    public List<AlumniProfile> getAllAlumniProfiles() {
        try {
            log.info("Retrieving all alumni profiles");
            List<AlumniProfile> profiles = alumniProfileRepository.findAll();
            log.info("Retrieved {} alumni profiles", profiles.size());
            return profiles;
        } catch (Exception e) {
            log.error("Error retrieving all alumni profiles: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve alumni profiles", e);
        }
    }

    @Transactional(readOnly = true)
    public List<AlumniProfile> getAlumniProfilesByUniversity(String university) {
        try {
            log.info("Retrieving alumni profiles for university: {}", university);
            List<AlumniProfile> profiles = alumniProfileRepository.findByUniversityContainingIgnoreCase(university);
            log.info("Retrieved {} alumni profiles for university: {}", profiles.size(), university);
            return profiles;
        } catch (Exception e) {
            log.error("Error retrieving alumni profiles for university {}: {}", university, e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve alumni profiles for university", e);
        }
    }
} 
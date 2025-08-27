package com.alumni.service;

import com.alumni.dto.AlumniSearchRequest;
import com.alumni.model.AlumniProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PhantomBusterService {

    private final WebClient webClient;

    @Value("${phantom-buster.api.api-key}")
    private String apiKey;

    @Value("${phantom-buster.api.agent-id}")
    private String agentId;

    public List<AlumniProfile> searchAlumniProfiles(AlumniSearchRequest request) {
        try {
            log.info("Searching alumni profiles for university: {}, designation: {}, passoutYear: {}", 
                    request.getUniversity(), request.getDesignation(), request.getPassoutYear());
            
            log.info("Using API key: {}", maskApiKey(apiKey));
            log.info("Using Agent ID: {}", agentId);

            // Build search query for PhantomBuster
            String searchQuery = buildSearchQuery(request);
            log.info("Search query: {}", searchQuery);

            // Launch the PhantomBuster agent
            Map<String, Object> launchResponse = launchPhantomBusterAgent(searchQuery);
            log.info("Agent launched successfully");

            // Poll for results
            List<AlumniProfile> profiles = pollForResults();
            log.info("Retrieved {} profiles from PhantomBuster", profiles.size());

            return profiles;

        } catch (Exception e) {
            log.error("Error while searching alumni profiles: {}", e.getMessage(), e);
            log.warn("Returning empty list due to error");
            return new ArrayList<>();
        }
    }

    private String buildSearchQuery(AlumniSearchRequest request) {
        StringBuilder query = new StringBuilder();
        query.append("site:linkedin.com/in ");
        
        if (request.getPassoutYear() != null && !request.getPassoutYear().trim().isEmpty()) {
            query.append(request.getPassoutYear()).append(" ");
        }
        
        query.append("\"").append(request.getUniversity()).append("\" ");
        query.append("\"").append(request.getDesignation()).append("\"");
        
        return query.toString();
    }

    private Map<String, Object> launchPhantomBusterAgent(String searchQuery) {
        Map<String, Object> launchBody = Map.of(
                "arguments", Map.of(
                        "search", searchQuery,
                        "numberOfResults", 50
                ),
                "manual", false
        );

        return webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/api/v2/agents/launch")
                        .queryParam("id", agentId)
                        .build())
                .header("X-Phantombuster-Key-1", apiKey)
                .bodyValue(launchBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }

    private List<AlumniProfile> pollForResults() throws InterruptedException {
        Map<String, Object> output = null;
        
        // Poll for results (up to 60 seconds)
        for (int i = 0; i < 12; i++) {
            output = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v2/agents/fetch-output")
                            .queryParam("id", agentId)
                            .build())
                    .header("X-Phantombuster-Key-1", apiKey)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (output != null && output.get("data") != null) {
                log.info("Data retrieved after {} attempts", i + 1);
                break;
            }

            log.info("Waiting for data... attempt {}/12", i + 1);
            Thread.sleep(5000); // Wait 5 seconds between attempts
        }

        if (output == null || output.get("data") == null) {
            log.warn("No data retrieved after polling attempts");
            return new ArrayList<>();
        }

        return parsePhantomBusterOutput(output);
    }

    @SuppressWarnings("unchecked")
    private List<AlumniProfile> parsePhantomBusterOutput(Map<String, Object> output) {
        try {
            List<Map<String, Object>> rows = (List<Map<String, Object>>) output.get("data");
            
            return rows.stream()
                    .map(this::mapToAlumniProfile)
                    .toList();
                    
        } catch (Exception e) {
            log.error("Error parsing PhantomBuster output: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    private AlumniProfile mapToAlumniProfile(Map<String, Object> row) {
        return AlumniProfile.builder()
                .name((String) row.getOrDefault("name", "Unknown"))
                .currentRole((String) row.getOrDefault("title", "Unknown"))
                .university((String) row.getOrDefault("university", "Unknown"))
                .location((String) row.getOrDefault("location", ""))
                .linkedinHeadline((String) row.getOrDefault("headline", ""))
                .passoutYear(parsePassoutYear((String) row.getOrDefault("passoutYear", null)))
                .linkedinProfileUrl((String) row.getOrDefault("profileUrl", ""))
                .build();
    }

    private Integer parsePassoutYear(String passoutYear) {
        if (passoutYear == null || passoutYear.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(passoutYear.trim());
        } catch (NumberFormatException e) {
            log.warn("Invalid passout year format: {}, using null", passoutYear);
            return null;
        }
    }

    private String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() < 8) {
            return "***";
        }
        return apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4);
    }
} 
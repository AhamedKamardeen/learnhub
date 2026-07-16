package com.learnhub.enrollmentservice.client;

import com.learnhub.enrollmentservice.exception.ResourceNotFoundException;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class UserServiceClient {

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    private final RestTemplate restTemplate;

    public UserServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserSummary getUser(Long userId) {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                    userServiceUrl + "/api/users/" + userId, Map.class);
            if (response == null) {
                throw new ResourceNotFoundException("User not found: " + userId);
            }
            UserSummary summary = new UserSummary();
            summary.setId(Long.valueOf(response.get("id").toString()));
            summary.setName((String) response.get("name"));
            summary.setEmail((String) response.get("email"));
            return summary;
        } catch (RestClientException ex) {
            throw new ResourceNotFoundException("Could not reach User Service for user id " + userId + ": " + ex.getMessage());
        }
    }

    @Data
    public static class UserSummary {
        private Long id;
        private String name;
        private String email;
    }
}

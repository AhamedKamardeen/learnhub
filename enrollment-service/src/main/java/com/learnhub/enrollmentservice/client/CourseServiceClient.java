package com.learnhub.enrollmentservice.client;

import com.learnhub.enrollmentservice.exception.ResourceNotFoundException;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Talks to Course Service over REST. This is the core "service-to-service
 * communication" piece of the microservices architecture - Enrollment Service
 * doesn't have its own copy of course data, it asks Course Service directly.
 */
@Component
public class CourseServiceClient {

    @Value("${services.course-service.url}")
    private String courseServiceUrl;

    private final RestTemplate restTemplate;

    public CourseServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CourseSummary getCourse(Long courseId) {
        try {
            Map<String, Object> response = restTemplate.getForObject(
                    courseServiceUrl + "/api/courses/" + courseId, Map.class);
            if (response == null) {
                throw new ResourceNotFoundException("Course not found: " + courseId);
            }
            CourseSummary summary = new CourseSummary();
            summary.setId(Long.valueOf(response.get("id").toString()));
            summary.setTitle((String) response.get("title"));
            summary.setInstructorId(Long.valueOf(response.get("instructorId").toString()));
            List<Map<String, Object>> lessons = (List<Map<String, Object>>) response.get("lessons");
            summary.setTotalLessons(lessons != null ? lessons.size() : 0);
            return summary;
        } catch (RestClientException ex) {
            throw new ResourceNotFoundException("Could not reach Course Service for course id " + courseId + ": " + ex.getMessage());
        }
    }

    public List<Map<String, Object>> getQuizWithAnswers(Long courseId) {
        try {
            Map<String, Object>[] response = restTemplate.getForObject(
                    courseServiceUrl + "/api/courses/" + courseId + "/quiz/internal", Map[].class);
            return response == null ? List.of() : List.of(response);
        } catch (RestClientException ex) {
            throw new ResourceNotFoundException("Could not fetch quiz for course id " + courseId + ": " + ex.getMessage());
        }
    }

    @Data
    public static class CourseSummary {
        private Long id;
        private String title;
        private Long instructorId;
        private int totalLessons;
    }
}

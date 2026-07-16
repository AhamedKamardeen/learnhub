package com.learnhub.courseservice.service;

import com.learnhub.courseservice.controller.CourseController;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Calls YouTube Data API v3 (free tier - 10,000 units/day quota) to fetch
 * video metadata (title override, duration) when an instructor adds a lesson.
 * Get a free API key at: https://console.cloud.google.com/apis/credentials
 * Enable "YouTube Data API v3" for the project.
 */
@Service
public class YoutubeService {


    @Value("${youtube.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate;

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile(
            "(?:youtube\\.com/watch\\?v=|youtu\\.be/|youtube\\.com/embed/)([a-zA-Z0-9_-]{11})"
    );

    public YoutubeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String extractVideoId(String url) {
        Matcher matcher = VIDEO_ID_PATTERN.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Could not extract a valid YouTube video ID from URL: " + url);
    }

    /**
     * Fetches duration in seconds using the YouTube Data API.
     * Falls back to 0 if the API key isn't configured or the call fails,
     * so the app remains usable while you're setting up the free API key.
     */
    public Integer fetchDurationSeconds(String videoId) {
        if (apiKey == null || apiKey.isBlank()) {
            return 0;
        }
        try {
            String url = String.format(
                    "https://www.googleapis.com/youtube/v3/videos?part=contentDetails&id=%s&key=%s",
                    videoId, apiKey
            );
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            // response.items[0].contentDetails.duration is an ISO-8601 duration like "PT20M15S"
            var items = (java.util.List<Map<String, Object>>) response.get("items");
            if (items == null || items.isEmpty()) {
                return 0;
            }
            Map<String, Object> contentDetails = (Map<String, Object>) items.get(0).get("contentDetails");
            String isoDuration = (String) contentDetails.get("duration");
            return parseIsoDuration(isoDuration);
        } catch (Exception ex) {
        	System.err.println("Failed to fetch YouTube video duration for videoId: " + videoId + ". Error: " + ex.getMessage());
            return 0;
        }
    }

    private int parseIsoDuration(String iso) {
        // Very small ISO-8601 duration parser for formats like PT1H2M10S
        int hours = 0, minutes = 0, seconds = 0;
        Matcher m = Pattern.compile("PT(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?").matcher(iso);
        if (m.matches()) {
            if (m.group(1) != null) hours = Integer.parseInt(m.group(1));
            if (m.group(2) != null) minutes = Integer.parseInt(m.group(2));
            if (m.group(3) != null) seconds = Integer.parseInt(m.group(3));
        }
        return hours * 3600 + minutes * 60 + seconds;
    }
}

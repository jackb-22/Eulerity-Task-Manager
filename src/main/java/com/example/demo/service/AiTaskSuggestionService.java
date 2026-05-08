package com.example.demo.service;

import com.example.demo.domain.Task;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class AiTaskSuggestionService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.model:gpt-3.5-turbo}")
    private String model;

    // Using RestTemplateBuilder is a Spring Boot best practice to get a properly configured RestTemplate
    public AiTaskSuggestionService(RestTemplateBuilder restTemplateBuilder, ObjectMapper objectMapper) {
        this.restTemplate = restTemplateBuilder.build();
        this.objectMapper = objectMapper;
    }

    public Task suggestTaskFromText(String rawText) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // Instructing the AI to act as a parser and return purely JSON
        String systemPrompt = """
                You are a backend task parser. Extract task details from the user's text and return ONLY a valid JSON object matching this exact structure:
                {
                  "title": "string",
                  "description": "string",
                  "dueDate": "YYYY-MM-DD",
                  "priority": "LOW|MEDIUM|HIGH",
                  "status": "TODO|IN_PROGRESS|DONE"
                }
                Do not include markdown tags like ```json.
                """;

        ChatRequest requestBody = new ChatRequest(
                model,
                List.of(
                        new Message("system", systemPrompt),
                        new Message("user", rawText)
                )
        );

        HttpEntity<ChatRequest> entity = new HttpEntity<>(requestBody, headers);

        // Make the HTTP call to the AI Model
        ResponseEntity<ChatResponse> response = restTemplate.postForEntity(apiUrl, entity, ChatResponse.class);

        if (response.getBody() == null || response.getBody().choices().isEmpty()) {
            throw new RuntimeException("Empty response received from AI service.");
        }

        String jsonContent = response.getBody().choices().get(0).message().content();

        try {
            // Spring Boot's default ObjectMapper automatically handles LocalDate parsing via JavaTimeModule
            return objectMapper.readValue(jsonContent, Task.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse AI response into Task structure: " + jsonContent, e);
        }
    }

    // --- Private Records for OpenAI-like API Data Transfer Objects ---
    private record Message(String role, String content) {}
    private record ChatRequest(String model, List<Message> messages) {}
    private record Choice(Message message) {}
    private record ChatResponse(List<Choice> choices) {}
}

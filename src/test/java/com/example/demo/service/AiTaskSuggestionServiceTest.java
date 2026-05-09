package com.example.demo.service;

import com.example.demo.domain.Priority;
import com.example.demo.domain.Status;
import com.example.demo.domain.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(AiTaskSuggestionService.class)
@TestPropertySource(properties = {
        "ai.api.url=https://api.mock-openai.com/v1/chat/completions",
        "ai.api.key=mock-api-key",
        "ai.api.model=mock-model"
})
class AiTaskSuggestionServiceTest {

    @Autowired
    private AiTaskSuggestionService aiTaskSuggestionService;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void testSuggestTaskFromText() {
        // Mocking the JSON structure that our real OpenAI mock would return
        String mockOpenAiResponse = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "{\\"title\\": \\"Submit Report\\", \\"description\\": \\"Quarterly metrics\\", \\"dueDate\\": \\"2026-05-15\\", \\"priority\\": \\"HIGH\\", \\"status\\": \\"TODO\\"}"
                      }
                    }
                  ]
                }
                """;

        // Bind the server to intercept the outgoing RestTemplate call
        server.expect(requestTo("https://api.mock-openai.com/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(mockOpenAiResponse, MediaType.APPLICATION_JSON));

        // Execute the service layer method
        Task suggestedTask = aiTaskSuggestionService.suggestTaskFromText("Remind me to submit the report by Friday at high priority");

        // Verify the AI's JSON string was correctly parsed into our Domain object
        assertNotNull(suggestedTask);
        assertEquals("Submit Report", suggestedTask.getTitle());
        assertEquals("Quarterly metrics", suggestedTask.getDescription());
        assertEquals(Priority.HIGH, suggestedTask.getPriority());
        assertEquals(Status.TODO, suggestedTask.getStatus());
        assertEquals("2026-05-15", suggestedTask.getDueDate().toString());

        // Verify the mock server was actually hit
        server.verify();
    }
}

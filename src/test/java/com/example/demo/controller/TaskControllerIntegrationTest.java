package com.example.demo.controller;

import com.example.demo.domain.Priority;
import com.example.demo.domain.Status;
import com.example.demo.domain.Task;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // Rolls back database state after the test completes
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testFullCrudFlow() throws Exception {
        // 1. POST: Create a new task
        Task newTask = new Task("Integration Test Task", "Testing CRUD", LocalDate.now(), Priority.HIGH, Status.TODO);

        String createResponse = mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newTask)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Integration Test Task"))
                .andReturn().getResponse().getContentAsString();

        // Extract the generated ID to use in subsequent requests
        Task createdTask = objectMapper.readValue(createResponse, Task.class);
        Long id = createdTask.getId();

        // 2. GET: Verify the task exists
        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Integration Test Task"));

        // 3. PUT: Update the task
        createdTask.setTitle("Updated Integration Test Task");
        createdTask.setStatus(Status.IN_PROGRESS);

        mockMvc.perform(put("/api/tasks/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createdTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Integration Test Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // 4. DELETE: Remove the task
        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isNoContent());

        // 5. GET: Verify it returns a 404 Not Found
        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: " + id));
    }
}

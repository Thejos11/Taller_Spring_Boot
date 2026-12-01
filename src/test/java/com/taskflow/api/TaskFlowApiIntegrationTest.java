package com.taskflow.api;

import com.taskflow.api.controller.CategoryController;
import com.taskflow.api.controller.TaskController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskFlowApiIntegrationTest {

    @Autowired
    private TaskController taskController;

    @Autowired
    private CategoryController categoryController;

    private MockMvc mockMvcTask;
    private MockMvc mockMvcCategory;

    @BeforeEach
    void setUp() {
        mockMvcTask = MockMvcBuilders.standaloneSetup(taskController).build();
        mockMvcCategory = MockMvcBuilders.standaloneSetup(categoryController).build();
    }

    @Test
    @Order(1)
    void testCreateTask_Returns201AndLocationHeader() throws Exception {
        String payload = """
            {
                "title": "Diseñar DTOs REST",
                "description": "Implementar Java Records y ResponseEntity en TaskFlow API"
            }
            """;

        mockMvcTask.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/tasks/")))
                .andExpect(jsonPath("$.title", is("Diseñar DTOs REST")))
                .andExpect(jsonPath("$.completed", is(false)));
    }

    @Test
    @Order(2)
    void testGetAllTasks_Returns200() throws Exception {
        mockMvcTask.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(3)
    void testMarkAsCompleted_Returns200AndTrue() throws Exception {
        mockMvcTask.perform(patch("/api/v1/tasks/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)));
    }

    @Test
    @Order(4)
    void testCreateCategory_Returns201AndLocationHeader() throws Exception {
        String payload = """
            {
                "name": "Testing",
                "description": "Pruebas automáticas de integración"
            }
            """;

        mockMvcCategory.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/categories/")))
                .andExpect(jsonPath("$.name", is("Testing")));
    }

    @Test
    @Order(5)
    void testGetAllCategories_Returns200() throws Exception {
        mockMvcCategory.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Order(6)
    void testDeleteTask_Returns204() throws Exception {
        mockMvcTask.perform(delete("/api/v1/tasks/1"))
                .andExpect(status().isNoContent());
    }
}

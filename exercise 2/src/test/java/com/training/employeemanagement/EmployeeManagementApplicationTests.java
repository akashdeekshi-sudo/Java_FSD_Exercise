package com.training.employeemanagement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EmployeeManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Map<String, Object> validEmployeePayload(String email, String mobile) {
        return Map.ofEntries(
                Map.entry("firstName", "Arun"),
                Map.entry("lastName", "Kumar"),
                Map.entry("email", email),
                Map.entry("mobileNumber", mobile),
                Map.entry("dateOfBirth", "1998-05-15"),
                Map.entry("gender", "MALE"),
                Map.entry("department", "IT"),
                Map.entry("designation", "Software Developer"),
                Map.entry("salary", 45000.00),
                Map.entry("joiningDate", LocalDate.now().plusDays(10).toString()),
                Map.entry("employmentType", "FULL_TIME"),
                Map.entry("experience", 3),
                Map.entry("skills", List.of("Java", "Spring Boot", "MongoDB")),
                Map.entry("pinCode", "600119"),
                Map.entry("address", "Sholinganallur, Chennai, Tamil Nadu")
        );
    }

    @Test
    void contextLoads() {
    }

    @Test
    void crudAndFilterFlowWorks() throws Exception {
        String body = objectMapper.writeValueAsString(validEmployeePayload("arun@gmail.com", "9876543210"));

        // Create
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(1))
                .andExpect(jsonPath("$.firstName").value("Arun"));

        // Get all
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Get by ID
        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("arun@gmail.com"));

        // Filter by department & type
        mockMvc.perform(get("/api/employees/department/IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/employees/type/FULL_TIME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Update
        String updated = objectMapper.writeValueAsString(validEmployeePayload("arun.updated@gmail.com", "9876543210"));
        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("arun.updated@gmail.com"));

        // Delete
        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());

        // Verify deleted
        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void negativeValidationAndConflictCases() throws Exception {
        String valid = objectMapper.writeValueAsString(validEmployeePayload("arun@gmail.com", "9876543210"));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated());

        // Duplicate email -> 409 Conflict
        String dupEmail = objectMapper.writeValueAsString(validEmployeePayload("arun@gmail.com", "9876543211"));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(dupEmail))
                .andExpect(status().isConflict());

        // Duplicate mobile -> 409 Conflict
        String dupMobile = objectMapper.writeValueAsString(validEmployeePayload("other@gmail.com", "9876543210"));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(dupMobile))
                .andExpect(status().isConflict());

        // Under 18 -> 400 Bad Request
        var underAge = new java.util.HashMap<>(validEmployeePayload("young@gmail.com", "9876543212"));
        underAge.put("dateOfBirth", LocalDate.now().minusYears(16).toString());
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(underAge)))
                .andExpect(status().isBadRequest());

        // Invalid department -> 400 Bad Request
        var badDept = new java.util.HashMap<>(validEmployeePayload("dept@gmail.com", "9876543213"));
        badDept.put("department", "INVALID");
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badDept)))
                .andExpect(status().isBadRequest());

        // More than 5 skills -> 400 Bad Request
        var tooManySkills = new java.util.HashMap<>(validEmployeePayload("skills@gmail.com", "9876543214"));
        tooManySkills.put("skills", List.of("1", "2", "3", "4", "5", "6"));
        mockMvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(tooManySkills)))
                .andExpect(status().isBadRequest());
    }
}

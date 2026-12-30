package com.sbconstructions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SbConstructionsIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString());
    }

    private JsonNode registerCustomer(String name, String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "email": "%s",
                                  "phone": "+91 9000011111",
                                  "password": "Customer@2026!",
                                  "city": "Hyderabad"
                                }
                                """.formatted(name, email)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString());
    }

    @Test
    void publicEndpointsWorkAndNeverExposeEmployeeSalaries() throws Exception {
        mockMvc.perform(get("/api/v1/public/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12));

        mockMvc.perform(get("/api/v1/public/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        MvcResult teamRes = mockMvc.perform(get("/api/v1/public/team"))
                .andExpect(status().isOk())
                .andReturn();
        String body = teamRes.getResponse().getContentAsString();
        assertThat(body).doesNotContain("salary");
        assertThat(body).doesNotContain("meenakshi@sbconstructions.in");
    }

    @Test
    void bootstrapEndpointIsLockedOnceAdminExists() throws Exception {
        mockMvc.perform(post("/api/v1/auth/bootstrap-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Hacker\",\"email\":\"hack@test.com\",\"password\":\"StrongPass@123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void roleSeparationAndCustomerDataIsolationWork() throws Exception {
        String adminToken = login("testadmin@sbconstructions.in", "TestAdmin@2026!").get("accessToken").asText();
        JsonNode custA = registerCustomer("Client Alpha", "alpha@client.in");
        JsonNode custB = registerCustomer("Client Beta", "beta@client.in");
        String tokenA = custA.get("accessToken").asText();
        String tokenB = custB.get("accessToken").asText();

        // Customer cannot access Admin Employee API
        mockMvc.perform(get("/api/v1/admin/employees")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isForbidden());

        // Fetch Client Alpha's customerId from admin CRM
        MvcResult custProfileRes = mockMvc.perform(get("/api/v1/customer/profile")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn();
        String customerAId = objectMapper.readTree(custProfileRes.getResponse().getContentAsString()).get("id").asText();

        // Admin creates a 22-stage project for Client Alpha
        MvcResult projRes = mockMvc.perform(post("/api/v1/admin/projects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Alpha Luxury Villa",
                                  "category": "Turnkey",
                                  "customerId": "%s",
                                  "location": "Jubilee Hills, Hyderabad",
                                  "budget": 12500000.00,
                                  "internalNotes": "CONFIDENTIAL MARGIN NOTE",
                                  "initialize22Stages": true
                                }
                                """.formatted(customerAId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.milestones.length()").value(22))
                .andReturn();
        String projectId = objectMapper.readTree(projRes.getResponse().getContentAsString()).get("id").asText();

        // Client Alpha can read own project, but internalNotes are hidden
        MvcResult alphaProj = mockMvc.perform(get("/api/v1/customer/projects/" + projectId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(alphaProj.getResponse().getContentAsString()).doesNotContain("CONFIDENTIAL MARGIN NOTE");

        // Client Beta CANNOT read Client Alpha's project
        mockMvc.perform(get("/api/v1/customer/projects/" + projectId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Admin creates quotation with BigDecimal GST & Discount and generates PDF
        MvcResult qRes = mockMvc.perform(post("/api/v1/admin/quotations")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerId": "%s",
                                  "projectId": "%s",
                                  "title": "Turnkey Construction Quote",
                                  "discountAmount": 50000.00,
                                  "gstPercent": 18.00,
                                  "sharedWithCustomer": true,
                                  "items": [
                                    {"itemType":"SERVICE","description":"Architectural & Structural Design","unit":"sqft","quantity":2000,"unitPrice":100.00},
                                    {"itemType":"MATERIAL","description":"Grade M25 Ready Mix Concrete","unit":"cum","quantity":100,"unitPrice":5500.00}
                                  ]
                                }
                                """.formatted(customerAId, projectId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(750000.00))
                .andExpect(jsonPath("$.gstAmount").value(126000.00))
                .andExpect(jsonPath("$.totalAmount").value(826000.00))
                .andReturn();
        String quotationId = objectMapper.readTree(qRes.getResponse().getContentAsString()).get("id").asText();

        // Client Alpha downloads PDF cleanly
        byte[] pdfBytes = mockMvc.perform(get("/api/v1/customer/quotations/" + quotationId + "/pdf")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");

        // Client Beta cannot access Client Alpha's quotation PDF
        mockMvc.perform(get("/api/v1/customer/quotations/" + quotationId + "/pdf")
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        // Secure file upload: reject .exe, accept .pdf
        MockMultipartFile badFile = new MockMultipartFile("file", "malware.exe", "application/octet-stream", "bad".getBytes());
        mockMvc.perform(multipart("/api/v1/admin/projects/" + projectId + "/designs")
                        .file(badFile)
                        .param("title", "Bad Upload")
                        .param("designType", "FLOOR_PLAN")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());

        MockMultipartFile goodPdf = new MockMultipartFile("file", "ground-floor.pdf", "application/pdf", "%PDF-1.4 dummy".getBytes());
        mockMvc.perform(multipart("/api/v1/admin/projects/" + projectId + "/designs")
                        .file(goodPdf)
                        .param("title", "Ground Floor Plan")
                        .param("designType", "2D_FLOOR_PLAN")
                        .param("versionNumber", "1")
                        .param("sharedWithCustomer", "true")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.versionNumber").value(1));
    }

    @Test
    void refreshTokenRotationWorks() throws Exception {
        JsonNode loginJson = login("testadmin@sbconstructions.in", "TestAdmin@2026!");
        String refresh1 = loginJson.get("refreshToken").asText();

        MvcResult rotated = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        assertThat(objectMapper.readTree(rotated.getResponse().getContentAsString()).get("refreshToken").asText())
                .isNotEqualTo(refresh1);

        // Old refresh token is now revoked
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh1 + "\"}"))
                .andExpect(status().isUnauthorized());
    }
}

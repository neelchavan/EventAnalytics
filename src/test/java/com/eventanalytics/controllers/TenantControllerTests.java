package com.eventanalytics.controllers;

import com.eventanalytics.dtos.TenantDto;
import com.eventanalytics.entity.Tenant;
import com.eventanalytics.services.TenantService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TenantController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TenantControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TenantService tenantService;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("Create tenant key endpoint")
    class createTenantKeyTest {

        @Test
        @DisplayName("should create a tenant key successfully")
        void createTenantKey_success() throws Exception {
            Tenant tenant = new Tenant();
            tenant.setTenantName("testTenant");

            when(tenantService.generateTenantApiKey(any(Tenant.class))).thenReturn("testApiKey");

            mockMvc.perform(post("/tenant/create-key")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(tenant)))
                    .andExpect(status().isCreated())
                    .andExpect(content().string("testApiKey"));
            verify(tenantService, times(1)).generateTenantApiKey(any(Tenant.class));
        }

        @Test
        @DisplayName("should return bad request when service throws an exception")
        void createTenantKey_serviceThrows_badRequest()throws Exception {
            Tenant tenant = new Tenant();
            tenant.setTenantName("testTenant");

            when(tenantService.generateTenantApiKey(any(Tenant.class))).thenThrow(new RuntimeException("Error creating tenant key"));

            mockMvc.perform(post("/tenant/create-key")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(tenant)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Error creating tenant key"));
            verify(tenantService, times(1)).generateTenantApiKey(any(Tenant.class));
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "{\"tenantName\":\"\"}",           // empty string
                "{}",                              // missing tenantName
                "{\"tenantNam\":\"DeepSeek\"}",    // wrong key
                "{\"\":\"DeepSeek\"}"              // empty key
        })
        @DisplayName("should return bad request for invalid tenantName payloads")
        void createTenantKey_invalidFields(String invalidJson) throws Exception {
            mockMvc.perform(post("/tenant/create-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().json("{\"tenantName\":\"Tenant name field is invalid\"}"));
            verify(tenantService, never()).generateTenantApiKey(any(Tenant.class));
        }

    }

    @Nested
    @DisplayName("Validate tenant key endpoint")
    class validateTenantKeyTest {

        @Test
        @DisplayName("should return Tenant is valid for valid tenant key")
        void validateTenantKey_success() throws Exception {
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantPlainKey("testApiKey");
            tenantDto.setTenantName("testTenant");

            when(tenantService.validateTenantApiKey(eq("testApiKey"), eq("testTenant"))).thenReturn(true);
            when(tenantService.getTenantByName("testTenant")).thenReturn(new Tenant());

            mockMvc.perform(post("/tenant/validate-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(tenantDto)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Tenant is Valid"));

            verify(tenantService, times(1)).validateTenantApiKey("testApiKey", "testTenant");
            verify(tenantService, times(1)).getTenantByName("testTenant");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "testApiKeyInvalid"})
        @DisplayName("should return Tenant is not valid for invalid tenant key")
        void validateTenantKey_invalidKey(String apiKey) throws Exception {
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantPlainKey(apiKey);
            tenantDto.setTenantName("testTenant");

            when(tenantService.validateTenantApiKey(eq(apiKey), eq("testTenant"))).thenReturn(false);
            when(tenantService.getTenantByName(eq("testTenant"))).thenReturn(new Tenant());

            mockMvc.perform(post("/tenant/validate-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(tenantDto)))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string("Tenant is invalid"));

            verify(tenantService, times(1)).validateTenantApiKey(apiKey, "testTenant");
            verify(tenantService, times(1)).getTenantByName("testTenant");
        }

        @Test
        @DisplayName("should return Tenant is not valid when tenantName is null")
        void validateTenantKey_invalidTenantName() throws Exception {
            TenantDto tenantDto = new TenantDto();
            tenantDto.setTenantPlainKey("testApiKeyInvalid");
            tenantDto.setTenantName(null);

            when(tenantService.validateTenantApiKey(eq("testApiKeyInvalid"), isNull())).thenReturn(false);
            when(tenantService.getTenantByName(isNull())).thenReturn(null);

            mockMvc.perform(post("/tenant/validate-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(tenantDto)))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string("Tenant is invalid"));

            verify(tenantService, times(1)).validateTenantApiKey("testApiKeyInvalid", null);
            verify(tenantService, times(1)).getTenantByName(null);
        }

        @Test
        @DisplayName("returns 400 when service throws an exception")
        void validateKey_serviceThrows_badRequest() throws Exception {
            TenantDto dto = new TenantDto();
            dto.setTenantName("testTenant");
            dto.setTenantPlainKey("testTenantKey");

            when(tenantService.validateTenantApiKey(anyString(), anyString())).thenThrow(new RuntimeException("something went wrong"));

            mockMvc.perform(post("/tenant/validate-key")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("something went wrong"));

            verify(tenantService).validateTenantApiKey("testTenantKey", "testTenant");
        }
    }
}

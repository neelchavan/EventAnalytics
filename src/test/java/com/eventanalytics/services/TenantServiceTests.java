package com.eventanalytics.services;

import com.eventanalytics.entity.Tenant;
import com.eventanalytics.repositories.TenantRepository;
import com.eventanalytics.utility.ApiKeyUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TenantServiceTests {

    @Mock
    private TenantRepository tenantRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private ApiKeyUtils apiKeyUtils;
    @InjectMocks
    private TenantService tenantService;
    @Captor
    private ArgumentCaptor<Tenant> tenantCaptor;

    @Test
    @DisplayName("should generate tenant api key and should return plain api key successfully")
    void generateTenantApiKey_success() {
        Tenant tenant = new Tenant();
        tenant.setTenantName("testTenant");

        when(tenantRepository.findByTenantName("testTenant")).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedApiKey");

        String plainApiKey = tenantService.generateTenantApiKey(tenant);

        assertThat(plainApiKey).startsWith("testTenant_");
        verify(passwordEncoder).encode(eq(plainApiKey));

        verify(tenantRepository).save(tenantCaptor.capture());
        Tenant savedTenant = tenantCaptor.getValue();
        assertThat(savedTenant.getTenantName()).isEqualTo("testTenant");
        assertThat(savedTenant.getTenantApiKey()).isEqualTo("hashedApiKey");
        assertThat(savedTenant.getCreatedAt()).isGreaterThan(0);
    }

    @Test
    @DisplayName("should throw exception when tenant already exists")
    void generateTenantApiKey_alreadyExists() {
        Tenant tenant = new Tenant();
        tenant.setTenantName("testTenant");

        when(tenantRepository.findByTenantName("testTenant")).thenReturn(new Tenant());
        assertThatThrownBy(() -> tenantService.generateTenantApiKey(tenant))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Tenant with name testTenant already exists.");
        verify(tenantRepository, never()).save(any(Tenant.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("should validate tenant api key successfully")
    void validateTenantApiKey_success() {
        when(apiKeyUtils.validateApiKey("plain", "acme")).thenReturn(true);

        boolean result = tenantService.validateTenantApiKey("plain", "acme");

        assertThat(result).isTrue();
        verify(apiKeyUtils).validateApiKey("plain", "acme");
    }

    @Test
    @DisplayName("should return false when tenant api key validation fails")
    void validateTenantApiKeyTenantIsNull_delegates() {
        when(apiKeyUtils.validateApiKey("plain", "tenant")).thenReturn(false);

        boolean result = tenantService.validateTenantApiKey("plain", "tenant");

        assertThat(result).isFalse();
        verify(apiKeyUtils).validateApiKey("plain", "tenant");
    }

    @Test
    @DisplayName("getTenantByName delegates to repository")
    void getTenantByName_delegates() {
        Tenant tenant = new Tenant();
        tenant.setTenantName("testTenant");

        when(tenantRepository.findByTenantName("testTenant")).thenReturn(tenant);
        when(tenantRepository.findByTenantName("testTenant")).thenReturn(tenant);

        Tenant res = tenantService.getTenantByName("testTenant");

        assertThat(res).isSameAs(tenant);
        verify(tenantRepository).findByTenantName("testTenant");
    }
}
package com.eventanalytics.utility;

import com.eventanalytics.entity.Tenant;
import com.eventanalytics.repositories.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyUtils {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TenantRepository tenantRepository;

    public boolean validateApiKey(String apiKey, String tenantName) {
        Tenant tenant = tenantRepository.findByTenantName(tenantName);
        if (tenant==null)
            return false;
        return passwordEncoder.matches(apiKey, tenant.getTenantApiKey());
    }
}
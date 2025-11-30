package com.eventanalytics.services;

import com.eventanalytics.entity.Tenant;
import com.eventanalytics.repositories.TenantRepository;
import com.eventanalytics.utility.ApiKeyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class TenantService {
    @Autowired
    private TenantRepository tenantRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ApiKeyUtils apiKeyUtils;

    public String generateTenantApiKey(Tenant tenant) {
        boolean tenantAlreadyExists = tenantRepository.findByTenantName(tenant.getTenantName()) != null;
        if (tenantAlreadyExists) {
            throw new RuntimeException("Tenant with name " + tenant.getTenantName() + " already exists.");
        }
        String plainApikey = tenant.getTenantName()+"_"+ java.util.UUID.randomUUID();
        String hashedApiKey = passwordEncoder.encode(plainApikey);
        long currentTime = System.currentTimeMillis() / 1000L;
        tenant.setCreatedAt(currentTime);
        tenant.setTenantApiKey(hashedApiKey);
        tenantRepository.save(tenant);
        return plainApikey;
    }

    public boolean validateTenantApiKey(String apiKey,String tenantName) {
        return apiKeyUtils.validateApiKey(apiKey, tenantName);
    }

    public Tenant getTenantByName(String tenantName) {
        return tenantRepository.findByTenantName(tenantName);
    }
}

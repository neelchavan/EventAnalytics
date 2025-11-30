package com.eventanalytics.controllers;

import com.eventanalytics.dtos.TenantDto;
import com.eventanalytics.entity.Tenant;
import com.eventanalytics.services.TenantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tenant")
public class TenantController {
    @Autowired
    private TenantService tenantService;

    @PostMapping("/create-key")
    public ResponseEntity<String> createTenantKey(@Valid @RequestBody Tenant tenant) {
        try {
            String apiKey = tenantService.generateTenantApiKey(tenant);
            return new ResponseEntity<>(apiKey, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/validate-key")
    public ResponseEntity<?> validateTenantKey(@RequestBody TenantDto tenantInfo) {
        try {
            boolean isValid = tenantService.validateTenantApiKey(tenantInfo.getTenantPlainKey(), tenantInfo.getTenantName());
            Tenant tenant = tenantService.getTenantByName(tenantInfo.getTenantName());
            if (!isValid || tenant == null) {
                return new ResponseEntity<>("Tenant is invalid", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>("Tenant is Valid",HttpStatus.OK);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }
}

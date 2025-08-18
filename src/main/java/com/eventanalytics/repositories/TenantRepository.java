package com.eventanalytics.repositories;

import com.eventanalytics.entity.Tenant;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TenantRepository extends MongoRepository<Tenant, ObjectId> {
    Tenant findByTenantName(String tenantName);
}

package com.eventanalytics.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tenants")
public class Tenant {

    @MongoId(value = FieldType.OBJECT_ID)
    private ObjectId id;

    @Indexed(unique = true)
    private String tenantApiKey;

    @Indexed(unique = true)
    @NotBlank(message = "Tenant name field is invalid")
    private String tenantName;

    @NonNull
    private long createdAt;
}

package com.eventanalytics.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventInjestionDto {
    public String eventType;
    public String eventName;
    public String userId;
    public String timestamp;
}
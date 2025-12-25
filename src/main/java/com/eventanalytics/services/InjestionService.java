package com.eventanalytics.services;

import com.eventanalytics.dtos.EventInjestionDto;
import org.springframework.stereotype.Component;

@Component
public class InjestionService {

    public void processEventWith(EventInjestionDto eventDto){
        System.out.println("Event: "+eventDto);
    };

    public void processEventWith(EventInjestionDto[] injestData) {
        System.out.println(injestData.length);
    }
}

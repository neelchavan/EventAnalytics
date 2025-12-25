package com.eventanalytics.controllers;

import com.eventanalytics.dtos.EventInjestionDto;
import com.eventanalytics.services.InjestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/track")
public class EventInjestionController {

    @Autowired
    private InjestionService injestionService;

    @PostMapping("/createevent")
    public void eventProcessor(@RequestBody EventInjestionDto[] injestData){
        try{
            if (injestData==null){
                System.out.println("no data present in request body");
            }
            injestionService.processEventWith(injestData);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}

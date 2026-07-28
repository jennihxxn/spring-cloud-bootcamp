package com.njone.userservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RefreshScope
public class MessageController {

    @Value("${message.greeting:default greeting}")
    private String greeting;

    @GetMapping("/message")
    public String message() {
        return greeting;
    }
}

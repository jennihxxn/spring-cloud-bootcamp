package com.njone.userservice.controller;

import com.njone.userservice.config.CompanyProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class CompanyController {

    private final CompanyProperties companyProperties;

    public CompanyController(CompanyProperties companyProperties) {
        this.companyProperties = companyProperties;
    }

    @GetMapping("/company")
    public CompanyProperties company() {
        return companyProperties;
    }
}

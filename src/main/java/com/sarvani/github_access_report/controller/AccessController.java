package com.sarvani.github_access_report.controller;

import com.sarvani.github_access_report.dto.UserRepoResponse;
import com.sarvani.github_access_report.service.AccessService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccessController {

    private final AccessService accessService;

    public AccessController(AccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/access-report")
    public UserRepoResponse getAccessReport(@RequestParam String org) {
        System.out.println(org);
        return accessService.generateReport(org);
    }
}
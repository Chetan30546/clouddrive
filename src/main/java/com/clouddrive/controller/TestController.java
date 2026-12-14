
package com.clouddrive.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    // Public API
    @GetMapping("/")
    public String home() {
        return "Welcome to CloudDrive Backend!";
    }

    // Protected API
    @GetMapping("/api/test/protected")
    public String protectedApi() {
        return "JWT Authentication Successful! Welcome to CloudDrive.";
    }
}

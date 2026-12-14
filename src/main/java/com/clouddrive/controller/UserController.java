
package com.clouddrive.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.clouddrive.entity.User;
import com.clouddrive.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Registration API
    @PostMapping("/register")
    public String registerUser(@RequestBody User user) {

        return userService.registerUser(user);
    }

    // Login API with JWT
    @PostMapping("/login")
    public Map<String, String> loginUser(@RequestBody User user) {

        String token = userService.loginUser(
                user.getEmail(),
                user.getPassword()
        );

        if (token.startsWith("Invalid")) {
            return Map.of("message", token);
        }

        return Map.of(
                "message", "Login successful!",
                "token", token
        );
    }
}

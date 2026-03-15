package com.example.usercrud.controller;

import com.example.usercrud.model.User;
import com.example.usercrud.security.JwtUtil;
import com.example.usercrud.service.UserService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService service;
    private final JwtUtil jwtUtil;

    public AuthController(UserService service, JwtUtil jwtUtil) {
        this.service = service;
        this.jwtUtil = jwtUtil;
    }

    // REGISTER USER
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.registerUser(user);
    }

    // LOGIN USER
    @PostMapping("/login")
    public String login(@RequestBody User request) {

        service.login(request.getUsername(), request.getPassword());

        return jwtUtil.generateToken(request.getUsername());
    }

    // RESET PASSWORD
    @PostMapping("/reset")
    public String resetPassword(@RequestParam String username,
                                @RequestParam String newPassword) {

        return service.resetPassword(username, newPassword);
    }
}
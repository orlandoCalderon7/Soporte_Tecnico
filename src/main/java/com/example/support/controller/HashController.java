package com.example.support.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/util")
public class HashController {

    private final BCryptPasswordEncoder passwordEncoder;

    public HashController(BCryptPasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/hash")
    public HashResponse generateHash(@RequestParam(defaultValue = "password123") String password) {
        String hash = passwordEncoder.encode(password);
        return new HashResponse(password, hash);
    }

    public static class HashResponse {
        public String password;
        public String hash;

        public HashResponse(String password, String hash) {
            this.password = password;
            this.hash = hash;
        }
    }
}
